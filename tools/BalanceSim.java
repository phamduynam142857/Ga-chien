package tools;

import animation.SpriteCatalog;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.data.GameData;
import gameobject.enemy.Enemy;
import gameobject.hazard.DamageZone;
import gameobject.hazard.Hazard;
import gameobject.hazard.LightningStrike;
import gameobject.hazard.WarningLine;
import gameobject.item.Item;
import gameobject.manager.GameSession;
import gameobject.manager.RewardSystem;
import gameobject.manager.RunnerState;
import gameobject.manager.SessionConfig;
import gameobject.manager.ShopService;
import gameobject.manager.StageResult;
import gameobject.profile.NotEnoughCoinException;
import gameobject.profile.PlayerProfile;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.ItemType;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.awt.Rectangle;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

/**
 * MÔ PHỎNG CÂN BẰNG bằng "bot người chơi" biết nhắm vào quái, né đạn và va chạm trong vài chục frame tới, nhặt vật phẩm.
 * Khác BalanceReport (bot hạ quái tức thì để đo thưởng), bot này chơi thật qua GameSession nên đo được thời gian hạ quái, máu mất,
 * tỉ lệ thua. Bot chưa dùng Lướt (Shift) và Quạ Sấm (R), nên người chơi thật khá hơn một chút ở chỗ né đạn nhưng cũng sai nhiều hơn
 * ở chỗ nhắm: coi kết quả là SO SÁNH TƯƠNG ĐỐI giữa vũ khí, màn, độ khó chứ không phải con số tuyệt đối.
 *
 * Chạy: java -cp out tools.BalanceSim <chế độ> <số lần> [tham số]   (đặt -Dsim.skill=casual|normal|skilled để đổi tay nghề bot)
 *   campaign <lần>                                      đi hết 5 màn (Thường chỉ nâng Hạt Ngô, Thường mua vũ khí, Dễ, Khó)
 *   weapons <lần>                                       so sánh 4 vũ khí ở cấp 0/5/10 tại màn 3 và màn 5
 *   bosses <lần> [VŨ_KHÍ cấp_nâng_cấp cấp_người_chơi [ĐỘ_KHÓ]]   từng boss một (Đấu Boss)
 *   endless <lần> VŨ_KHÍ cấp_nâng_cấp cấp_người_chơi [ĐỘ_KHÓ]    số wave tích lũy đạt được (tối đa 25 phút)
 *   diag <lần> màn cấp_người_chơi VŨ_KHÍ cấp_nâng_cấp [ĐỘ_KHÓ]  máu mất theo wave và boss; -Dsim.hist=true thêm thống kê
 *                                                        theo mức sát thương (biết đòn nào lấy máu), -Dsim.trace=true theo dõi mỗi 10 giây
 *   all                                                 campaign + weapons + bosses
 */
public final class BalanceSim {

    private BalanceSim() { }

    // ===== BOT =====

    /** Mức tay nghề của bot: càng thấp càng phản ứng chậm và nhắm lệch. */
    record Skill(String name, int decisionEvery, float aimNoisePx, int lookahead) { }

    static final Skill CASUAL = new Skill("tay mơ", 9, 22f, 30);
    static final Skill NORMAL_SKILL = new Skill("trung bình", 6, 12f, 56);
    static final Skill SKILLED = new Skill("giỏi", 4, 6f, 80);

    /** Mức tay nghề dùng cho cả báo cáo: -Dsim.skill=casual|normal|skilled (mặc định normal). */
    static final Skill AVERAGE = switch (System.getProperty("sim.skill", "normal")) {
        case "casual" -> CASUAL;
        case "skilled" -> SKILLED;
        default -> NORMAL_SKILL;
    };

    static final class Bot {
        private final Skill skill;
        private final Random rnd;
        private final Map<Object, float[]> last = new IdentityHashMap<>();
        private final Map<Object, float[]> vel = new IdentityHashMap<>();
        private int dx, dy;
        private Enemy target;
        private float targetNoise;

