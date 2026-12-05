package tools;

import gameobject.Player;
import gameobject.Projectile;
import gameobject.ThunderCrow;
import gameobject.boss.AttackPattern;
import gameobject.boss.AttackPatternFactory;
import gameobject.boss.Boss;
import gameobject.boss.BossFactory;
import gameobject.boss.BossPhase;
import gameobject.boss.DamageZonesPattern;
import gameobject.boss.DashPattern;
import gameobject.boss.DuckCaptainBoss;
import gameobject.boss.LightningColumnPattern;
import gameobject.boss.LotusPattern;
import gameobject.boss.VolleyPattern;
import gameobject.data.BossDef;
import gameobject.data.GameData;
import gameobject.enemy.Enemy;
import gameobject.hazard.DamageZone;
import gameobject.hazard.Hazard;
import gameobject.hazard.LightningStrike;
import gameobject.hazard.LotusLeaf;
import gameobject.hazard.SlowZone;
import gameobject.hazard.WarningLine;
import gameobject.hazard.WindZone;
import gameobject.item.Item;
import gameobject.manager.BossEncounter;
import gameobject.manager.GameSession;
import gameobject.manager.RewardSystem;
import gameobject.manager.RunnerState;
import gameobject.manager.SessionConfig;
import gameobject.manager.StageResult;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.EnemyType;
import gameobject.type.EventType;
import gameobject.type.GameMode;
import gameobject.type.ItemType;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import userinterface.GameManager;
import userinterface.InputManager;
import userinterface.ScreenId;

/**
 * Kiểm tra tự động cho B7: vùng nguy hiểm, 5 boss (giai đoạn, kiểu tấn công, chế độ nhẹ/đầy đủ), chuỗi quái của Vịt Đầu Đàn,
 * hiệu ứng riêng của màn, chiêu cuối Quạ Sấm, chế độ Đấu Boss và các giao diện liên quan. Ảnh chụp: out/screens/4*.png.
 */
final class B7Checks {

    private static final InputManager IN = new InputManager();
    private static final GameManager GM = GameManager.getInstance();
    private static final int SHIELD = 10_000_000;

    private B7Checks() { }

    private static void check(boolean ok, String msg) { HealthCheck.check(ok, msg); }

    // ===== TIỆN ÍCH =====

    private static PlayerProfile cleared(int upTo) {
        PlayerProfile p = PlayerProfile.createDefault();
        for (int i = 1; i <= upTo; i++) p.markStageCleared(i);
        return p;
    }

    private static GameSession bossSession(BossType t, Difficulty d, PlayerProfile p) {
        GameSession s = new GameSession(new SessionConfig(GameMode.BOSS, 0, t, d, p), new Random(7), false);
        s.getPlayer().activateShield(SHIELD);
        s.getPlayer().setWeapon(null);                  // người chơi không bắn: để boss không bị hạ ngoài ý muốn trong lúc thử
        return s;
    }

    private static Boss spawn(GameSession s, BossType t, BossMode m) {
        Boss b = BossFactory.create(t, m, s);
        s.spawnEncounterMember(b);
        b.onSpawned();
        return b;
    }

    private static void frames(GameSession s, int n) { for (int i = 0; i < n; i++) s.update(); }

    /** Chạy tới khi điều kiện đúng; trả số frame đã chạy, hoặc -1 nếu quá giới hạn. */
    private static int until(GameSession s, BooleanSupplier cond, int max) {
        for (int i = 0; i < max; i++) {
            if (cond.getAsBoolean()) return i;
            s.update();
        }
        return cond.getAsBoolean() ? max : -1;
    }

    private static void kill(GameSession s, Enemy e) {
        e.takeDamage(99999);
        if (e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0);
    }

    private static List<Projectile> enemyShots(GameSession s) {
        List<Projectile> out = new ArrayList<>();
        for (Projectile p : s.getProjectiles()) if (p.isAlive() && !p.isPlayerProjectile()) out.add(p);
        return out;
    }

    private static <T extends Hazard> List<T> hazardsOf(GameSession s, Class<T> c) {
        List<T> out = new ArrayList<>();
        for (Hazard h : s.getHazards()) if (c.isInstance(h) && !h.isDone()) out.add(c.cast(h));
        return out;
    }

    private static <T extends AttackPattern> T patternOf(Boss b, Class<T> c) {
        for (AttackPattern p : b.getPatterns()) if (c.isInstance(p)) return c.cast(p);
        return null;
    }

    private static void hurtTo(Boss b, double ratio) {
        int target = (int) Math.floor(b.getMaxHp() * ratio);
        if (b.getHp() > target) b.takeDamage(b.getHp() - target);
    }

    private static int countType(GameSession s, EnemyType t) {
        int n = 0;
        for (Enemy e : s.getEnemies()) if (e.isAlive() && e.getType() == t) n++;
        return n;
    }

    private static List<Enemy> aliveMembers(GameSession s) {
        List<Enemy> out = new ArrayList<>();
        for (Enemy e : s.getEncounter().getMembers()) if (e.isAlive()) out.add(e);
        return out;
    }

    private static void step(int n) {
        for (int i = 0; i < n; i++) { GM.update(IN); IN.endFrame(); }
    }

    private static void press(int key) {
        IN.processKeyPressed(key);
        step(1);
        IN.processKeyReleased(key);
    }

    private static void snap(String name) throws Exception {
        BufferedImage img = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        GM.render(g);
        g.dispose();
        File f = new File("out/screens/" + name + ".png");
        f.getParentFile().mkdirs();
        ImageIO.write(img, "png", f);
    }

    // ===== CHẠY =====

    static void run() throws Exception {
        hazards();
        bossData();
        turkey();
        duckCaptain();
        mimi();
        thunderEagle();
        skyEagle();
        thunderCrow();
        stageEffects();
        bossRunner();
        screens();
    }

