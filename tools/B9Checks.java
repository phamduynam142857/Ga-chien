package tools;

import gameobject.data.BossDef;
import gameobject.data.EnemyDef;
import gameobject.data.GameData;
import gameobject.data.StageDef;
import gameobject.data.WeaponDef;
import gameobject.boss.BossFactory;
import gameobject.enemy.Enemy;
import gameobject.manager.GameSession;
import gameobject.manager.ShopService;
import gameobject.manager.SessionConfig;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.EndingType;
import gameobject.type.EnemyType;
import gameobject.type.ItemType;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Random;
import javax.imageio.ImageIO;
import userinterface.GameManager;
import userinterface.InputManager;
import userinterface.ScreenId;
import userinterface.screen.ShopScreen;

/**
 * Kiểm tra tự động cho B9 (chỉnh sau B8): Cây kỹ năng điều hướng được bằng chuột (chuyển tab, về Menu, quay lại),
 * chơi lại từ đầu (xóa hồ sơ), cân bằng vũ khí và quái. Ảnh chụp: out/screens/7*.png.
 */
final class B9Checks {

    private static final InputManager IN = new InputManager();
    private static final GameManager GM = GameManager.getInstance();

    private B9Checks() { }

    private static void check(boolean ok, String msg) { HealthCheck.check(ok, msg); }

    private static void step(int n) { for (int i = 0; i < n; i++) { GM.update(IN); IN.endFrame(); } }

    private static void press(int key) {
        IN.processKeyPressed(key);
        step(1);
        IN.processKeyReleased(key);
    }