        Bot(Skill skill, long seed) { this.skill = skill; this.rnd = new Random(seed * 7919 + 13); }

        void act(GameSession s, int frame) {
            trackVelocities(s);
            Player p = s.getPlayer();
            if (frame % skill.decisionEvery() == 0) decide(s, p);
            p.setMovement(dx, dy);
        }

        private void trackVelocities(GameSession s) {
            for (Enemy e : s.getEnemies()) track(e, e.getX(), e.getY());
            if (last.size() > 400) { last.clear(); vel.clear(); }
        }

        private void track(Object o, float x, float y) {
            float[] l = last.get(o);
            if (l != null) vel.put(o, new float[]{x - l[0], y - l[1]});
            last.put(o, new float[]{x, y});
        }

        /**
         * Chọn một "ô đứng" trong tầm ±280 px quanh vị trí hiện tại: ô có ít đạn/va chạm dự đoán nhất trên đường đi tới đó,
         * canh nòng súng thẳng hàng với mục tiêu, và gần vật phẩm. Rồi đi về phía ô đó (như người chơi chọn khe hở trước khi đạn tới).
         */
        private void decide(GameSession s, Player p) {
            Enemy t = pickTarget(s, p);
            if (t != target) { target = t; targetNoise = (float) (rnd.nextGaussian() * skill.aimNoisePx()); }
            float muzzleOffset = p.getWeapon() == null ? p.getWidth() : p.getWeapon().getMuzzleX() - p.getX();
            double best = Double.MAX_VALUE;
            float bx = p.getX(), by = p.getY();
            for (int ox = -280; ox <= 280; ox += 40) {
                for (int oy = -80; oy <= 80; oy += 80) {
                    float tx = clampX(p, p.getX() + ox), ty = clampY(p.getY() + oy, p);
                    double cost = danger(s, p, tx, ty) + zoneCost(ty) + itemCost(s, p, tx, ty) + 0.004 * Math.hypot(tx - p.getX(), ty - p.getY());
                    if (target != null) cost += 0.04 * Math.abs(tx + muzzleOffset - (target.getCenterX() + targetNoise));
                    else cost += 0.01 * Math.abs(tx + p.getWidth() / 2f - 480);
                    if (cost < best) { best = cost; bx = tx; by = ty; }
                }
            }
            dx = Math.abs(bx - p.getX()) > 5 ? (int) Math.signum(bx - p.getX()) : 0;
            dy = Math.abs(by - p.getY()) > 5 ? (int) Math.signum(by - p.getY()) : 0;
        }

        private float clampX(Player p, float x) {
            int reserved = p.getWeapon() != null ? p.getWeapon().getReservedWidth() : 0;
            return Math.max(0, Math.min(x, 1000 - p.getWidth() - reserved));
        }

        private float clampY(float y, Player p) { return Math.max(30, Math.min(y, 600 - p.getHeight())); }

        /** Quái thấp nhất trên màn hình, nằm phía trên người chơi; ưu tiên thành viên boss. */
        private Enemy pickTarget(GameSession s, Player p) {
            Enemy best = null;
            double bestScore = Double.MAX_VALUE;
            for (Enemy e : s.getEnemies()) {
                if (!e.isAlive() || !e.isVisible() || e.isInvulnerable()) continue;
                if (e.getCenterY() > p.getY()) continue;
                double dxp = Math.abs(e.getCenterX() - p.getCenterX());
                double score = (p.getY() - e.getCenterY()) + 0.4 * dxp - (e.isBoss() ? 120 : 0);
                if (score < bestScore) { bestScore = score; best = e; }
            }
            return best;
        }

        private double zoneCost(float ty) { return 0.03 * Math.max(0, Math.abs(ty - 470) - 70); }