    // ---------------------------------------------------------------------------------------------
    private static void hazards() {
        // Lá sen: vòng đời và chặn đạn người chơi
        {
            GameSession s = new GameSession(SessionConfig.endless(PlayerProfile.createDefault()), new Random(1), false);
            LotusLeaf leaf = new LotusLeaf(300, 300, false, 100);
            s.spawnHazard(leaf);
            Projectile early = new Projectile(leaf.getCenterX(), leaf.getCenterY(), 10, 8, 0, -1, true, "proj_popcorn");
            s.spawnProjectiles(List.of(early));
            check(leaf.isTelegraphing() && leaf.getWidth() == 92 && leaf.getHeight() == 70 && !leaf.blocksBullets(), "Lá sen: lúc báo trước chưa chặn đạn; kích thước 92x70");
            s.update();
            check(early.isAlive(), "Lá sen đang báo trước: đạn bay xuyên qua");
            frames(s, LotusLeaf.TELEGRAPH_FRAMES + 2);
            check(leaf.isActive() && leaf.blocksBullets(), "Lá sen sang trạng thái ACTIVE sau 20 frame báo trước và chặn đạn");
            Projectile blocked = new Projectile(leaf.getCenterX(), leaf.getCenterY(), 10, 8, 0, -1, true, "proj_popcorn");
            Projectile enemyShot = new Projectile(leaf.getCenterX(), leaf.getCenterY(), 10, 0.5f, 0, 1, false, "proj_popcorn");
            s.spawnProjectiles(List.of(blocked, enemyShot));
            s.update();
            check(!blocked.isAlive() && enemyShot.isAlive(), "Lá sen ACTIVE: hủy đạn của người chơi, đạn của quái bay xuyên qua");
            frames(s, 120);
            check(leaf.isDone() && !s.getHazards().contains(leaf), "Lá sen hết hạn: mờ dần rồi bị xóa khỏi ván");
            LotusLeaf small = new LotusLeaf(0, 0, true, 50);
            check(small.getWidth() == 56 && small.getHeight() == 44, "Lá sen nhỏ (captain) 56x44");
        }
        // Vùng làm chậm
        {
            GameSession s = new GameSession(SessionConfig.endless(PlayerProfile.createDefault()), new Random(1), false);
            Player p = s.getPlayer();
            p.setX(100); p.setY(300);
            p.setMovement(1, 0);
            float x0 = p.getX();
            frames(s, 10);
            float free = p.getX() - x0;
            s.spawnHazard(new SlowZone(p.getX() - 20, 250, 400, 150, 0.6f, 5, 1000));
            frames(s, 10);                                 // báo trước 5 frame + vào ACTIVE
            float x1 = p.getX();
            frames(s, 10);
            float slowed = p.getX() - x1;
            check(Math.abs(free - 50) < 0.5f && Math.abs(slowed - 30) < 0.5f, "Vùng làm chậm: 10 frame đi " + free + " px bên ngoài, " + slowed + " px bên trong (x0,6)");
            p.setMovement(0, 0);
            s.getHazards().get(0).destroy();
        }
        // Gió đẩy
        {
            GameSession s = new GameSession(SessionConfig.endless(PlayerProfile.createDefault()), new Random(1), false);
            Player p = s.getPlayer();
            p.setX(300); p.setY(300);
            s.spawnHazard(new WindZone(true, 260, 1, 2.5f, 5, 500));
            frames(s, 8);
            float x1 = p.getX();
            frames(s, 10);
            check(Math.abs(p.getX() - x1 - 25f) < 0.6f, "Gió ngang đẩy người chơi sang phải 2,5 px mỗi frame (10 frame: " + (p.getX() - x1) + " px)");
            WindZone vertical = new WindZone(false, 100, -1, 2.5f, 5, 500);
            check(vertical.getWidth() == 140 && vertical.getHeight() == 600 && !vertical.isHorizontal(), "Gió dọc: dải rộng 140 px chạy hết chiều cao màn hình");
        }
        // Sét: chỉ báo trước, rồi gây sát thương MỘT lần
        {
            GameSession s = new GameSession(SessionConfig.endless(PlayerProfile.createDefault()), new Random(1), false);
            Player p = s.getPlayer();
            int hp0 = p.getHp();
            s.spawnHazard(new LightningStrike(p.getCenterX(), 15, 30, 12));
            frames(s, 20);
            check(p.getHp() == hp0, "Sét đang báo trước: chưa gây sát thương");
            frames(s, 40);
            check(p.getHp() == hp0 - 15 && hazardsOf(s, LightningStrike.class).isEmpty(), "Sét đánh: mất đúng 15 máu một lần, rồi biến mất (còn " + p.getHp() + "/" + hp0 + ")");
        }
        // Vùng sát thương
        {
            GameSession s = new GameSession(SessionConfig.endless(PlayerProfile.createDefault()), new Random(1), false);
            Player p = s.getPlayer();
            int hp0 = p.getHp();
            s.spawnHazard(new DamageZone(p.getCenterX() - 55, p.getCenterY() - 55, 6, 10, 400));
            frames(s, 8);
            check(p.getHp() == hp0, "Vùng sát thương đang báo trước: chưa mất máu");
            frames(s, 140);
            int lost = hp0 - p.getHp();
            check(lost >= 12 && lost <= 18 && lost % 6 == 0, "Đứng trong vùng sát thương: mất máu đều 6 mỗi lần (140 frame: mất " + lost + ")");
        }
        // Vạch báo trước
        {
            GameSession s = new GameSession(SessionConfig.endless(PlayerProfile.createDefault()), new Random(1), false);
            Player p = s.getPlayer();
            int hp0 = p.getHp();
            WarningLine line = new WarningLine(p.getY() - 20, 100, 60);
            s.spawnHazard(line);
            frames(s, 100);
            check(p.getHp() == hp0 && line.isDone() && line.isOverlay() && line.getEffect() == gameobject.type.HazardEffect.NONE,
                    "Vạch báo trước dash: không gây hại, vẽ phủ trên, tự biến mất");
        }
    }

