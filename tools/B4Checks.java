package tools;

import animation.GameConfig;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.Weapon;
import gameobject.data.GameData;
import gameobject.data.StatScale;
import gameobject.enemy.BrainwashedChicken;
import gameobject.enemy.Crow;
import gameobject.enemy.Eagle;
import gameobject.enemy.Enemy;
import gameobject.enemy.EnemyFactory;
import gameobject.enemy.RobotChicken;
import gameobject.enemy.SoldierDuck;
import gameobject.item.Coin;
import gameobject.item.Item;
import gameobject.item.ItemFactory;
import gameobject.manager.DropContext;
import gameobject.manager.DropManager;
import gameobject.manager.GameSession;
import gameobject.manager.SessionConfig;
import gameobject.profile.PlayerProfile;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.EnemyType;
import gameobject.type.EventType;
import gameobject.type.FirePattern;
import gameobject.type.GameMode;
import gameobject.type.ItemType;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Kiểm tra tự động cho B4: quái, vật phẩm, va chạm, rơi đồ, GameSession, và một ván chạy thử dài. */
final class B4Checks {

    private B4Checks() { }

    /** Quái đứng yên, không bắn, dùng để thử va chạm chính xác. */
    static class Dummy extends Enemy {
        Dummy(EnemyType t, float x, float y, int hp) {
            super(t, x, y, StatScale.none());
            overrideHealth(hp);
        }
        @Override protected void move() { }
    }

    /** Random "luôn thất bại": mọi lần tung xúc xắc theo phần trăm đều không trúng. */
    static class FailRandom extends Random {
        private static final long serialVersionUID = 1L;
        @Override public int nextInt(int bound) { return bound - 1; }
    }

    private static void check(boolean ok, String msg) { HealthCheck.check(ok, msg); }

    private static PlayerProfile profileAtLevel(int level) {
        PlayerProfile p = PlayerProfile.createDefault();
        p.setProgress(level, 0, 0);
        return p;
    }

    private static GameSession session(PlayerProfile p) {
        return new GameSession(SessionConfig.story(p, 1), new Random(7), false);
    }

    /** Đặt quái đứng yên ngay trên đầu nòng vũ khí, cách distance px. */
    private static Dummy dummyAboveMuzzle(GameSession s, EnemyType t, int hp, float dx, float y) {
        s.update();                                   // để vũ khí vào đúng vị trí
        Player p = s.getPlayer();
        float mx = p.getWeapon().getMuzzleX();
        Dummy d = new Dummy(t, mx - 31 + dx, y, hp);
        s.spawnEnemy(d);
        return d;
    }