        private double itemCost(GameSession s, Player p, float tx, float ty) {
            float nx = tx + p.getWidth() / 2f, ny = ty + p.getHeight() / 2f;
            double best = 0;
            for (Item it : s.getItems()) {
                if (!it.isAlive()) continue;
                double d = Math.hypot(it.getCenterX() - nx, it.getCenterY() - ny);
                if (d > 420) continue;
                double w = switch (it.getType()) {
                    case PADDY -> p.getHpRatio() < 0.75 ? 0.40 : 0.12;
                    case STAR, STRAW_SHIELD, RED_WORM -> 0.30;
                    default -> 0.20;          // xu: người chơi thật nhặt phần lớn xu rơi
                };
                best = Math.min(best, -w * (420 - d) / 4.2);
            }
            return best;
        }

        /** Vị trí người chơi sau t frame khi đi thẳng về (tx, ty) với tốc độ tối đa rồi đứng yên. */
        private float[] pathAt(Player p, float tx, float ty, int t) {
            float ddx = tx - p.getX(), ddy = ty - p.getY();
            float dist = (float) Math.hypot(ddx, ddy);
            if (dist < 1e-3f) return new float[]{p.getX(), p.getY()};
            float travelled = Math.min(dist, p.getSpeed() * t);
            return new float[]{p.getX() + ddx / dist * travelled, p.getY() + ddy / dist * travelled};
        }

        /** Tổng sát thương dự đoán trong lookahead frame nếu đi tới ô (tx, ty) rồi đứng đó. */
        private double danger(GameSession s, Player p, float tx, float ty) {
            double total = 0;
            Rectangle pb = p.getBounds();
            int steps = skill.lookahead();
            for (Projectile b : s.getProjectiles()) {
                if (!b.isAlive() || b.isPlayerProjectile()) continue;
                Rectangle bb = b.getBounds();
                float vx = b.getDirX() * b.getSpeed(), vy = b.getDirY() * b.getSpeed();
                for (int t = 2; t <= steps; t += 2) {
                    float[] pos = pathAt(p, tx, ty, t);
                    Rectangle pr = new Rectangle(Math.round(pb.x + pos[0] - p.getX()), Math.round(pb.y + pos[1] - p.getY()), pb.width, pb.height);
                    if (pr.intersects(new Rectangle(bb.x + Math.round(vx * t), bb.y + Math.round(vy * t), bb.width, bb.height))) {
                        total += b.getDamage() * (1.0 + (steps - t) / (double) steps);
                        break;
                    }
                }
            }
            for (Enemy e : s.getEnemies()) {
                if (!e.isAlive() || !e.isVisible() || (e.isInvulnerable() && !e.isBoss()) || !e.isContactReady()) continue;   // boss đang lướt vẫn gây sát thương chạm
                Rectangle eb = e.getBounds();
                float[] v = vel.get(e);
                float evx = v == null ? 0 : v[0], evy = v == null ? 0 : v[1];
                for (int t = 2; t <= Math.min(steps, 40); t += 2) {
                    float[] pos = pathAt(p, tx, ty, t);
                    Rectangle pr = new Rectangle(Math.round(pb.x + pos[0] - p.getX()), Math.round(pb.y + pos[1] - p.getY()), pb.width, pb.height);
                    if (pr.intersects(new Rectangle(eb.x + Math.round(evx * t), eb.y + Math.round(evy * t), eb.width, eb.height))) {
                        total += e.getDamage() * 0.8 * (1.0 + (steps - t) / (double) steps);
                        break;
                    }
                }
            }
            for (Hazard h : s.getHazards()) {
                int dmg = h instanceof LightningStrike ls ? ls.getDamage() : h instanceof DamageZone ? 8 : h instanceof WarningLine ? 25 : 0;   // vạch báo lướt: người chơi thật thấy và tránh
                if (dmg == 0 || h.isDone()) continue;
                Rectangle hb = h.getBounds();
                for (int t = 4; t <= steps; t += 4) {
                    float[] pos = pathAt(p, tx, ty, t);
                    Rectangle pr = new Rectangle(Math.round(pb.x + pos[0] - p.getX()), Math.round(pb.y + pos[1] - p.getY()), pb.width, pb.height);
                    if (pr.intersects(hb)) { total += dmg * (h.isActive() ? 1.4 : 0.9); break; }
                }
            }
            return total;
        }
    }