    // ---------------------------------------------------------------------------------------------
    private static void bossData() {
        // máu theo số hit của độ khó
        boolean hpOk = true;
        StringBuilder bad = new StringBuilder();
        for (BossType t : BossType.values()) {
            for (Difficulty d : Difficulty.values()) {
                GameSession s = bossSession(t, d, PlayerProfile.createDefault());
                Boss b = BossFactory.create(t, BossMode.BOSS_MODE, s);
                int want = GameData.get().boss(t).hits()[d.ordinal()] * BossDef.HP_PER_HIT;
                if (b.getMaxHp() != want) { hpOk = false; bad.append(t).append('/').append(d).append(' '); }
                if (d != Difficulty.EASY && GameData.get().boss(t).getHp(d) <= GameData.get().boss(t).getHp(Difficulty.values()[d.ordinal() - 1])) { hpOk = false; bad.append("thứ tự ").append(t).append(' '); }
            }
        }
        check(hpOk, "Máu boss = số hit x 10 theo độ khó cho cả 5 boss x 3 độ khó, và tăng dần Dễ < Thường < Khó" + (hpOk ? "" : " (sai: " + bad + ")"));

        // mọi giai đoạn của mọi boss ở cả hai chế độ tạo được kiểu tấn công (khóa trong CSV đều hợp lệ)
        boolean allCreate = true;
        String why = "";
        int totalPatterns = 0;
        for (BossType t : BossType.values()) {
            for (BossMode m : BossMode.values()) {
                for (Difficulty d : Difficulty.values()) {
                    GameSession s = bossSession(t, d, PlayerProfile.createDefault());
                    Boss b = BossFactory.create(t, m, s);
                    for (BossPhase ph : BossFactory.phasesOf(t, m, d.ordinal())) {
                        for (String key : ph.getPatterns()) {
                            try {
                                if (AttackPatternFactory.create(key, ph, b, s) != null) totalPatterns++;
                            } catch (RuntimeException e) {
                                allCreate = false;
                                why = t + "/" + m + "/" + key + ": " + e.getMessage();
                            }
                        }
                    }
                }
            }
        }
        check(allCreate && totalPatterns > 60, "Mọi khóa kiểu tấn công trong boss_phases.csv đều tạo được (" + totalPatterns + " pattern kiểm tra)" + why);
        boolean threw = false;
        try {
            GameSession s = bossSession(BossType.BOSS_TURKEY, Difficulty.NORMAL, PlayerProfile.createDefault());
            AttackPatternFactory.create("KHONG_CO", BossFactory.phasesOf(BossType.BOSS_TURKEY, BossMode.STORY, 1).get(0), BossFactory.create(BossType.BOSS_TURKEY, BossMode.STORY, s), s);
        } catch (IllegalArgumentException e) { threw = true; }
        check(threw, "Khóa kiểu tấn công gõ sai trong CSV bị báo lỗi rõ ràng");

        // số giai đoạn
        int[][] phaseCount = {{2, 2}, {2, 2}, {1, 1}, {1, 1}, {3, 3}};
        boolean pcOk = true;
        for (BossType t : BossType.values()) {
            if (BossFactory.phasesOf(t, BossMode.STORY, 1).size() != phaseCount[t.ordinal()][0]
                    || BossFactory.phasesOf(t, BossMode.BOSS_MODE, 1).size() != phaseCount[t.ordinal()][1]) pcOk = false;
        }
        check(pcOk, "Số giai đoạn: Gà Tây 2, Vịt Đầu Đàn 2 (+chuỗi), Mimi 1, Tướng Ưng Sấm 1, Thiên Ưng 3");

        // bay vào sân
        GameSession s = bossSession(BossType.BOSS_TURKEY, Difficulty.NORMAL, PlayerProfile.createDefault());
        Boss b = spawn(s, BossType.BOSS_TURKEY, BossMode.STORY);
        check(b.getY() < 0 && b.isInvulnerable() && b.isBoss() && b.getType() == null, "Boss xuất hiện phía trên màn hình, bất tử lúc bay vào");
        frames(s, 20);
        Projectile shot = new Projectile(b.getCenterX(), b.getY() + 10, 50, 1, 0, 0, true, "proj_popcorn");
        s.spawnProjectiles(List.of(shot));
        s.update();
        check(b.getHp() == b.getMaxHp(), "Boss đang bay vào (còn ngoài màn hình): đạn không gây sát thương");
        int enter = until(s, () -> !b.isEntering(), 300);
        check(enter > 0 && Math.abs(b.getY() - Boss.REST_Y) < 0.01f && !b.isInvulnerable(), "Boss vào sân xong ở độ cao " + Boss.REST_Y + " sau khoảng " + enter + " frame rồi nhận sát thương");
        var turkeyDef = GameData.get().boss(BossType.BOSS_TURKEY);
        check(b.getBulletDamage() == turkeyDef.bulletDamage() && b.getBulletSpeed() == turkeyDef.bulletSpeed(),
                "Đạn Gà Tây: sát thương " + turkeyDef.bulletDamage() + ", tốc độ " + turkeyDef.bulletSpeed() + " (đọc từ bosses.csv)");
        float xr = b.getX();
        frames(s, 40);
        check(Math.abs(b.getX() - xr) > 20, "Boss đi ngang qua lại sau khi vào sân");
    }

    // ---------------------------------------------------------------------------------------------
    private static void turkey() {
        // loạt đạn quạt theo độ khó
        int[] exp = {5, 7, 9};
        boolean volleyOk = true;
        for (Difficulty d : Difficulty.values()) {
            GameSession s = bossSession(BossType.BOSS_TURKEY, d, PlayerProfile.createDefault());
            spawn(s, BossType.BOSS_TURKEY, BossMode.STORY);
            int f = until(s, () -> !enemyShots(s).isEmpty(), 600);
            int n = enemyShots(s).size();
            if (f < 0 || n != exp[d.ordinal()]) volleyOk = false;
        }
        check(volleyOk, "Gà Tây bắn loạt quạt 5 / 7 / 9 viên theo độ khó Dễ / Thường / Khó");

        // đổi giai đoạn ở 50% máu
        for (BossMode m : BossMode.values()) {
            GameSession s = bossSession(BossType.BOSS_TURKEY, Difficulty.NORMAL, PlayerProfile.createDefault());
            Boss b = spawn(s, BossType.BOSS_TURKEY, m);
            int[] changes = {0};
            s.getEvents().subscribe(EventType.BOSS_PHASE_CHANGED, e -> changes[0]++);
            until(s, () -> !b.isEntering(), 300);
            frames(s, 5);
            check(b.getCurrentPhaseNumber() == 1 && changes[0] == 0, "Gà Tây " + m + ": giai đoạn 1 khi máu đầy, chưa có sự kiện đổi giai đoạn");
            hurtTo(b, 0.51);
            frames(s, 3);
            check(b.getCurrentPhaseNumber() == 1 && changes[0] == 0, "Gà Tây " + m + ": máu 51% vẫn ở giai đoạn 1");
            int effectsBefore = s.getEffects().size();
            hurtTo(b, 0.50);
            frames(s, 2);
            check(b.getCurrentPhaseNumber() == 2 && changes[0] == 1 && s.getEffects().size() > effectsBefore,
                    "Gà Tây " + m + ": máu 50% sang giai đoạn 2, phát sự kiện BOSS_PHASE_CHANGED, có hiệu ứng chớp sáng và rung");
            int escorts = 0;
            for (int i = 0; i < 400; i++) { s.update(); escorts = Math.max(escorts, countType(s, EnemyType.BRAINWASHED_CHICKEN)); }
            if (m == BossMode.STORY) check(escorts == 0, "Gà Tây bản Cốt truyện: giai đoạn 2 không sinh quái hộ tống");
            else check(escorts >= 2, "Gà Tây bản Đấu Boss: giai đoạn 2 gọi 2 Gà tẩy não hộ tống (đang có " + escorts + ")");
        }
        // đứng khựng sau khi đổi giai đoạn
        {
            GameSession s = bossSession(BossType.BOSS_TURKEY, Difficulty.NORMAL, PlayerProfile.createDefault());
            Boss b = spawn(s, BossType.BOSS_TURKEY, BossMode.STORY);
            until(s, () -> !b.isEntering(), 300);
            frames(s, 10);
            hurtTo(b, 0.5);
            s.update();                                      // frame đổi giai đoạn
            float x0 = b.getX();
            frames(s, 10);
            check(Math.abs(b.getX() - x0) < 0.01f, "Đổi giai đoạn: boss đứng khựng một thoáng (" + Boss.PHASE_PAUSE_FRAMES + " frame)");
            frames(s, 40);
            check(Math.abs(b.getX() - x0) > 1f, "Hết khựng boss lại di chuyển");
        }
    }