    /** Nhấp chuột trái tại (x, y): rê tới, nhấn, nhả. */
    private static void click(int x, int y) {
        IN.processMouseMoved(x, y);
        step(1);
        IN.processMousePressed(x, y);
        step(1);
        IN.processMouseReleased(x, y);
        step(1);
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

    static void run() throws Exception {
        Path dir = Files.createTempDirectory("gachien-b9");
        System.setProperty("gachien.save", dir.resolve("save.properties").toString());
        SaveManager sm = new SaveManager();

        // ===== Cây kỹ năng trong Cửa hàng: chuột phải bấm được tab và nút Về menu =====
        PlayerProfile prof = PlayerProfile.createDefault();
        prof.setProgress(6, 0, 1000);
        GM.init(prof, sm);
        step(3);
        GM.requestChange(ScreenId.SHOP, null);
        step(3);
        ShopScreen shop = (ShopScreen) GM.getCurrentScreen();
        click(110 + 2 * 188, 99);                                   // tab CÂY KỸ NĂNG
        check(shop.getTab() == 2, "Cửa hàng: nhấp tab Cây kỹ năng thì mở tab đó");
        click(110, 99);                                             // tab VŨ KHÍ
        check(shop.getTab() == 0, "Đang ở Cây kỹ năng: nhấp tab Vũ khí chuyển được sang tab khác");
        click(110 + 2 * 188, 99);
        click(110 + 188, 99);                                       // tab NÂNG CẤP
        check(shop.getTab() == 1, "Đang ở Cây kỹ năng: nhấp tab Nâng cấp chuyển được");
        click(110 + 2 * 188, 99);
        click(105, 559);                                            // nút VỀ MENU
        check(GM.getCurrentId() == ScreenId.MENU, "Đang ở Cây kỹ năng: nhấp VỀ MENU quay lại được Menu");

        // nhấp thẻ kỹ năng vẫn học được (không bị ảnh hưởng bởi việc trả lại cú nhấp ngoài thẻ)
        GM.requestChange(ScreenId.SHOP, null);
        step(3);
        click(110 + 2 * 188, 99);
        check(prof.getAvailableSkillPoints() == 2 && prof.getSkillTree().getRank(SkillType.POWER_PIERCE) == 0, "Cấp 6 có 2 điểm kỹ năng, chưa học gì");
        click(176, 228);                                            // thẻ Đạn Xuyên
        check(prof.getSkillTree().getRank(SkillType.POWER_PIERCE) == 1 && prof.getAvailableSkillPoints() == 1 && GM.getCurrentId() == ScreenId.SHOP,
                "Nhấp thẻ kỹ năng: học được, vẫn ở Cửa hàng");
        press(KeyEvent.VK_ESCAPE);
        step(3);

        // ===== Cây kỹ năng mở từ Tạm dừng: có nút QUAY LẠI và VỀ MENU =====
        GM.startSession(SessionConfig.story(prof, 1));
        step(40);
        press(KeyEvent.VK_ESCAPE);                                  // Tạm dừng
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);                                   // Cây kỹ năng
        check(GM.overlayCount() == 2, "Tạm dừng -> Cây kỹ năng: hai lớp xếp chồng");
        step(5);
        snap("70_skilltree_overlay");
        click(140, 557);                                            // QUAY LẠI
        check(GM.overlayCount() == 1 && GM.getCurrentId() == ScreenId.PLAY, "Cây kỹ năng: nhấp QUAY LẠI về Tạm dừng");
        click(500, 293);                                            // nút CÂY KỸ NĂNG của Tạm dừng
        click(352, 557);                                            // VỀ MENU
        click(380, 341);                                            // CÓ
        step(3);
        check(GM.getCurrentId() == ScreenId.MENU && GM.overlayCount() == 0, "Cây kỹ năng: VỀ MENU, xác nhận Có thì ra Menu");
        GM.startSession(SessionConfig.story(prof, 1));
        step(40);
        press(KeyEvent.VK_ESCAPE);
        click(500, 293);
        press(KeyEvent.VK_M);
        press(KeyEvent.VK_N);                                       // KHÔNG
        check(GM.overlayCount() == 2 && GM.getCurrentId() == ScreenId.PLAY, "Phím M hỏi xác nhận; chọn Không thì ở lại Cây kỹ năng");
        press(KeyEvent.VK_ESCAPE);
        press(KeyEvent.VK_ESCAPE);
        check(GM.overlayCount() == 0, "Esc hai lần: về lại ván đang chơi");
        GM.requestChange(ScreenId.MENU, null);
        step(3);

        // ===== Chơi lại từ đầu =====
        PlayerProfile old = PlayerProfile.createDefault();
        old.setProgress(9, 40, 4000);
        old.markStageCleared(1); old.markStageCleared(2); old.markStageCleared(3);
        old.markBossCleared(BossType.values()[0]);
        ShopService.buyWeapon(old, WeaponType.BOMB_EGG);
        ShopService.upgradeWeapon(old, WeaponType.POPCORN);
        ShopService.learnSkill(old, SkillType.WIND_FIRERATE);
        old.recordEndless(12, 34000);
        old.getStoryProgress().markSeen("stage1_PRE");
        old.getStoryProgress().answer("stage3_mimi", "FORGIVE", 2);
        old.getStoryProgress().unlockEnding(EndingType.values()[0]);
        old.getSettings().setDifficulty(Difficulty.HARD);
        old.getSettings().setMusicVolume(33);
        int goldBefore = old.getGold();
        Path saveFile = dir.resolve("save.properties");
        SaveManager sm2 = new SaveManager(saveFile);
        sm2.save(old);
        GM.init(old, sm2);
        step(3);
        snap("71_menu_with_reset");
        click(500, 461);                                            // nút CHƠI LẠI TỪ ĐẦU
        snap("72_reset_confirm");
        click(620, 341);                                            // KHÔNG
        check(GM.getProfile() == old && old.getLevel() == 9 && old.getGold() == goldBefore,
                "Chơi lại từ đầu: bấm KHÔNG thì tiến trình còn nguyên");
        click(500, 461);
        press(KeyEvent.VK_ESCAPE);
        check(GM.getProfile() == old, "Chơi lại từ đầu: Esc đóng hộp xác nhận, không xóa gì");
        click(500, 461);
        click(380, 341);                                            // CÓ
        step(3);
        PlayerProfile fresh = GM.getProfile();
        check(fresh != old && GM.getCurrentId() == ScreenId.MENU, "Chơi lại từ đầu: bấm CÓ tạo hồ sơ mới và về Menu");
        check(fresh.getLevel() == 1 && fresh.getExp() == 0 && fresh.getGold() == 0, "Hồ sơ mới: cấp 1, 0 EXP, 0 xu");
        check(!fresh.isStageCleared(1) && !fresh.isStageUnlocked(2) && !fresh.isBossCleared(BossType.values()[0]) && !fresh.isBossUnlocked(BossType.values()[0]),
                "Hồ sơ mới: chưa thắng màn hay boss nào, chỉ màn 1 mở");
        check(fresh.getWeaponInventory().getOwnedWeapons().size() == 1 && fresh.getWeaponInventory().isOwned(WeaponType.POPCORN)
                && fresh.getWeaponInventory().getUpgradeLevel(WeaponType.POPCORN) == 0 && fresh.getWeaponInventory().getSelectedWeapon() == WeaponType.POPCORN,
                "Hồ sơ mới: chỉ có Hạt Ngô cấp 0");
        check(fresh.getSkillTree().getRank(SkillType.WIND_FIRERATE) == 0 && fresh.getAvailableSkillPoints() == 0, "Hồ sơ mới: chưa học kỹ năng, 0 điểm");
        check(fresh.getEndlessBestWave() == 0 && fresh.getEndlessBestScore() == 0, "Hồ sơ mới: kỷ lục Vô Tận về 0");
        check(!fresh.getStoryProgress().hasSeen("stage1_PRE") && fresh.getStoryProgress().getCourage() == 0
                && fresh.getStoryProgress().getChoice("stage3_mimi") == null && !fresh.getStoryProgress().isEndingUnlocked(EndingType.values()[0]),
                "Hồ sơ mới: hội thoại coi như chưa xem, hết điểm Lòng Dũng Cảm, chưa mở kết thúc nào");
        check(fresh.getSettings().getDifficulty() == Difficulty.HARD && fresh.getSettings().getMusicVolume() == 33,
                "Chơi lại từ đầu: giữ Tùy chọn (độ khó Khó, nhạc 33)");
        PlayerProfile onDisk = sm2.load();
        check(onDisk.getLevel() == 1 && onDisk.getGold() == 0 && onDisk.getSettings().getMusicVolume() == 33, "File lưu đã ghi hồ sơ mới ngay");
        Path oldFile = saveFile.resolveSibling("save.properties.old");
        Properties oldProps = new Properties();
        try (java.io.InputStream in = Files.newInputStream(oldFile)) { oldProps.load(in); }
        check(Files.isRegularFile(oldFile) && "9".equals(oldProps.getProperty("level")) && String.valueOf(goldBefore).equals(oldProps.getProperty("gold")),
                "Bản lưu cũ được cất thành save.properties.old (cấp 9, " + goldBefore + " xu)");
        check(GM.getNotice() != null, "Menu hiện thông báo đã xóa tiến trình");
        step(250);
        check(GM.getNotice() == null, "Thông báo tự tắt sau khoảng 3 giây");
        snap("73_menu_after_reset");

        GM.requestChange(ScreenId.STORY_SELECT, null);
        step(3);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);                                   // màn 2 vẫn khóa
        check(GM.getCurrentId() == ScreenId.STORY_SELECT, "Sau chơi lại: màn 2 bị khóa trở lại");
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        GM.startStory(1);
        step(5);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Sau chơi lại: vào màn 1 lại thấy hội thoại đầu màn");
        for (int i = 0; i < 6 && GM.getCurrentId() == ScreenId.DIALOGUE; i++) { press(KeyEvent.VK_ESCAPE); step(1); }
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getPlayer().getLevel() == 1, "Sau chơi lại: ván bắt đầu với Coco cấp 1");

        // chưa có file lưu: sao lưu không lỗi
        SaveManager empty = new SaveManager(dir.resolve("chua-co.properties"));
        check(empty.backupToOld() == null, "Chưa có file lưu: backupToOld trả null, không lỗi");
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        balance();
    }

    // ---------------------------------------------------------------------------------------------
    // CÂN BẰNG: các bất biến của số liệu (không phụ thuộc bot mô phỏng; số đo thật nằm trong BALANCE_GaChien.md)
    // ---------------------------------------------------------------------------------------------

    private static double dps(WeaponDef w, int level) { return w.damageAt(level) * w.shotsPerSecondAt(level); }

    private static EnemyType letter(char c) {
        return switch (c) {
            case 'G' -> EnemyType.BRAINWASHED_CHICKEN;
            case 'V' -> EnemyType.SOLDIER_DUCK;
            case 'Q' -> EnemyType.CROW;
            case 'R' -> EnemyType.ROBOT_CHICKEN;
            case 'U' -> EnemyType.EAGLE;
            default -> throw new IllegalArgumentException("Ký hiệu quái lạ: " + c);
        };
    }

    private static int starChance(EnemyType t) {
        return GameData.get().dropTable(t).getEntries().stream().filter(d -> d.itemType() == ItemType.STAR).mapToInt(d -> d.chancePct()).sum();
    }

    /** Số Sao kỳ vọng rơi từ quái thường của một màn (đọc công thức wave dạng "6G+4V" trong stages.csv). */
    private static double expectedStars(StageDef st) {
        double total = 0;
        for (String wave : st.waves()) {
            for (String part : wave.split("\\+")) {
                part = part.trim();
                int n = Integer.parseInt(part.substring(0, part.length() - 1));
                total += n * starChance(letter(part.charAt(part.length() - 1))) / 100.0;
            }
        }
        return total;
    }

    private static void balance() {
        GameData gd = GameData.get();

        // --- Đường cong vũ khí ---
        WeaponDef pop = gd.weapon(WeaponType.POPCORN);
        check(Math.abs(dps(pop, 0) - 40) < 2, "Cân bằng: mốc so sánh Hạt Ngô cấp 0 = 40 sát thương/giây (" + String.format("%.1f", dps(pop, 0)) + ")");
        boolean ratioOk = true, lemonTop = true, monotone = true, bombOverPop = true;
        StringBuilder bad = new StringBuilder();
        for (WeaponType t : WeaponType.values()) {
            WeaponDef w = gd.weapon(t);
            double r = dps(w, 10) / dps(w, 0);
            if (r < 2.5 || r > 4.0) { ratioOk = false; bad.append(t).append(' ').append(String.format("%.2f", r)).append(' '); }
            for (int lv = 1; lv <= 10; lv++) if (dps(w, lv) <= dps(w, lv - 1)) monotone = false;
        }
        for (int lv = 0; lv <= 10; lv++) {
            double lemon = dps(gd.weapon(WeaponType.LEMON_LEAF), lv);
            for (WeaponType t : WeaponType.values()) if (t != WeaponType.LEMON_LEAF && dps(gd.weapon(t), lv) >= lemon) lemonTop = false;
            if (dps(gd.weapon(WeaponType.BOMB_EGG), lv) <= dps(pop, lv)) bombOverPop = false;
        }
        check(ratioOk, "Cân bằng: mỗi vũ khí mạnh lên khoảng 2,5 đến 4 lần từ cấp 0 lên cấp 10, không tăng vọt kiểu lũy thừa" + (ratioOk ? "" : " (sai: " + bad + ")"));
        check(monotone, "Cân bằng: sát thương/giây luôn tăng khi lên cấp, với cả 4 vũ khí");
        check(lemonTop, "Cân bằng: Lá Chanh (đắt nhất) có sát thương/giây cao nhất ở mọi cấp 0 đến 10");
        check(bombOverPop, "Cân bằng: Trứng Nổ luôn hơn Hạt Ngô cùng cấp về sát thương/giây (còn có nổ diện rộng)");
        boolean priceOrder = gd.weapon(WeaponType.POPCORN).price() < gd.weapon(WeaponType.BOMB_EGG).price()
                && gd.weapon(WeaponType.BOMB_EGG).price() < gd.weapon(WeaponType.ROCKET_FEATHER).price()
                && gd.weapon(WeaponType.ROCKET_FEATHER).price() < gd.weapon(WeaponType.LEMON_LEAF).price();
        check(priceOrder, "Cân bằng: giá vũ khí tăng dần Hạt Ngô < Trứng Nổ < Lông Vũ Tên Lửa < Lá Chanh");
        double matchGain = dps(pop, 5) / dps(pop, 0);   // một cấp trong màn và một cấp vĩnh viễn nhân cùng một hệ số
        check(matchGain > 1.5 && matchGain < 2.5, "Cân bằng: 5 cấp nâng cấp trong màn làm Hạt Ngô mạnh gấp " + String.format("%.2f", matchGain) + " lần (1,5 đến 2,5)");

        // --- Sao rơi rải theo màn ---
        int typesWithStar = 0;
        for (EnemyType t : EnemyType.values()) if (starChance(t) > 0) typesWithStar++;
        check(typesWithStar >= 4, "Cân bằng: Sao rơi từ ít nhất 4 loại quái để vũ khí lên dần ngay trong màn (" + typesWithStar + " loại)");
        double prev = 0;
        boolean starRise = true;
        StringBuilder stars = new StringBuilder();
        for (StageDef st : gd.stages()) {
            double e = expectedStars(st);
            if (e < prev) starRise = false;
            prev = e;
            stars.append(String.format("%.1f ", e));
        }
        check(starRise && expectedStars(gd.stage(1)) >= 1.0, "Cân bằng: Sao kỳ vọng từ quái thường tăng dần theo màn, màn 1 có ít nhất 1 (" + stars.toString().trim() + ")");

        // --- Hệ số quái theo màn ---
        boolean multRange = true;
        for (StageDef st : gd.stages()) {
            if (st.hpMult() < 0.5f || st.hpMult() > 2f || st.damageMult() < 0.5f || st.damageMult() > 2f) multRange = false;
        }
        check(multRange, "Cân bằng: hệ số máu/sát thương quái theo màn trong khoảng 0,5 đến 2");
        StageDef s1 = gd.stage(1);
        check(s1.hpMult() == 1f && s1.damageMult() == 1f, "Cân bằng: màn 1 (hướng dẫn) giữ hệ số 1,0");
        {
            PlayerProfile pf = PlayerProfile.createDefault();
            StageDef s4 = gd.stage(4);
            EnemyDef crow = gd.enemy(EnemyType.CROW);
            GameSession a = new GameSession(SessionConfig.story(pf, 1), new Random(1), false);
            GameSession b = new GameSession(SessionConfig.story(pf, 4), new Random(1), false);
            Enemy c1 = a.spawnEnemy(EnemyType.CROW, 100), c4 = b.spawnEnemy(EnemyType.CROW, 100);
            check(c1.getMaxHp() == crow.hp() && c1.getDamage() == crow.contactDamage(), "Màn 1: Quạ giữ nguyên máu " + crow.hp() + " và sát thương " + crow.contactDamage());
            check(c4.getMaxHp() == Math.round(crow.hp() * s4.hpMult()) && c4.getDamage() == Math.round(crow.contactDamage() * s4.damageMult()),
                    "Màn 4: Quạ nhân hệ số của màn (máu " + c4.getMaxHp() + ", sát thương " + c4.getDamage() + ")");
            Enemy robotS4 = b.spawnEnemy(EnemyType.ROBOT_CHICKEN, 200);
            check(robotS4.getWeapon() != null && robotS4.getWeapon().getDamage() == Math.round(gd.enemy(EnemyType.ROBOT_CHICKEN).bulletDamage() * s4.damageMult()),
                    "Màn 4: đạn Gà Robot cũng nhân hệ số sát thương của màn (" + (robotS4.getWeapon() == null ? -1 : robotS4.getWeapon().getDamage()) + ")");
            var boss4 = gd.boss(BossType.BOSS_THUNDER_EAGLE);
            check(BossFactory.create(BossType.BOSS_THUNDER_EAGLE, BossMode.STORY, b).getMaxHp() == boss4.getHp(Difficulty.NORMAL),
                    "Màn 4: máu boss chỉ theo số hit của độ khó, không nhân hệ số quái theo màn");
        }

        // --- Không có đòn nào lấy quá nhiều máu ---
        boolean smallHits = true;
        StringBuilder big = new StringBuilder();
        float hard = gd.difficulty(Difficulty.HARD).enemyDamageMult();
        for (EnemyType t : EnemyType.values()) {
            EnemyDef d = gd.enemy(t);
            if (Math.max(d.contactDamage(), d.bulletDamage()) * hard > 35) { smallHits = false; big.append(t).append(' '); }
        }
        for (BossType t : BossType.values()) {
            BossDef d = gd.boss(t);
            if (Math.max(d.contactDamage(), d.bulletDamage()) * hard > 40) { smallHits = false; big.append(t).append(' '); }
        }
        check(smallHits, "Cân bằng: ở độ Khó không đòn nào của quái/boss quá 35-40 máu (cấp 1 có 100 máu)" + (smallHits ? "" : " (sai: " + big + ")"));

        // --- Máu boss tăng dần theo độ khó và boss cuối là boss máu nhất ---
        boolean finalBiggest = true;
        for (BossType t : BossType.values()) if (gd.boss(t).getHp(Difficulty.NORMAL) > gd.boss(BossType.BOSS_SKY_EAGLE).getHp(Difficulty.NORMAL)) finalBiggest = false;
        check(finalBiggest && gd.boss(BossType.BOSS_THUNDER_EAGLE).getHp(Difficulty.NORMAL) > gd.boss(BossType.BOSS_MIMI).getHp(Difficulty.NORMAL),
                "Cân bằng: Thiên Ưng nhiều máu nhất, Tướng Ưng Sấm nhiều hơn Mimi");
    }
}