    // ===== MỘT VÁN =====

    /** Thống kê chẩn đoán: số lần mất máu theo mức sát thương (chỉ số = mức sát thương, 0..199), cộng dồn qua mọi ván. */
    static final int[] HIST = new int[200];
    static final boolean TRACE = Boolean.getBoolean("sim.trace");

    record Result(boolean won, boolean died, int frames, int bossFrames, int damageTaken, int goldGained, int expGained, int kills,
                  int levelAfter, int weaponLevel, int bossDamage, int[] waveDamage, int waveReached) { }

    static Result play(PlayerProfile pf, SessionConfig cfg, long seed, Skill skill, int maxFrames) {
        GameSession s = new GameSession(cfg, new Random(seed));
        Player p = s.getPlayer();
        Bot bot = new Bot(skill, seed);
        int prevHp = p.getHp(), taken = 0, bossFrames = 0, f = 0;
        int[] bossDmg = {0};
        int[] waveDmg = new int[20];
        s.getEvents().subscribe(gameobject.type.EventType.PLAYER_DAMAGED, e -> {
            HIST[Math.min(199, Math.max(0, e.value()))]++;
            RunnerState st = s.getRunner() == null ? RunnerState.INTRO : s.getRunner().getState();
            if (st == RunnerState.BOSS_FIGHT || st == RunnerState.BOSS_WARNING) bossDmg[0] += e.value();
            else waveDmg[Math.min(19, Math.max(0, s.getWaveNumber()))] += e.value();
        });
        for (; f < maxFrames; f++) {
            if (s.getRunner() != null && s.getRunner().isWon()) break;
            if (!p.isAlive()) break;
            bot.act(s, f);
            s.update();
            if (TRACE && f % 800 == 0) {
                System.out.printf("  t=%3ds wave=%d state=%s hp=%d quái=%d%n", f / 80, s.getWaveNumber(), s.getRunner() == null ? "-" : s.getRunner().getState(), p.getHp(), s.getEnemies().size());
            }
            if (s.getRunner() != null && s.getRunner().getState() == RunnerState.BOSS_FIGHT) bossFrames++;
            int hp = p.getHp();
            if (hp < prevHp) taken += prevHp - hp;
            prevHp = hp;
        }
        boolean won = s.getRunner() != null && s.getRunner().isWon();
        p.saveTo(pf);
        StageResult r = s.buildResult(won);
        RewardSystem.settle(r, pf);
        return new Result(won, !p.isAlive(), f, bossFrames, taken, s.getGoldGained(), s.getExpGained(), s.getKillCount(), p.getLevel(),
                p.getWeapon() == null ? 0 : p.getWeapon().getLevel(), bossDmg[0], waveDmg, (s.getCycle() - 1) * 15 + s.getWaveNumber());
    }

    // ===== TỔNG HỢP NHIỀU LẦN CHẠY =====

    record Agg(double winRate, double sec, double bossSec, double dmg, double gold, int level, double weaponLevel) { }

    interface RunFactory { Result run(int i); }

    static Agg aggregate(int runs, RunFactory f) {
        double win = 0, sec = 0, boss = 0, dmg = 0, gold = 0, lvl = 0, wl = 0;
        int wonRuns = 0;
        for (int i = 0; i < runs; i++) {
            Result r = f.run(i);
            if (r.won()) { wonRuns++; sec += r.frames() / 80.0; boss += r.bossFrames() / 80.0; }
            win += r.won() ? 1 : 0;
            dmg += r.damageTaken();
            gold += r.goldGained();
            lvl += r.levelAfter();
            wl += r.weaponLevel();
        }
        return new Agg(win / runs, wonRuns == 0 ? 0 : sec / wonRuns, wonRuns == 0 ? 0 : boss / wonRuns, dmg / runs, gold / runs, (int) Math.round(lvl / runs), wl / runs);
    }