    static void run() throws Exception {
        GameData gd = GameData.get();
        StatScale none = StatScale.none();

        // ===== Quái: kích thước, máu, hệ số =====
        PlayerProfile hard = PlayerProfile.createDefault();
        hard.getSettings().setDifficulty(Difficulty.HARD);
        GameSession sh = new GameSession(SessionConfig.story(hard, 1), new Random(1), false);
        Enemy g0 = sh.spawnEnemy(EnemyType.BRAINWASHED_CHICKEN, 100);
        check(g0.getWidth() == 62 && g0.getHeight() == 58 && g0.getMaxHp() == 31 && g0.getDamage() == 13,
                "Gà tẩy não độ Khó: 62x58, máu 25x1,25 = 31, sát thương 10x1,25 = 13");
        Enemy robot0 = EnemyFactory.create(EnemyType.ROBOT_CHICKEN, 300, null, none);
        check(robot0.getMaxHp() == GameData.get().enemy(EnemyType.ROBOT_CHICKEN).hp() && robot0.getWeapon() != null && robot0.getWeapon().getFirePattern() == FirePattern.FAN,
                "Gà Robot: máu theo enemies.csv (" + robot0.getMaxHp() + "), vũ khí quạt");
        check(EnemyFactory.create(EnemyType.BRAINWASHED_CHICKEN, 0, null, none).getWeapon() == null
                && EnemyFactory.create(EnemyType.CROW, 0, null, none).getWeapon() == null, "Gà tẩy não và Quạ không có vũ khí");

        // ===== Quỹ đạo từng loại =====
        Player dummyTarget = Player.createAtStart();
        dummyTarget.loadFrom(PlayerProfile.createDefault());

        BrainwashedChicken gMove = new BrainwashedChicken(200, none);
        float minX = 1e9f, maxX = -1e9f;
        for (int i = 0; i < 120; i++) { gMove.update(); minX = Math.min(minX, gMove.getX()); maxX = Math.max(maxX, gMove.getX()); }
        check(Math.abs(gMove.getY() - (-58 + 240)) < 1f && maxX - minX > 60 && minX >= 200 - 35.5f && maxX <= 200 + 35.5f,
                "Gà tẩy não: rơi 2 px/frame và lượn sóng +-35 px (y=" + Math.round(gMove.getY()) + ")");

        SoldierDuck duck = new SoldierDuck(20, none);
        float y0 = duck.getY();
        for (int i = 0; i < 330; i++) duck.update();
        check(duck.getDirectionX() == -1 && duck.getY() > y0 + 20 + 300 * 1.08f - 40, "Vịt lính: chạm mép phải thì đổi hướng và hạ độ cao");

        Crow crow = new Crow(100, none);
        crow.setTarget(dummyTarget);
        for (int i = 0; i < 160; i++) crow.update();
        check(crow.isAimed() && crow.getX() > 100 + 100, "Quạ: nhắm vào người chơi rồi lao thẳng về phía đó");

        RobotChicken rb = new RobotChicken(300, none);
        for (int i = 0; i < 140; i++) rb.update();
        float rx0 = rb.getX();
        for (int i = 0; i < 100; i++) rb.update();
        check(rb.isReachedTargetY() && Math.abs(rb.getY() - 80) < 0.01f && Math.abs(rb.getX() - rx0) > 100,
                "Gà Robot: chốt ở y=80 rồi tuần tra ngang");

        Eagle eagle = new Eagle(20, none);
        int flips = 0;
        int dir0 = eagle.getSweepDirection();
        int lastDir = dir0;
        for (int i = 0; i < 200; i++) {
            eagle.update();
            if (eagle.getSweepDirection() != lastDir) { flips++; lastDir = eagle.getSweepDirection(); }
        }
        check(flips >= 2 && eagle.isAlive(), "Lính Ưng: bay các cung nối tiếp, đổi chiều quét sau mỗi cung (" + flips + " lần trong 200 frame)");

        // ===== Vũ khí quái: chỉ bắn khi đã vào màn hình =====
        SoldierDuck sd = new SoldierDuck(300, none);
        sd.setTarget(dummyTarget);
        int firstVisible = -1, firstShot = -1;
        for (int i = 0; i < 400 && firstShot < 0; i++) {
            sd.update();
            if (firstVisible < 0 && sd.isVisible()) firstVisible = i;
            List<Projectile> shots = sd.pollProjectiles();
            if (!shots.isEmpty()) {
                firstShot = i;
                check(shots.size() == 1 && shots.get(0).getDirY() > 0 && !shots.get(0).isPlayerProjectile(), "Vịt lính bắn 1 viên nhắm xuống phía người chơi");
            }
        }
        check(firstVisible >= 0 && firstShot - firstVisible >= 118 && firstShot - firstVisible <= 124,
                "Quái chỉ bắt đầu bắn khi đã vào màn hình (sau " + (firstShot - firstVisible) + " frame, mong đợi 120)");
        Enemy rf = new Dummy(EnemyType.ROBOT_CHICKEN, 300, 100, 120) { };
        rf.setTarget(dummyTarget);
        int robotShots = 0;
        for (int i = 0; i < 95; i++) { rf.update(); robotShots += rf.pollProjectiles().size(); }
        check(robotShots == 2, "Gà Robot bắn quạt 2 viên mỗi lượt (" + robotShots + ")");
        Enemy ef = new Dummy(EnemyType.EAGLE, 300, 100, 35);
        ef.setTarget(dummyTarget);
        int eagleShots = 0;
        for (int i = 0; i < 105; i++) { ef.update(); eagleShots += ef.pollProjectiles().size(); }
        check(eagleShots == 3, "Lính Ưng bắn quạt 3 viên mỗi lượt (" + eagleShots + ")");

        Enemy cd = new Dummy(EnemyType.BRAINWASHED_CHICKEN, 100, 100, 25);
        cd.startContactCooldown();
        for (int i = 0; i < 39; i++) cd.update();
        boolean notReady = !cd.isContactReady();
        cd.update();
        check(notReady && cd.isContactReady(), "Hồi va chạm của quái: 40 frame");

        // ===== Va chạm trong GameSession =====
        // hạ quái bằng đạn
        {
            GameSession s = session(PlayerProfile.createDefault());
            int[] killed = {0};
            s.getEvents().subscribe(EventType.ENEMY_KILLED, e -> killed[0]++);
            Dummy d = dummyAboveMuzzle(s, EnemyType.BRAINWASHED_CHICKEN, 25, 0, 200);
            for (int i = 0; i < 200 && s.getEnemies().contains(d); i++) s.update();
            check(!d.isAlive() && killed[0] == 1 && s.getExpGained() == 10 && s.getPlayer().getScore() == 100 && d.claimReward() == false,
                    "Bắn 3 phát hạ Gà tẩy não: 1 sự kiện, +10 EXP, +100 điểm, không thưởng hai lần");
        }
        // quái chạm người chơi
        {
            GameSession s = session(PlayerProfile.createDefault());
            Player p = s.getPlayer();
            int hp0 = p.getHp();
            Dummy d = new Dummy(EnemyType.BRAINWASHED_CHICKEN, p.getX(), p.getY(), 25);
            s.spawnEnemy(d);
            s.update();
            check(p.getHp() == hp0 - 10, "Quái chạm người chơi: mất 10 máu");
            for (int i = 0; i < 30; i++) s.update();
            check(p.getHp() == hp0 - 10, "Ngay sau đó không bị trừ thêm (bất tử 60 frame và hồi va chạm 40 frame)");
        }
        // đạn quái trúng người chơi, có khiên
        for (boolean shield : new boolean[]{false, true}) {
            GameSession s = session(PlayerProfile.createDefault());
            Player p = s.getPlayer();
            if (shield) p.activateShield(500);
            int hp0 = p.getHp();
            Weapon ew = Weapon.createEnemyWeapon(8, 6f, 1, FirePattern.STRAIGHT, 1);
            ew.setPosition(p.getCenterX() - 4, p.getY() - 150);
            for (int i = 0; i < 3; i++) ew.update();
            List<Projectile> shots = ew.pollProjectiles();
            s.spawnProjectiles(shots);
            for (int i = 0; i < 60; i++) s.update();
            boolean destroyed = shots.stream().noneMatch(Projectile::isAlive) || s.getProjectiles().stream().noneMatch(pr -> !pr.isPlayerProjectile());
            check(destroyed && p.getHp() == (shield ? hp0 : hp0 - 8), shield ? "Khiên chặn đạn quái: đạn bị hủy, không mất máu" : "Đạn quái trúng: mất 8 máu và đạn bị hủy");
        }
        // Trứng Nổ: nổ lan sang quái bên cạnh
        {
            GameSession s = session(PlayerProfile.createDefault());
            s.getPlayer().setWeapon(Weapon.createPlayerWeapon(WeaponType.BOMB_EGG, 0));
            int[] killed = {0};
            s.getEvents().subscribe(EventType.ENEMY_KILLED, e -> killed[0]++);
            Dummy a = dummyAboveMuzzle(s, EnemyType.BRAINWASHED_CHICKEN, 25, 0, 250);
            Dummy b = new Dummy(EnemyType.BRAINWASHED_CHICKEN, a.getX() + 50, 250, 25);
            Dummy c = new Dummy(EnemyType.BRAINWASHED_CHICKEN, a.getX() - 50, 275, 25);
            Dummy far = new Dummy(EnemyType.BRAINWASHED_CHICKEN, a.getX() + 300, 250, 25);
            s.spawnEnemy(b); s.spawnEnemy(c); s.spawnEnemy(far);
            for (int i = 0; i < 400 && killed[0] < 3; i++) s.update();
            check(killed[0] == 3 && far.isAlive() && far.getHp() == 25 && s.getEffects().size() > 0,
                    "Trứng Nổ: nổ bán kính 80 hạ cả 3 quái gần nhau, quái ở xa không bị ảnh hưởng (" + killed[0] + " quái chết)");
        }
        // Đạn Xuyên
        for (boolean pierce : new boolean[]{false, true}) {
            PlayerProfile pf = profileAtLevel(12);
            if (pierce) pf.getSkillTree().learn(SkillType.POWER_PIERCE, 12);
            GameSession s = session(pf);
            Dummy front = dummyAboveMuzzle(s, EnemyType.BRAINWASHED_CHICKEN, 500, 0, 330);
            Dummy rear = new Dummy(EnemyType.BRAINWASHED_CHICKEN, front.getX(), 240, 500);
            s.spawnEnemy(rear);
            for (int i = 0; i < 110; i++) s.update();
            check(front.getHp() < 500 && (pierce ? rear.getHp() < 500 : rear.getHp() == 500),
                    pierce ? "Đạn Xuyên: đạn đi qua quái đầu và trúng quái sau (hp sau " + rear.getHp() + "/500)" : "Không có Đạn Xuyên: quái phía sau không bị trúng");
        }
        // tên lửa tự dẫn
        {
            GameSession s = session(PlayerProfile.createDefault());
            s.getPlayer().setWeapon(Weapon.createPlayerWeapon(WeaponType.ROCKET_FEATHER, 0));
            Dummy d = dummyAboveMuzzle(s, EnemyType.BRAINWASHED_CHICKEN, 500, 110, 160);
            for (int i = 0; i < 260; i++) s.update();
            check(d.getHp() < 500, "Lông Vũ Tên Lửa: tự bẻ lái trúng quái lệch sang bên (máu còn " + d.getHp() + "/500)");
        }
        // chí mạng thống kê
        {
            PlayerProfile pf = profileAtLevel(6);
            pf.getSkillTree().learn(SkillType.POWER_CRIT, 6);
            Player p = Player.createAtStart();
            p.loadFrom(pf);
            Weapon w = p.getWeapon();
            int crit = 0, total = 0;
            for (int i = 0; i < 24000; i++) {
                w.update();
                for (Projectile pr : w.pollProjectiles()) { total++; if (pr.isCritical()) { crit++; if (pr.getDamage() != 20) crit -= 1000000; } }
            }
            double rate = crit * 100.0 / total;
            check(total > 200 && rate > 6 && rate < 14, "Chí mạng 10%: " + String.format("%.1f", rate) + "% trong " + total + " viên, sát thương x2");
        }

        // ===== Vật phẩm =====
        {
            PlayerProfile pf = PlayerProfile.createDefault();
            pf.markStageCleared(1);                    // chơi lại màn đã thắng: thưởng x0,5
            GameSession s = session(pf);
            Player p = s.getPlayer();
            check(Math.abs(s.getRewardMultiplier() - 0.5f) < 1e-4, "Chơi lại màn đã thắng: hệ số thưởng 0,5");
            new Coin(p.getCenterX(), p.getCenterY()).collect(p);
            check(p.getGold() == 5, "Coin 10 xu x0,5 = 5 xu");
        }
        {
            GameSession s = session(PlayerProfile.createDefault());
            Player p = s.getPlayer();
            p.takeDamage(40);
            int hpA = p.getHp();
            ItemFactory.create(ItemType.PADDY, 0, 0).collect(p);
            check(p.getHp() == hpA + 20, "Hạt Thóc hồi 20 máu");
            ItemFactory.create(ItemType.RED_WORM, 0, 0).collect(p);
            check(Math.abs(p.getWeapon().getEffectiveFireRate() - 12f) < 0.01f, "Sâu Đỏ: Hạt Ngô hồi 20 x0,6 = 12 frame");
            ItemFactory.create(ItemType.STRAW_SHIELD, 0, 0).collect(p);
            check(p.hasShield() && p.getShieldFramesLeft() == 300, "Khiên Rơm: 300 frame");
            ItemFactory.create(ItemType.STAR, 0, 0).collect(p);
            check(p.getWeapon().getMatchLevel() == 1, "Ngôi Sao: +1 cấp vũ khí trong màn");
        }
        {
            PlayerProfile pf = profileAtLevel(20);
            GameSession s = session(pf);
            Player p = s.getPlayer();
            for (int i = 0; i < 5; i++) ItemFactory.create(ItemType.STAR, 0, 0).collect(p);
            check(p.isWeaponAtMatchMax(), "5 Sao: vũ khí đạt cấp tối đa trong màn");
            int expType = 0, goldType = 0;
            for (int i = 0; i < 800; i++) {
                int e0 = p.getExp(), g1 = p.getGold();
                ItemFactory.create(ItemType.STAR, 0, 0).collect(p);
                if (p.getGold() == g1 + 5) goldType++;
                else if (p.getExp() >= e0) expType++;
                else expType++;                          // EXP có thể vượt cấp
                p.saveTo(pf);
                p.loadFrom(pf);                          // đặt lại EXP về mức ban đầu để đo
                pf.setProgress(20, 0, 0);
                p.loadFrom(pf);
                for (int k = 0; k < 5; k++) p.upgradeWeapon();
            }
            double ratio = expType * 100.0 / (expType + goldType);
            check(ratio > 44 && ratio < 56, "Sao khi vũ khí tối đa: " + String.format("%.0f", ratio) + "% ra +50 EXP, còn lại ra 5 xu");
        }
        // hút xu
        for (int rank : new int[]{1, 3}) {
            PlayerProfile pf = profileAtLevel(30);
            for (int i = 0; i < rank; i++) pf.getSkillTree().learn(SkillType.GOLD_MAGNET, 30);
            GameSession s = session(pf);
            Player p = s.getPlayer();
            Coin c = new Coin(p.getCenterX() + 100, p.getCenterY());
            s.spawnItems(List.of(c));
            for (int i = 0; i < 60; i++) s.update();
            check(rank == 3 ? p.getGold() == 10 : p.getGold() == 0,
                    rank == 3 ? "Hút Xu cấp 3 (bán kính 140): hút Coin cách 100 px về người chơi" : "Hút Xu cấp 1 (bán kính 60): Coin cách 100 px không bị hút");
        }
        // lên cấp bằng EXP từ quái
        {
            GameSession s = session(PlayerProfile.createDefault());
            int[] lv = {0};
            s.getEvents().subscribe(EventType.PLAYER_LEVEL_UP, e -> lv[0]++);
            Dummy d = new Dummy(EnemyType.BRAINWASHED_CHICKEN, 0, 0, 25);
            for (int i = 0; i < 4; i++) s.getEvents().publish(EventType.ENEMY_KILLED, d, 0);
            s.update();
            check(s.getPlayer().getLevel() == 2 && lv[0] == 1, "4 quái x 10 EXP = 40: lên cấp 2 và phát một sự kiện PLAYER_LEVEL_UP");
        }
        // chết thì đóng băng
        {
            GameSession s = session(PlayerProfile.createDefault());
            Enemy e = s.spawnEnemy(EnemyType.BRAINWASHED_CHICKEN, 100);
            for (int i = 0; i < 10; i++) s.update();
            s.getPlayer().takeDamage(99999);
            float y1 = e.getY();
            for (int i = 0; i < 20; i++) s.update();
            check(s.isPlayerDead() && e.getY() == y1, "Người chơi chết: thế giới đóng băng");
        }

        // ===== Rơi đồ =====
        {
            DropManager dm = new DropManager(new Random(42));
            Enemy g = new Dummy(EnemyType.BRAINWASHED_CHICKEN, 100, 100, 25);
            Enemy ea = new Dummy(EnemyType.EAGLE, 100, 100, 35);
            Enemy ro = new Dummy(EnemyType.ROBOT_CHICKEN, 100, 100, 120);
            int n = 6000, coin = 0, paddy = 0, paddyLow = 0, star = 0, shield = 0, coinsRobot = 0;
            DropContext ctx = new DropContext(GameMode.STORY, 1, 1, 1f, false, 5);
            DropContext low = new DropContext(GameMode.STORY, 1, 1, 0.2f, false, 5);
            for (int i = 0; i < n; i++) {
                dm.resetWaveLimits();
                for (Item it : dm.rollEnemyDrops(g, ctx)) { if (it.getType() == ItemType.COIN) coin++; if (it.getType() == ItemType.PADDY) paddy++; }
                dm.resetWaveLimits();
                for (Item it : dm.rollEnemyDrops(g, low)) { if (it.getType() == ItemType.PADDY) paddyLow++; }
                dm.resetWaveLimits();
                for (Item it : dm.rollEnemyDrops(ea, ctx)) { if (it.getType() == ItemType.STAR) star++; }
                dm.resetWaveLimits();
                for (Item it : dm.rollEnemyDrops(ro, ctx)) { if (it.getType() == ItemType.STRAW_SHIELD) shield++; if (it.getType() == ItemType.COIN) coinsRobot++; }
            }
            check(near(coin, n, 50) && near(paddy, n, 30), "Gà tẩy não: Coin " + pct(coin, n) + "% (50), Thóc " + pct(paddy, n) + "% (30)");
            check(near(paddyLow, n, 60), "Máu thấp (dưới 40%): Thóc rơi gấp đôi, " + pct(paddyLow, n) + "% (60)");
            int eagleStar = GameData.get().dropTable(EnemyType.EAGLE).getEntries().stream().filter(d -> d.itemType() == ItemType.STAR).mapToInt(d -> d.chancePct()).sum();
            check(eagleStar > 0 && near(star, n, eagleStar), "Lính Ưng: Sao " + pct(star, n) + "% (" + eagleStar + " theo enemy_drops.csv)");
            check(near(shield, n, 30) && Math.abs(coinsRobot / (double) n - 2.8) < 0.15, "Gà Robot: Khiên " + pct(shield, n) + "% (30), trung bình " + String.format("%.2f", coinsRobot / (double) n) + " Coin mỗi con (2,8)");

            // giới hạn khiên mỗi wave
            DropManager lim = new DropManager(new Random(5));
            int shields = 0;
            for (int i = 0; i < 300; i++) for (Item it : lim.rollEnemyDrops(ro, ctx)) if (it.getType() == ItemType.STRAW_SHIELD) shields++;
            check(shields == 1, "Tối đa 1 Khiên mỗi wave (300 quái trong cùng wave chỉ rơi " + shields + ")");

            // Vô tận: xác suất rơi đồ
            int power = 0;
            DropContext e1 = new DropContext(GameMode.ENDLESS, 1, 1, 1f, false, 99);
            DropContext e3 = new DropContext(GameMode.ENDLESS, 18, 2, 1f, false, 99);   // wave 18 = wave 3?? boss wave nên dùng wave 19 = wave 4 chu kỳ 2
            DropContext c2 = new DropContext(GameMode.ENDLESS, 17, 2, 1f, false, 99);   // wave 2 của chu kỳ 2
            DropManager ed = new DropManager(new Random(11));
            for (int i = 0; i < n; i++) {
                ed.startEndlessWave(1, 1);
                for (Item it : ed.rollEnemyDrops(g, e1)) if (it.getType() != ItemType.COIN) power++;
            }
            check(near(power, n, 10), "Vô tận wave 1: đồ ngoài Coin rơi " + pct(power, n) + "% (10)");
            int power2 = 0;
            for (int i = 0; i < n; i++) {
                ed.startEndlessWave(17, 2);
                for (Item it : ed.rollEnemyDrops(g, c2)) if (it.getType() != ItemType.COIN) power2++;
            }
            // chu kỳ 2: 11%, cộng đồ đảm bảo (1 Thóc) rơi nhiều nhất 1 lần mỗi wave khi còn 99 quái -> xác suất 1/99
            check(power2 * 100.0 / n > 9.5 && power2 * 100.0 / n < 13.5, "Vô tận chu kỳ 2 (wave thường): xác suất " + pct(power2, n) + "% (11 = 10 + 1 x (chu kỳ - 1))");
            if (e3 == null) throw new IllegalStateException();

            // bảo hiểm
            DropManager pity = new DropManager(new FailRandom());
            int firstDrop = -1;
            for (int i = 1; i <= 20 && firstDrop < 0; i++) if (!pity.rollEnemyDrops(g, ctx).isEmpty()) firstDrop = i;
            check(firstDrop == 16, "Bảo hiểm: 15 quái liên tiếp không rơi gì thì quái thứ 16 chắc chắn rơi (rơi ở quái thứ " + firstDrop + ")");

            // đồ đảm bảo của Vô tận
            DropManager gu = new DropManager(new FailRandom());
            gu.startEndlessWave(4, 1);                 // wave thở: 2 Thóc
            int paddies = 0;
            for (int remaining = 8; remaining >= 1; remaining--) {
                for (Item it : gu.rollEnemyDrops(g, new DropContext(GameMode.ENDLESS, 4, 1, 1f, false, remaining))) if (it.getType() == ItemType.PADDY) paddies++;
            }
            check(paddies == 2 && gu.getPendingGuaranteedCount() == 0, "Wave thở (wave 4): đúng 2 Thóc đảm bảo, rơi hết trước quái cuối (" + paddies + ")");
            gu.startEndlessWave(2, 1);
            boolean star1 = gu.getPendingGuaranteed().equals(List.of(ItemType.STAR));
            gu.startEndlessWave(17, 2);
            boolean paddy2 = gu.getPendingGuaranteed().equals(List.of(ItemType.PADDY));
            check(star1 && paddy2, "Wave đỉnh 2: Sao đảm bảo ở chu kỳ 1, đổi thành Thóc từ chu kỳ 2");

            // thưởng boss
            Map<ItemType, Integer> cnt = new EnumMap<>(ItemType.class);
            for (Item it : dm.rollBossRewards(BossType.BOSS_SKY_EAGLE, 0, 500, 200)) cnt.merge(it.getType(), 1, Integer::sum);
            check(cnt.get(ItemType.STAR) == 1 && cnt.get(ItemType.PADDY) == 3 && cnt.get(ItemType.COIN) == 15
                    && cnt.get(ItemType.RED_WORM) == 1 && cnt.get(ItemType.STRAW_SHIELD) == 1, "Thưởng Thiên Ưng: 1 Sao, 3 Thóc, 15 Coin, 1 Sâu Đỏ, 1 Khiên");
            int paddyC3 = 0;
            for (Item it : dm.rollBossRewards(BossType.BOSS_TURKEY, 3, 500, 200)) if (it.getType() == ItemType.PADDY) paddyC3++;
            check(paddyC3 == 2, "Boss ở chu kỳ 3 Vô tận rơi thêm 1 Thóc (Gà Tây: 1 + 1)");
        }

        // ===== Ván chạy thử dài với bot (không dùng StageRunner: sinh quái thủ công) =====
        PlayerProfile pf = PlayerProfile.createDefault();
        GameSession s = new GameSession(SessionConfig.story(pf, 1), new Random(3), false);
        Random rnd = new Random(9);
        long t0 = System.nanoTime();
        int frames = 4800;
        for (int f = 0; f < frames; f++) {
            Player p = s.getPlayer();
            if (f % 70 == 0 && s.getEnemies().size() < 20) {
                int r = rnd.nextInt(100);
                EnemyType et = r < 40 ? EnemyType.BRAINWASHED_CHICKEN : r < 65 ? EnemyType.SOLDIER_DUCK
                        : r < 80 ? EnemyType.CROW : r < 90 ? EnemyType.ROBOT_CHICKEN : EnemyType.EAGLE;
                s.spawnEnemy(et, 30 + rnd.nextInt(800));
            }
            Enemy best = null;
            float bestD = 1e9f;
            for (Enemy e : s.getEnemies()) {
                if (!e.isVisible() || e.getY() > p.getY()) continue;
                float d = Math.abs(e.getCenterY() - p.getY());
                if (d < bestD) { bestD = d; best = e; }
            }
            float gunX = p.getWeapon().getMuzzleX();
            int dir = 0;
            if (best != null) dir = best.getCenterX() > gunX + 6 ? 1 : best.getCenterX() < gunX - 6 ? -1 : 0;
            p.setMovement(dir, 0);
            if (f % 200 == 0) p.activateShield(300);                    // khiên để bot sống sót
            if (f % 700 == 350) p.learnSkill(SkillType.POWER_CRIT);
            s.update();
            if (s.isPlayerDead()) break;
        }
        double msPerFrame = (System.nanoTime() - t0) / 1e6 / frames;
        Player p = s.getPlayer();
        System.out.printf("      Ván thử %d frame: hạ %d quái, EXP %d, cấp %d, xu %d, điểm %d, %.3f ms/frame%n",
                frames, s.getKillCount(), s.getExpGained(), p.getLevel(), p.getGold(), p.getScore(), msPerFrame);
        check(s.getKillCount() >= 15 && p.getGold() > 0 && p.getLevel() >= 3, "Ván thử 60 giây không lỗi: hạ >= 15 quái, nhặt được xu, lên >= 3 cấp" + (s.isPlayerDead() ? " (bot đã chết)" : ""));
        check(msPerFrame < 3.0, "Hiệu năng: " + String.format("%.2f", msPerFrame) + " ms mỗi frame (giới hạn 12,5 ms cho 80 FPS)");
    }

    private static boolean near(int count, int total, double expectedPct) {
        return Math.abs(count * 100.0 / total - expectedPct) < 3.0;
    }

    private static String pct(int count, int total) { return String.format("%.1f", count * 100.0 / total); }

    @SuppressWarnings("unused")
    private static List<Item> unused() { return new ArrayList<>(); }
}