    // ---------------------------------------------------------------------------------------------
    private static void duckCaptain() {
        BossType T = BossType.BOSS_DUCK_CAPTAIN;
        // mở màn bằng Gà tẩy não
        {
            GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
            DuckCaptainBoss b = (DuckCaptainBoss) spawn(s, T, BossMode.STORY);
            check(countType(s, EnemyType.BRAINWASHED_CHICKEN) == 1 && b.isWaitingForGuard() && b.getGuard() != null, "Vịt Đầu Đàn: xuất hiện cùng 1 Gà tẩy não, boss chờ ngoài màn hình");
            frames(s, 40);
            check(b.getY() < 0 && b.isInvulnerable(), "Còn Gà tẩy não: boss chưa vào sân và chưa bị bắn trúng được");
            Enemy g = b.getGuard();
            kill(s, g);
            s.update();
            int f = until(s, () -> !b.isEntering(), 300);
            check(f > 0 && Math.abs(b.getY() - Boss.REST_Y) < 0.01f, "Hạ xong Gà tẩy não: boss bay vào sân");
        }
        // lá sen: tối đa 2 (Cốt truyện), 3 (Đấu Boss)
        for (BossMode m : BossMode.values()) {
            GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
            DuckCaptainBoss b = (DuckCaptainBoss) spawn(s, T, m);
            kill(s, b.getGuard());
            int maxLeaves = 0;
            for (int i = 0; i < 2400; i++) {
                s.update();
                maxLeaves = Math.max(maxLeaves, hazardsOf(s, LotusLeaf.class).size());
                if (m == BossMode.BOSS_MODE) for (Enemy e : s.getEnemies()) if (e.getType() == EnemyType.BRAINWASHED_CHICKEN && e.getY() > 400) e.destroy();
            }
            int want = m == BossMode.STORY ? 2 : 3;
            check(maxLeaves == want, "Vịt Đầu Đàn " + m + ": lá sen nhiều nhất cùng lúc = " + maxLeaves + " (quy định " + want + ")");
            if (m == BossMode.BOSS_MODE) check(b.getPatterns().stream().anyMatch(p -> p instanceof LotusPattern), "Bản Đấu Boss có thêm chiêu gọi Gà tẩy não thỉnh thoảng (SPAWN_G_OCCASIONAL)");
        }
        // tách đôi ở 50% rồi hạ cả hai
        for (BossMode m : BossMode.values()) {
            GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
            DuckCaptainBoss b = (DuckCaptainBoss) spawn(s, T, m);
            kill(s, b.getGuard());
            until(s, () -> !b.isEntering(), 400);
            frames(s, 10);
            hurtTo(b, 0.5);
            frames(s, 3);
            BossEncounter enc = s.getEncounter();
            List<Enemy> alive = aliveMembers(s);
            boolean twoCaptains = alive.size() == 2 && alive.stream().allMatch(e -> e instanceof DuckCaptainBoss);
            check(!b.isAlive() && twoCaptains, "Vịt Đầu Đàn " + m + ": dưới 50% máu tách đôi thành 2 captain, boss chính biến mất");
            DuckCaptainBoss c0 = (DuckCaptainBoss) alive.get(0);
            int captainHits = GameData.get().phasesFor(T, m).stream().map(p -> p.param("captain_hits", 1)).filter(v -> v != null && !v.isBlank())
                    .mapToInt(Integer::parseInt).findFirst().orElse(-1);
            check(captainHits > 0 && c0.getMaxHp() == captainHits * BossDef.HP_PER_HIT && c0.getWidth() == Math.round(188 * 0.6f) && c0.getHeight() == Math.round(132 * 0.6f),
                    "Captain: " + captainHits + " hit = " + captainHits * BossDef.HP_PER_HIT + " máu (độ Thường, boss_phases.csv), kích thước thu nhỏ 0,6 (" + c0.getWidth() + "x" + c0.getHeight() + ")");
            check(!enc.isCleared() && Math.abs(enc.getHpRatio() - 1f) < 0.001f, "Sau khi tách: trận chưa kết thúc, thanh máu tính theo hai captain (đầy)");
            frames(s, 600);
            boolean lotusSmall = hazardsOf(s, LotusLeaf.class).stream().anyMatch(l -> l.getWidth() == LotusLeaf.SMALL_W);
            check(lotusSmall, "Captain dựng lá sen NHỎ");
            for (Enemy e : alive) kill(s, e);
            s.update();
            if (m == BossMode.STORY) {
                check(enc.isCleared() && enc.getPendingChainCount() == 0, "Cốt truyện: hạ cả hai captain là thắng");
            } else {
                check(!enc.isCleared() && enc.getPendingChainCount() == 2, "Đấu Boss: hạ 2 captain, còn chuỗi quái nhỏ chờ (còn 2 bước sau khi bước 1 đã sinh)");
                List<Enemy> robots = aliveMembers(s);
                check(robots.size() == 2 && robots.stream().allMatch(e -> e.getType() == EnemyType.ROBOT_CHICKEN && e.getMaxHp() == 80),
                        "Bước 1: 2 Gà Robot, mỗi con 8 hit = 80 máu, sinh ngay khi hạ 2 captain");
                for (Enemy e : robots) kill(s, e);
                s.update();
                List<Enemy> soldiers = aliveMembers(s);
                check(soldiers.size() == 2 && soldiers.stream().allMatch(e -> e.getType() == EnemyType.SOLDIER_DUCK && e.getMaxHp() == 40) && !enc.isCleared(),
                        "Bước 2: 2 Vịt lính, mỗi con 4 hit = 40 máu");
                for (Enemy e : soldiers) kill(s, e);
                s.update();
                List<Enemy> chickens = aliveMembers(s);
                check(chickens.size() == 2 && chickens.stream().allMatch(e -> e.getType() == EnemyType.BRAINWASHED_CHICKEN && e.getMaxHp() == 10) && !enc.isCleared(),
                        "Bước 3: 2 Gà tẩy não, mỗi con 1 hit = 10 máu; hạ hết mới thắng");
                kill(s, chickens.get(0));
                s.update();
                check(!enc.isCleared(), "Còn một Gà tẩy não: chưa thắng");
                kill(s, chickens.get(1));
                s.update();
                check(enc.isCleared() && enc.getPendingChainCount() == 0, "Hạ con cuối của chuỗi: trận Đấu Boss kết thúc");
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    private static void mimi() {
        BossType T = BossType.BOSS_MIMI;
        GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
        Boss b = spawn(s, T, BossMode.STORY);
        Player p = s.getPlayer();
        int f = until(s, () -> !enemyShots(s).isEmpty(), 600);
        Projectile first = f < 0 ? null : enemyShots(s).get(0);
        check(first != null && Math.abs(first.getSpeed() - 6.0f) < 0.01f, "Mimi: đạn nhanh tốc độ 6,0");
        float dx = p.getCenterX() - first.getCenterX(), dy = p.getCenterY() - first.getCenterY();
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float dot = (dx * first.getDirX() + dy * first.getDirY()) / len;
        check(dot > 0.97f, "Mimi: viên đạn đầu nhắm thẳng vào người chơi (cos góc lệch " + String.format("%.3f", dot) + ")");
        // đếm các loạt quạt (>= 5 viên sinh cùng frame) trong 1200 frame
        Set<Projectile> seen = new HashSet<>();
        int volleys = 0, singles = 0;
        List<Integer> volleyFrames = new ArrayList<>();
        for (int i = 0; i < 1200; i++) {
            s.update();
            int fresh = 0;
            for (Projectile q : enemyShots(s)) if (seen.add(q)) fresh++;
            if (fresh >= 5) { volleys++; volleyFrames.add(i); }
            else if (fresh >= 1) singles++;
            p.activateShield(SHIELD);
        }
        boolean spacing = volleyFrames.size() >= 2 && Math.abs((volleyFrames.get(1) - volleyFrames.get(0)) - 240) <= 2;
        check(volleys >= 3 && singles >= 10 && spacing, "Mimi: bắn nhắm liên tục (" + singles + " lần) và nhả chùm quạt 7 viên cách nhau 240 frame (" + volleys + " chùm)");
        var mimiDef = GameData.get().boss(BossType.BOSS_MIMI);
        check(b.getBulletSpeed() == mimiDef.bulletSpeed() && b.getFireCooldownFrames() == mimiDef.fireCooldownFrames(),
                "Mimi: đọc tốc độ đạn (" + mimiDef.bulletSpeed() + ") và thời gian hồi (" + mimiDef.fireCooldownFrames() + ") từ bosses.csv");
    }

    // ---------------------------------------------------------------------------------------------
    private static void thunderEagle() {
        BossType T = BossType.BOSS_THUNDER_EAGLE;
        // bản Cốt truyện: sét và gió, không lướt
        {
            GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
            Boss b = spawn(s, T, BossMode.STORY);
            boolean sawStrike = false, sawWind = false, everInvuln = false, offscreen = false;
            LightningStrike strike = null;
            for (int i = 0; i < 1500; i++) {
                s.update();
                if (!hazardsOf(s, LightningStrike.class).isEmpty()) { sawStrike = true; if (strike == null) strike = hazardsOf(s, LightningStrike.class).get(0); }
                if (!hazardsOf(s, WindZone.class).isEmpty()) sawWind = true;
                if (!b.isEntering() && b.isInvulnerable()) everInvuln = true;
                if (b.getX() > 1000 || b.getX() + b.getWidth() < 0) offscreen = true;
            }
            check(sawStrike && sawWind, "Tướng Ưng Sấm: dựng cột sét và vùng gió");
            check(!everInvuln && !offscreen && patternOf(b, DashPattern.class) == null, "Tướng Ưng Sấm bản Cốt truyện: không có lướt ra khỏi màn hình");
            check(patternOf(b, LightningColumnPattern.class).getTelegraphFrames() == 120, "Sét báo trước 1,5 giây = 120 frame ở độ Thường");
            check(enemyShots(s).isEmpty(), "Tướng Ưng Sấm không bắn đạn thường");
        }
        // báo trước sét theo độ khó
        {
            int[] want = {160, 120, 80};
            boolean ok = true;
            for (Difficulty d : Difficulty.values()) {
                GameSession s = bossSession(T, d, PlayerProfile.createDefault());
                Boss b = spawn(s, T, BossMode.STORY);
                frames(s, 150);
                LightningColumnPattern lp = patternOf(b, LightningColumnPattern.class);
                if (lp == null || lp.getTelegraphFrames() != want[d.ordinal()]) ok = false;
            }
            check(ok, "Thời gian báo trước sét 2,0 / 1,5 / 1,0 giây theo độ khó Dễ / Thường / Khó");
        }
        // bản Đấu Boss: lướt ra khỏi màn
        {
            GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
            Boss b = spawn(s, T, BossMode.BOSS_MODE);
            DashPattern dp = null;
            boolean wentOff = false, sawLine = false, invulnWhileOff = true, noDamageDuringDash = true, returned = false;
            int hpBefore = b.getMaxHp();
            for (int i = 0; i < 1400 && !returned; i++) {
                s.update();
                if (dp == null) dp = patternOf(b, DashPattern.class);
                if (dp != null && dp.isDashing()) {
                    if (!hazardsOf(s, WarningLine.class).isEmpty()) sawLine = true;
                    if (b.getX() > 1000 || b.getX() + b.getWidth() < 0) {
                        wentOff = true;
                        if (!b.isInvulnerable()) invulnWhileOff = false;
                    }
                    Projectile shot = new Projectile(b.getCenterX(), b.getCenterY(), 50, 1, 0, 0, true, "proj_popcorn");
                    s.spawnProjectiles(List.of(shot));
                    if (b.getHp() != hpBefore) noDamageDuringDash = false;
                }
                if (dp != null && dp.getDashesDone() >= 1) returned = true;
            }
            check(dp != null && wentOff && sawLine, "Tướng Ưng Sấm bản Đấu Boss: bay ra khỏi màn hình, có vạch báo trước");
            check(invulnWhileOff && noDamageDuringDash, "Lúc lướt boss bất tử (đạn trúng không mất máu)");
            check(returned, "Sau khi lướt boss bay vào lại từ phía trên");
            frames(s, 200);
            check(!b.isInvulnerable() && !b.isEntering() && Math.abs(b.getY() - Boss.REST_Y) < 25, "Boss vào lại xong thì nhận sát thương trở lại");
        }
    }

    // ---------------------------------------------------------------------------------------------
    private static void skyEagle() {
        BossType T = BossType.BOSS_SKY_EAGLE;
        for (BossMode m : BossMode.values()) {
            GameSession s = bossSession(T, Difficulty.NORMAL, PlayerProfile.createDefault());
            Boss b = spawn(s, T, m);
            until(s, () -> !b.isEntering(), 300);
            frames(s, 10);
            check(b.getCurrentPhaseNumber() == 1 && patternOf(b, VolleyPattern.class) != null && patternOf(b, DashPattern.class) == null,
                    "Thiên Ưng " + m + ": giai đoạn 1 chỉ bắn chùm quạt (chiêu của Gà Tây)");
            hurtTo(b, 0.49);
            frames(s, 3);
            DashPattern dp = patternOf(b, DashPattern.class);
            int want = m == BossMode.STORY ? 3 : 5;
            check(b.getCurrentPhaseNumber() == 2 && dp != null && dp.getTotalDashes() == want && patternOf(b, VolleyPattern.class) != null,
                    "Thiên Ưng " + m + ": máu dưới 50% thêm lướt (" + (dp == null ? "-" : dp.getTotalDashes()) + " lần ở độ Thường, quy định " + want + "), vẫn giữ chùm quạt");
            int effectsBefore = s.getEffects().size();
            hurtTo(b, 0.09);
            frames(s, 1);
            // chờ boss lướt xong nếu đang lướt (bất tử) rồi mới đổi giai đoạn
            until(s, () -> b.getCurrentPhaseNumber() == 3, 2000);
            check(b.getCurrentPhaseNumber() == 3 && s.getEffects().size() >= effectsBefore, "Thiên Ưng " + m + ": máu dưới 10% sang giai đoạn 3");
            until(s, () -> !b.isEntering(), 300);
            frames(s, 120);
            float cx = (1000 - b.getWidth()) / 2f;
            check(b.isStationary() && Math.abs(b.getX() - cx) < 2 && Math.abs(b.getY() - Boss.REST_Y) < 2, "Thiên Ưng giai đoạn 3: đứng yên ở giữa, độ cao cố định");
            int maxZones = 0;
            for (int i = 0; i < 1500; i++) { s.update(); maxZones = Math.max(maxZones, hazardsOf(s, DamageZone.class).size()); }
            int wantZones = m == BossMode.STORY ? 2 : 3;
            check(maxZones == wantZones, "Thiên Ưng " + m + ": số vùng sát thương cùng lúc nhiều nhất " + maxZones + " (độ Thường: " + wantZones + ")");
            check(patternOf(b, DamageZonesPattern.class).getMaxZones() == wantZones, "Mật độ vùng sát thương đọc đúng từ zone_density");
        }
        // mật độ theo độ khó (Đấu Boss: low|mid|high)
        int[] wantHigh = {2, 3, 5};
        boolean ok = true;
        for (Difficulty d : Difficulty.values()) {
            GameSession s = bossSession(T, d, PlayerProfile.createDefault());
            Boss b = spawn(s, T, BossMode.BOSS_MODE);
            until(s, () -> !b.isEntering(), 300);
            frames(s, 5);
            hurtTo(b, 0.05);
            until(s, () -> b.getCurrentPhaseNumber() == 3, 2000);
            frames(s, 3);
            DamageZonesPattern dz = patternOf(b, DamageZonesPattern.class);
            if (dz == null || dz.getMaxZones() != wantHigh[d.ordinal()]) ok = false;
        }
        check(ok, "Đấu Boss: tối đa 2 / 3 / 5 vùng sát thương theo độ khó Dễ / Thường / Khó");
    }

    // ---------------------------------------------------------------------------------------------
    private static void thunderCrow() {
        PlayerProfile locked = cleared(1);
        GameSession s0 = new GameSession(SessionConfig.endless(locked), new Random(1), false);
        check(!s0.getPlayer().hasSpecialSkill() && !s0.getPlayer().useSpecialSkill(), "Chưa thắng màn 2: chưa có chiêu cuối Quạ Sấm");
        PlayerProfile pf = cleared(2);
        GameSession s = new GameSession(SessionConfig.endless(pf), new Random(1), false);
        Player p = s.getPlayer();
        p.activateShield(SHIELD);
        p.setWeapon(null);
        check(p.hasSpecialSkill() && p.getSpecialSkill() instanceof ThunderCrow && p.getSpecialSkill().isReady(), "Thắng màn 2: mở khóa Quạ Sấm, sẵn sàng dùng");

        p.setY(150);                                   // Gà Robot luôn chốt ở độ cao 80, nên đưa người chơi lên gần chúng
        Enemy near = s.spawnEnemy(EnemyType.ROBOT_CHICKEN, 440);
        Enemy far = s.spawnEnemy(EnemyType.ROBOT_CHICKEN, 20);
        frames(s, 120);                                // để Gà Robot bay vào và chốt vị trí
        Enemy crow = s.spawnEnemy(EnemyType.CROW, 600);
        crow.setY(300);
        int nearHp = near.getHp(), farHp = far.getHp();
        Projectile bullet = new Projectile(p.getCenterX(), p.getCenterY() + 60, 8, 0.1f, 0, 1, false, "proj_popcorn");
        Projectile bulletFar = new Projectile(60, 120, 8, 0.1f, 0, 1, false, "proj_popcorn");
        s.spawnProjectiles(List.of(bullet, bulletFar));
        check(p.useSpecialSkill() && p.getSpecialSkill().isActive() && !p.useSpecialSkill(), "R: dùng được Quạ Sấm, dùng lần nữa ngay thì không được");
        frames(s, 8);
        ThunderCrow tc = (ThunderCrow) p.getSpecialSkill();
        check(tc.getRadius() > 90 && tc.getRadius() < 150, "Vòng sấm lan dần: sau 8 frame bán kính " + Math.round(tc.getRadius()) + " px");
        check(near.getHp() == nearHp - 80 && !bullet.isAlive() && far.getHp() == farHp && bulletFar.isAlive(),
                "Quái và đạn gần bị trúng ngay (quái -80 máu, đạn bị xóa); quái và đạn xa chưa bị");
        frames(s, 20);
        check(crow.isDead() || !crow.isAlive(), "Quạ (20 máu) trong vòng bị hạ");
        frames(s, 40);
        check(far.getHp() == farHp - 80 && near.getHp() == nearHp - 80 && !bulletFar.isAlive(), "Vòng lan hết: mỗi quái chỉ bị trúng MỘT lần (-80), đạn ở xa cũng bị xóa");
        check(!tc.isActive() && !tc.isReady() && tc.getReadyRatio() < 0.1f, "Sau khi tác dụng: bắt đầu hồi chiêu");
        frames(s, ThunderCrow.COOLDOWN);
        check(tc.isReady() && p.useSpecialSkill(), "Sau " + ThunderCrow.COOLDOWN + " frame (15 giây) dùng lại được");

        // boss chỉ chịu 1/4 sát thương
        GameSession sb = bossSession(BossType.BOSS_TURKEY, Difficulty.NORMAL, pf);
        Boss boss = spawn(sb, BossType.BOSS_TURKEY, BossMode.STORY);
        until(sb, () -> !boss.isEntering(), 300);
        int hp = boss.getHp();
        sb.getPlayer().setY(300);
        sb.getPlayer().useSpecialSkill();
        frames(sb, 55);
        check(hp - boss.getHp() == 20, "Quạ Sấm lên boss: chỉ trừ 20 máu (1/4 của 80), thực tế " + (hp - boss.getHp()));
    }

    // ---------------------------------------------------------------------------------------------
    private static void stageEffects() {
        // màn 1 không có hiệu ứng; màn 2 có vùng chậm; màn 4 có sét và gió
        int[] stages = {1, 2, 4};
        for (int stage : stages) {
            PlayerProfile pf = PlayerProfile.createDefault();
            GameSession s = new GameSession(SessionConfig.story(pf, stage), new Random(11));
            s.getPlayer().activateShield(SHIELD);
            Set<Hazard> seen = new HashSet<>();
            boolean spawnedOutsideWave = false, spacingOk = true, nearPlayer = false;
            int maxSlow = 0, maxWind = 0, maxLightning = 0;
            int lightningDamage = -1, lightningTelegraph = -1, windTelegraph = -1;
            boolean horizontalFull = true;
            for (int i = 0; i < 9000 && !s.getRunner().isFinished(); i++) {
                RunnerState st = s.getRunner().getState();
                if (st == RunnerState.BOSS_FIGHT) break;
                for (Enemy e : s.getEnemies()) if (e.isAlive() && e.getY() > 360) e.destroy();      // không để quái chạm người chơi
                s.update();
                for (Hazard h : s.getHazards()) {
                    if (seen.add(h)) {
                        if (st != RunnerState.WAVE_ACTIVE) spawnedOutsideWave = true;
                        if (h instanceof SlowZone z) {
                            float dx = z.getCenterX() - s.getPlayer().getCenterX(), dy = z.getCenterY() - s.getPlayer().getCenterY();
                            if (Math.sqrt(dx * dx + dy * dy) < 149) nearPlayer = true;
                            for (Hazard o : s.getHazards()) {
                                if (o != h && o instanceof SlowZone && !o.isDone()) {
                                    float ox = o.getCenterX() - z.getCenterX(), oy = o.getCenterY() - z.getCenterY();
                                    if (Math.sqrt(ox * ox + oy * oy) < 199) spacingOk = false;
                                }
                            }
                        }
                        if (h instanceof LightningStrike ls) { lightningDamage = ls.getDamage(); }
                        if (h instanceof WindZone w && (!w.isHorizontal() || w.getWidth() != 1000 || w.getHeight() != 140)) horizontalFull = false;
                    }
                }
                maxSlow = Math.max(maxSlow, hazardsOf(s, SlowZone.class).size());
                maxWind = Math.max(maxWind, hazardsOf(s, WindZone.class).size());
                maxLightning = Math.max(maxLightning, hazardsOf(s, LightningStrike.class).size());
            }
            boolean any = !seen.isEmpty();
            if (stage == 1) check(!any, "Màn 1: không có hiệu ứng riêng của màn");
            if (stage == 2) {
                check(maxSlow >= 1 && maxSlow <= 2 && maxWind == 0 && maxLightning == 0, "Màn 2: có vùng làm chậm, tối đa 2 vùng cùng lúc (thực tế " + maxSlow + ")");
                check(!spawnedOutsideWave && spacingOk && !nearPlayer, "Vùng làm chậm chỉ sinh khi đánh quái thường, cách nhau >= 200 px, không sinh sát người chơi (>= 150 px)");
            }
            if (stage == 4) {
                check(maxLightning >= 1 && maxLightning <= 2 && maxWind == 1 && lightningDamage == 15, "Màn 4: có sét (tối đa 2, sát thương " + lightningDamage + ") và gió (tối đa 1)");
                check(!spawnedOutsideWave && horizontalFull, "Sét và gió chỉ sinh khi đánh quái thường; gió là dải ngang W x 140");
            }
        }
        // vào trận boss: hiệu ứng của wave bị xóa, không sinh thêm
        {
            GameSession s = new GameSession(SessionConfig.story(PlayerProfile.createDefault(), 2), new Random(3));
            s.getPlayer().activateShield(SHIELD);
            until(s, () -> s.getRunner().getState() == RunnerState.WAVE_ACTIVE, 400);
            frames(s, 700);
            check(!hazardsOf(s, SlowZone.class).isEmpty(), "Màn 2: có vùng làm chậm trong lúc đánh wave");
            ((gameobject.manager.StoryRunner) s.getRunner()).devSkipToBoss();
            int total = 0;
            for (int i = 0; i < 1500; i++) {
                s.update();
                if (s.getRunner().getState() == RunnerState.BOSS_FIGHT) total += hazardsOf(s, SlowZone.class).size();
                if (i % 200 == 0) for (Enemy e : s.getEnemies()) if (e.getType() == EnemyType.BRAINWASHED_CHICKEN) e.destroy();
            }
            check(s.getRunner().getState() == RunnerState.BOSS_FIGHT && total == 0, "Vào trận boss: vùng làm chậm của wave bị xóa và không sinh thêm");
        }
    }

    // ---------------------------------------------------------------------------------------------
    private static void bossRunner() {
        // Đấu Boss chạy trọn vòng
        PlayerProfile pf = cleared(1);
        GameSession s = new GameSession(SessionConfig.boss(pf, BossType.BOSS_TURKEY), new Random(5));
        Player p = s.getPlayer();
        p.activateShield(SHIELD);
        List<RunnerState> seq = new ArrayList<>();
        RunnerState last = null;
        int intro = 0, warn = 0, enemiesInWarning = 0, fight = 0;
        for (int f = 0; f < 6000 && !s.getRunner().isFinished(); f++) {
            RunnerState st = s.getRunner().getState();
            if (st != last) { seq.add(st); last = st; }
            if (st == RunnerState.INTRO) intro++;
            if (st == RunnerState.BOSS_WARNING) { warn++; enemiesInWarning += s.getEnemies().size(); }
            if (st == RunnerState.BOSS_FIGHT && ++fight > 160) for (Enemy e : new ArrayList<>(s.getEnemies())) if (e.isAlive() && e.isVisible()) kill(s, e);
            s.update();
        }
        if (seq.get(seq.size() - 1) != s.getRunner().getState()) seq.add(s.getRunner().getState());
        List<RunnerState> want = List.of(RunnerState.INTRO, RunnerState.BOSS_WARNING, RunnerState.BOSS_FIGHT, RunnerState.BOSS_DEFEATED, RunnerState.COMPLETE);
        check(seq.equals(want), "Đấu Boss đi đúng chuỗi: tên boss, cảnh báo, đánh boss, thưởng, thắng" + (seq.equals(want) ? "" : " (thực tế " + seq + ")"));
        check(intro == 120 && warn == 240 && enemiesInWarning == 0, "Tên boss 120 frame, cảnh báo 3 giây, không có quái trong lúc cảnh báo");
        check(((Boss) s.getEncounter().getMainBoss()).getMode() == BossMode.BOSS_MODE, "Đấu Boss dùng bản boss ĐẦY ĐỦ (BossMode.BOSS_MODE)");
        StageResult r = s.buildResult(true);
        check(r.won && r.mode == GameMode.BOSS && r.bossType == BossType.BOSS_TURKEY && r.firstClear && r.stageName.equals("Bác Gà Tây Khổng Lồ") && r.stageId == 1 && r.expGained >= 100,
                "Kết quả Đấu Boss: tên boss, lần thắng đầu, EXP " + r.expGained);
        check(p.getGold() > 0 && !s.hasCoinsOnScreen(), "Hạ boss: Coin được hút về người chơi (" + p.getGold() + " xu)");
        p.saveTo(pf);
        RewardSystem.settle(r, pf);
        check(pf.isBossCleared(BossType.BOSS_TURKEY) && !pf.isBossCleared(BossType.BOSS_DUCK_CAPTAIN) && !pf.isStageCleared(2), "Chốt kết quả: ghi boss đã hạ, không động tới tiến trình Cốt truyện");
        GameSession replay = new GameSession(SessionConfig.boss(pf, BossType.BOSS_TURKEY), new Random(5));
        check(Math.abs(replay.getRewardMultiplier() - 0.5f) < 1e-4 && !replay.buildResult(true).firstClear, "Đấu lại boss đã hạ: thưởng x0,5");

        // Cốt truyện dùng bản NHẸ
        GameSession story = new GameSession(SessionConfig.story(PlayerProfile.createDefault(), 1), new Random(5));
        story.getPlayer().activateShield(SHIELD);
        for (int f = 0; f < 40000 && story.getRunner().getState() != RunnerState.BOSS_FIGHT; f++) {
            for (Enemy e : new ArrayList<>(story.getEnemies())) if (e.isAlive() && e.isVisible()) kill(story, e);
            story.update();
        }
        frames(story, 5);
        check(story.getEncounter() != null && ((Boss) story.getEncounter().getMainBoss()).getMode() == BossMode.STORY, "Cốt truyện dùng bản boss NHẸ (BossMode.STORY)");

        // người chơi chết trong trận boss
        GameSession d = new GameSession(SessionConfig.boss(cleared(1), BossType.BOSS_TURKEY), new Random(5));
        d.getPlayer().takeDamage(99999);
        d.update();
        check(d.isPlayerDead() && !d.buildResult(false).won && d.buildResult(false).bossType == BossType.BOSS_TURKEY, "Chết trong Đấu Boss: ván thua, vẫn biết boss đang đánh");
    }

    // ---------------------------------------------------------------------------------------------
    private static void screens() throws Exception {
        PlayerProfile profile = cleared(2);
        Path tmp = Files.createTempDirectory("gachien-b7").resolve("save.properties");
        SaveManager sm = new SaveManager(tmp);
        GM.init(profile, sm);
        step(20);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.BOSS_SELECT, "Menu: nút ĐẤU BOSS mở màn chọn boss");
        step(20);
        snap("40_boss_select");
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.BOSS_SELECT, "Boss 3 (Mimi) chưa mở vì chưa thắng màn 3: Enter không vào được");
        step(10);
        snap("41_boss_select_locked");
        press(KeyEvent.VK_LEFT);
        press(KeyEvent.VK_LEFT);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().mode == GameMode.BOSS && GM.getSession().getConfig().bossType == BossType.BOSS_TURKEY,
                "Chọn Gà Tây rồi Enter: vào trận Đấu Boss");
        step(50);
        snap("42_boss_intro");
        step(150);
        snap("43_boss_warning");
        GM.getSession().getPlayer().activateShield(SHIELD);
        step(300);
        snap("44_boss_turkey");
        check(GM.getSession().getRunner().getState() == RunnerState.BOSS_FIGHT && GM.getSession().getEncounter().getMainBoss().isAlive(), "Trận Đấu Boss đang diễn ra, boss còn sống");

        // chiêu cuối bằng phím R
        IN.processKeyPressed(KeyEvent.VK_R);
        step(1);
        IN.processKeyReleased(KeyEvent.VK_R);
        step(18);
        check(GM.getSession().getPlayer().getSpecialSkill().isActive(), "Phím R trong ván: Quạ Sấm bật lên");
        snap("45_thunder_crow");
        step(60);

        // thắng -> Kết quả -> Chọn boss
        for (int f = 0; f < 4000 && GM.getCurrentId() == ScreenId.PLAY; f++) {
            GameSession cur = GM.getSession();
            cur.getPlayer().activateShield(100);
            for (Enemy e : new ArrayList<>(cur.getEnemies())) if (e.isAlive() && e.isVisible() && cur.getRunner().getState() == RunnerState.BOSS_FIGHT) kill(cur, e);
            step(1);
        }
        check(GM.getCurrentId() == ScreenId.RESULT && GM.getProfile().isBossCleared(BossType.BOSS_TURKEY) && !GM.getProfile().isStageCleared(3), "Thắng boss: sang màn Kết quả, hồ sơ ghi boss đã hạ");
        step(30);
        snap("46_boss_result");
        press(KeyEvent.VK_ENTER);
        step(2);
        check(GM.getCurrentId() == ScreenId.BOSS_SELECT, "Kết quả Đấu Boss: nút đầu tiên là CHỌN BOSS, quay lại màn chọn boss");
        step(20);
        snap("47_boss_select_after");

        // thua -> Game Over -> chơi lại cùng boss
        press(KeyEvent.VK_ENTER);                                  // mặc định đã chọn boss đã mở mà chưa hạ đầu tiên: Vịt Đầu Đàn
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().bossType == BossType.BOSS_DUCK_CAPTAIN, "Màn chọn boss tự chọn boss kế tiếp chưa hạ (Vịt Đầu Đàn), Enter vào trận");
        step(30);
        GM.getSession().getPlayer().takeDamage(99999);
        step(130);
        check(GM.getCurrentId() == ScreenId.GAME_OVER, "Hết máu: sang Game Over");
        step(30);
        snap("48_boss_game_over");
        press(KeyEvent.VK_ENTER);
        step(2);
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().bossType == BossType.BOSS_DUCK_CAPTAIN, "Game Over: Chơi lại vào lại đúng boss");

        // ảnh chụp từng boss ở giữa trận (nền, lá sen, sét, gió, vùng sát thương, captain)
        PlayerProfile all = cleared(5);
        GM.init(all, new SaveManager(Files.createTempDirectory("gachien-b7b").resolve("save.properties")));
        for (BossType t : BossType.values()) {
            GM.startSession(SessionConfig.boss(all, t));
            step(2);
            GameSession cur = GM.getSession();
            cur.getPlayer().activateShield(SHIELD);
            cur.getPlayer().setWeapon(null);               // không bắn trúng boss, để ảnh chụp không bị chuyển sang màn Kết quả
            step(360);
            if (t == BossType.BOSS_DUCK_CAPTAIN) {
                for (Enemy e : cur.getEnemies()) if (e.getType() == EnemyType.BRAINWASHED_CHICKEN) kill(cur, e);
                step(900);
                snap("50_boss_duck_lotus");
                hurtTo((Boss) cur.getEncounter().getMainBoss(), 0.45);
                step(500);
                snap("51_boss_duck_captains");
            } else if (t == BossType.BOSS_THUNDER_EAGLE) {
                step(200);
                snap("52_boss_thunder_telegraph");
                step(130);
                snap("53_boss_thunder_wind");
            } else if (t == BossType.BOSS_SKY_EAGLE) {
                step(120);
                snap("54_boss_sky_phase1");
                hurtTo((Boss) cur.getEncounter().getMainBoss(), 0.05);
                step(900);
                snap("55_boss_sky_zones");
            } else if (t == BossType.BOSS_MIMI) {
                step(160);
                snap("56_boss_mimi");
            } else {
                hurtTo((Boss) cur.getEncounter().getMainBoss(), 0.4);
                step(200);
                snap("57_boss_turkey_phase2");
            }
        }
        // Cốt truyện màn 2 và màn 4 với hiệu ứng riêng của màn
        for (int stage : new int[]{2, 4}) {
            GM.startSession(SessionConfig.story(all, stage));
            step(2);
            GM.getSession().getPlayer().activateShield(SHIELD);
            step(900);
            snap("58_story_effects_stage" + stage);
        }
        if (Files.exists(tmp)) System.out.println("      Ảnh các màn boss: out/screens/4*.png, 5*.png");
    }
}