    // ===== CHÍNH SÁCH MUA SẮM CỦA NGƯỜI CHƠI GIẢ ĐỊNH =====

    /** Mua vũ khí theo thứ tự, dùng vũ khí mới nhất, dồn xu nâng cấp vũ khí đang dùng; điểm kỹ năng theo thứ tự cố định. */
    static void shop(PlayerProfile p, boolean buyWeapons) {
        WeaponType[] order = {WeaponType.BOMB_EGG, WeaponType.ROCKET_FEATHER, WeaponType.LEMON_LEAF};
        boolean progressed = true;
        while (progressed) {
            progressed = false;
            if (buyWeapons) {
                for (WeaponType t : order) {
                    if (p.getWeaponInventory().isOwned(t)) continue;
                    // chỉ mua khi đủ xu và vũ khí này đứng ngay sau vũ khí đang có
                    int need = GameData.get().weapon(t).price();
                    if (p.getGold() >= need) {
                        try { ShopService.buyWeapon(p, t); ShopService.selectWeapon(p, t); progressed = true; } catch (NotEnoughCoinException ignored) { }
                    }
                    break;
                }
            }
            WeaponType cur = p.getWeaponInventory().getSelectedWeapon();
            if (!p.getWeaponInventory().isMaxLevel(cur) && p.getGold() >= p.getWeaponInventory().getUpgradeCost(cur)
                    && !(buyWeapons && nextWeaponAffordableSoon(p, order))) {
                try { ShopService.upgradeWeapon(p, cur); progressed = true; } catch (NotEnoughCoinException ignored) { }
            }
        }
        learnSkills(p);
    }

    /** Điểm kỹ năng theo thứ tự cố định của người chơi giả định. */
    static void learnSkills(PlayerProfile p) {
        SkillType[] plan = {SkillType.POWER_PIERCE, SkillType.WIND_FIRERATE, SkillType.WIND_FIRERATE, SkillType.WIND_FIRERATE,
                SkillType.POWER_CRIT, SkillType.POWER_CRIT, SkillType.POWER_CRIT, SkillType.GOLD_REGEN, SkillType.GOLD_REGEN, SkillType.GOLD_REGEN};
        for (SkillType t : plan) ShopService.learnSkill(p, t);
    }

    /** Có vũ khí chưa mua mà xu hiện có đã quá nửa giá: ưu tiên dành xu mua thay vì nâng cấp. */
    private static boolean nextWeaponAffordableSoon(PlayerProfile p, WeaponType[] order) {
        for (WeaponType t : order) {
            if (p.getWeaponInventory().isOwned(t)) continue;
            return p.getGold() >= GameData.get().weapon(t).price() * 0.6;
        }
        return false;
    }

    // ===== BÁO CÁO =====

    private static PlayerProfile fresh(Difficulty d) {
        PlayerProfile p = PlayerProfile.createDefault();
        p.getSettings().setDifficulty(d);
        return p;
    }

    private static String fmt(double v) { return String.format("%.0f", v); }

    /** Đi hết 5 màn Cốt truyện liên tiếp, mua sắm giữa các màn; thua thì thử lại (giữ xu, EXP). */
    static void campaign(int runs, boolean buyWeapons, Difficulty diff) {
        System.out.println("\n### Chiến dịch liên tục, độ khó " + GameData.get().difficulty(diff).nameVi() + ", "
                + (buyWeapons ? "mua vũ khí theo giá" : "chỉ nâng cấp Hạt Ngô") + " (bot " + AVERAGE.name() + ", trung bình " + runs + " lần)\n");
        System.out.println("| Màn | Cấp vào màn | Vũ khí (cấp) | Thắng ngay lần đầu | Số lần thử TB | Thời gian thắng | Đánh boss | Máu mất (lần thắng) | Xu nhặt |");
        System.out.println("|---|---:|---|---:|---:|---:|---:|---:|---:|");
        int stages = GameData.get().stages().size();
        double[] first = new double[stages + 1], tries = new double[stages + 1], sec = new double[stages + 1], boss = new double[stages + 1],
                dmg = new double[stages + 1], gold = new double[stages + 1], lvl = new double[stages + 1], wl = new double[stages + 1];
        String[] wname = new String[stages + 1];
        for (int run = 0; run < runs; run++) {
            PlayerProfile pf = fresh(diff);
            for (int st = 1; st <= stages; st++) {
                shop(pf, buyWeapons);
                lvl[st] += pf.getLevel();
                WeaponType w = pf.getWeaponInventory().getSelectedWeapon();
                wname[st] = GameData.get().weapon(w).nameVi();
                wl[st] += pf.getWeaponInventory().getUpgradeLevel(w);
                int attempt = 0;
                while (true) {
                    attempt++;
                    Result r = play(pf, SessionConfig.story(pf, st), 1000L * run + 17 * st + attempt, AVERAGE, 80 * 420);
                    gold[st] += r.goldGained();
                    if (r.won()) {
                        if (attempt == 1) first[st]++;
                        sec[st] += r.frames() / 80.0;
                        boss[st] += r.bossFrames() / 80.0;
                        dmg[st] += r.damageTaken();
                        break;
                    }
                    if (attempt >= 8) break;
                }
                tries[st] += attempt;
            }
        }
        for (int st = 1; st <= stages; st++) {
            System.out.printf("| %d %s | %s | %s (%s) | %s%% | %.1f | %ss | %ss | %s | %s |%n", st, GameData.get().stage(st).nameVi(), fmt(lvl[st] / runs),
                    wname[st], fmt(wl[st] / runs), fmt(100 * first[st] / runs), tries[st] / runs, fmt(sec[st] / runs), fmt(boss[st] / runs),
                    fmt(dmg[st] / runs), fmt(gold[st] / runs));
        }
    }

    /** So sánh vũ khí trên cùng một màn: cấp người chơi cố định, không kỹ năng, vũ khí ở cấp nâng cấp 0, 5, 10. */
    static void weapons(int runs, int stage, int level) {
        System.out.println("\n### So sánh vũ khí ở màn " + stage + " (" + GameData.get().stage(stage).nameVi() + "), người chơi cấp " + level
                + " (" + GameData.get().level(level).maxHp() + " máu), chưa có kỹ năng, bot " + AVERAGE.name() + ", trung bình " + runs + " lần\n");
        System.out.println("| Vũ khí | Cấp nâng cấp | Tỉ lệ thắng | Thời gian thắng | Đánh boss | Máu mất | Quái hạ |");
        System.out.println("|---|---:|---:|---:|---:|---:|---:|");
        for (WeaponType w : WeaponType.values()) {
            for (int lv : new int[]{0, 5, 10}) {
                final int up = lv;
                double kills = 0;
                final double[] k = {0};
                Agg a = aggregate(runs, i -> {
                    PlayerProfile pf = fresh(Difficulty.NORMAL);
                    pf.setProgress(level, 0, 0);
                    giveWeapon(pf, w, up);
                    Result r = play(pf, SessionConfig.story(pf, stage), 5000L + i, AVERAGE, 80 * 420);
                    k[0] += r.kills();
                    return r;
                });
                System.out.printf("| %s | %d | %s%% | %ss | %ss | %s | %s |%n", GameData.get().weapon(w).nameVi(), lv, fmt(100 * a.winRate()), fmt(a.sec()),
                        fmt(a.bossSec()), fmt(a.dmg()), fmt(k[0] / runs));
            }
        }
    }

    private static void giveWeapon(PlayerProfile pf, WeaponType w, int upgrades) {
        pf.addGold(1_000_000);
        try {
            if (!pf.getWeaponInventory().isOwned(w)) ShopService.buyWeapon(pf, w);
            ShopService.selectWeapon(pf, w);
            for (int i = 0; i < upgrades; i++) ShopService.upgradeWeapon(pf, w);
        } catch (NotEnoughCoinException e) {
            throw new IllegalStateException(e);
        }
        pf.setProgress(pf.getLevel(), pf.getExp(), 0);
    }

    /** Đấu Boss riêng từng boss với vũ khí và cấp tiêu biểu. */
    static void bosses(int runs, Difficulty diff, WeaponType w, int up, int level) {
        System.out.println("\n### Đấu Boss, độ khó " + GameData.get().difficulty(diff).nameVi() + ", " + GameData.get().weapon(w).nameVi() + " cấp " + up
                + ", người chơi cấp " + level + " (" + GameData.get().level(level).maxHp() + " máu), bot " + AVERAGE.name() + ", trung bình " + runs + " lần\n");
        System.out.println("| Boss | Máu | Tỉ lệ thắng | Thời gian đánh | Máu mất |");
        System.out.println("|---|---:|---:|---:|---:|");
        for (BossType b : BossType.values()) {
            Agg a = aggregate(runs, i -> {
                PlayerProfile pf = fresh(diff);
                pf.setProgress(level, 0, 0);
                giveWeapon(pf, w, up);
                return play(pf, SessionConfig.boss(pf, b), 9000L + i, AVERAGE, 80 * 420);
            });
            System.out.printf("| %s | %d | %s%% | %ss | %s |%n", GameData.get().boss(b).nameVi(), GameData.get().boss(b).getHp(diff), fmt(100 * a.winRate()), fmt(a.bossSec()), fmt(a.dmg()));
        }
    }

    /** Chẩn đoán một màn: máu mất theo từng wave và theo trận boss với một cấu hình cố định. */
    static void diag(int runs, int stage, int level, WeaponType w, int up, Difficulty diff) {
        System.out.println("\n### Chẩn đoán màn " + stage + " (" + GameData.get().difficulty(diff).nameVi() + "), cấp " + level + ", " + GameData.get().weapon(w).nameVi()
                + " cấp " + up + ", trung bình " + runs + " lần\n");
        double[] wave = new double[20];
        double boss = 0, total = 0, sec = 0, bsec = 0, win = 0;
        for (int i = 0; i < runs; i++) {
            PlayerProfile pf = fresh(diff);
            pf.setProgress(level, 0, 0);
            giveWeapon(pf, w, up);
            learnSkills(pf);
            Result r = play(pf, SessionConfig.story(pf, stage), 7000L + i, AVERAGE, 80 * 420);
            for (int k = 0; k < 20; k++) wave[k] += r.waveDamage()[k];
            boss += r.bossDamage();
            total += r.damageTaken();
            sec += r.frames() / 80.0;
            bsec += r.bossFrames() / 80.0;
            win += r.won() ? 1 : 0;
        }
        StringBuilder sb = new StringBuilder("| Máu mất theo wave |");
        for (int k = 0; k < 20; k++) if (wave[k] > 0) sb.append(" w").append(k).append(": ").append(fmt(wave[k] / runs)).append(" |");
        System.out.println(sb);
        System.out.printf("| Boss: %s | Tổng: %s / %d máu | Thời gian %ss (boss %ss) | Thắng %s%% |%n", fmt(boss / runs), fmt(total / runs),
                GameData.get().level(level).maxHp(), fmt(sec / runs), fmt(bsec / runs), fmt(100 * win / runs));
        if (Boolean.getBoolean("sim.hist")) {
            StringBuilder h = new StringBuilder("| Mức sát thương x số lần/ván:");
            for (int v = 1; v < 200; v++) if (HIST[v] > 0) h.append(' ').append(v).append('x').append(fmt(HIST[v] / (double) runs));
            System.out.println(h + " |");
        }
    }

    /** Vô tận: người chơi cầm vũ khí/cấp cố định, chơi tới khi chết (hoặc hết thời gian); báo số wave đạt được. */
    static void endless(int runs, Difficulty diff, WeaponType w, int up, int level) {
        System.out.println("\n### Vô tận, độ khó " + GameData.get().difficulty(diff).nameVi() + ", " + GameData.get().weapon(w).nameVi() + " cấp " + up
                + ", người chơi cấp " + level + " (" + GameData.get().level(level).maxHp() + " máu), kỹ năng đã học, bot " + AVERAGE.name() + ", trung bình " + runs + " lần\n");
        double waves = 0, secs = 0, minW = 99, maxW = 0;
        for (int i = 0; i < runs; i++) {
            PlayerProfile pf = fresh(diff);
            pf.setProgress(level, 0, 0);
            giveWeapon(pf, w, up);
            learnSkills(pf);
            Result r = play(pf, SessionConfig.endless(pf), 5000L + i, AVERAGE, 80 * 1500);
            waves += r.waveReached();
            secs += r.frames() / 80.0;
            minW = Math.min(minW, r.waveReached());
            maxW = Math.max(maxW, r.waveReached());
        }
        System.out.printf("| Wave tích lũy đạt được TB: %s (thấp nhất %d, cao nhất %d; 15 wave = 1 chu kỳ) | Sống TB %ss |%n", fmt(waves / runs), (int) minW, (int) maxW, fmt(secs / runs));
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        GameData.get().load();
        SpriteCatalog.loadAll();
        String mode = args.length > 0 ? args[0] : "all";
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        System.out.println("# Mô phỏng cân bằng bằng bot\n");
        if (mode.equals("endless")) {
            // endless <lần> <VŨ_KHÍ> <cấp nâng cấp> <cấp người chơi> [ĐỘ_KHÓ]
            endless(runs, args.length > 5 ? Difficulty.valueOf(args[5]) : Difficulty.NORMAL, WeaponType.valueOf(args[2]),
                    Integer.parseInt(args[3]), Integer.parseInt(args[4]));
            return;
        }
        if (mode.equals("diag")) {
            int stage = Integer.parseInt(args[2]), level = Integer.parseInt(args[3]);
            diag(runs, stage, level, WeaponType.valueOf(args[4]), Integer.parseInt(args[5]), args.length > 6 ? Difficulty.valueOf(args[6]) : Difficulty.NORMAL);
            return;
        }
        if (mode.equals("campaign") || mode.equals("all")) {
            campaign(runs, false, Difficulty.NORMAL);
            campaign(runs, true, Difficulty.NORMAL);
            campaign(runs, true, Difficulty.EASY);
            campaign(runs, true, Difficulty.HARD);
        }
        if (mode.equals("weapons") || mode.equals("all")) {
            weapons(runs, 3, 10);
            weapons(runs, 5, 16);
        }
        if (mode.equals("bosses") && args.length > 4) {
            // bosses <lần> <VŨ_KHÍ> <cấp nâng cấp> <cấp người chơi> [ĐỘ_KHÓ]
            bosses(runs, args.length > 5 ? Difficulty.valueOf(args[5]) : Difficulty.NORMAL, WeaponType.valueOf(args[2]),
                    Integer.parseInt(args[3]), Integer.parseInt(args[4]));
        } else if (mode.equals("bosses") || mode.equals("all")) {
            bosses(runs, Difficulty.NORMAL, WeaponType.POPCORN, 3, 8);
            bosses(runs, Difficulty.NORMAL, WeaponType.BOMB_EGG, 3, 12);
        }
    }
}
