package tools;

import animation.AssetLoader;
import gameobject.Player;
import gameobject.Weapon;
import gameobject.data.GameData;
import gameobject.data.WeaponDef;
import gameobject.enemy.Enemy;
import gameobject.manager.GameSession;
import gameobject.manager.ShopService;
import gameobject.profile.NotEnoughCoinException;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.type.Difficulty;
import gameobject.type.EventType;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import userinterface.GameManager;
import userinterface.InputManager;
import userinterface.ScreenId;
import userinterface.screen.LoadingScreen;

/** Kiểm tra tự động cho B6: ShopService, màn Loading, Tùy chọn, Cửa hàng của Pi, Cây kỹ năng. Ảnh chụp ra out/screens/. */
final class B6Checks {

    private static final InputManager IN = new InputManager();
    private static final GameManager GM = GameManager.getInstance();

    private B6Checks() { }

    private static void check(boolean ok, String msg) { HealthCheck.check(ok, msg); }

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

    private static void cheatKill(GameSession s, boolean includeBoss) {
        for (Enemy e : new ArrayList<>(s.getEnemies())) {
            if (!e.isAlive() || !e.isVisible()) continue;
            boolean member = s.getEncounter() != null && s.getEncounter().contains(e);
            if (member && !includeBoss) continue;
            if (e.takeDamage(99999) && e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0);
        }
    }

    /** Bỏ qua mọi đoạn hội thoại đang chiếu (Esc) để các bài thử cũ đi tiếp luồng màn chơi. */
    private static void skipDialogue() {
        for (int i = 0; i < 6 && GM.getCurrentId() == ScreenId.DIALOGUE; i++) { press(KeyEvent.VK_ESCAPE); step(1); }
    }

    private static void winCurrentStage() {
        for (int f = 0; f < 40000 && GM.getCurrentId() == ScreenId.PLAY; f++) {
            GameSession cur = GM.getSession();
            cur.getPlayer().activateShield(100);
            cheatKill(cur, cur.getRunner().getState() == gameobject.manager.RunnerState.BOSS_FIGHT && cur.getRunner().getStateTimer() > 160);
            step(1);
        }
    }

    static void run() throws Exception {
        GameData gd = GameData.get();
        Path dir = Files.createTempDirectory("gachien-b6");
        System.setProperty("gachien.save", dir.resolve("save.properties").toString());

        // ===== ShopService =====
        PlayerProfile p = PlayerProfile.createDefault();
        p.setProgress(7, 0, 1000);
        boolean refused = false;
        try { ShopService.buyWeapon(p, WeaponType.LEMON_LEAF); } catch (NotEnoughCoinException e) { refused = e.getRequired() == 2000 && e.getCurrent() == 1000; }
        check(refused && p.getGold() == 1000, "Mua Lá Chanh (2000 xu) khi có 1000 xu: bị từ chối và không trừ xu");
        int cost = ShopService.buyWeapon(p, WeaponType.BOMB_EGG);
        check(cost == 400 && p.getGold() == 600 && p.getWeaponInventory().isOwned(WeaponType.BOMB_EGG), "Mua Trứng Nổ: trừ 400 xu, còn 600");
        boolean dup = false;
        try { ShopService.buyWeapon(p, WeaponType.BOMB_EGG); } catch (IllegalStateException | NotEnoughCoinException e) { dup = e instanceof IllegalStateException; }
        check(dup, "Mua lại vũ khí đã có bị chặn");
        int c1 = ShopService.upgradeWeapon(p, WeaponType.POPCORN), c2 = ShopService.upgradeWeapon(p, WeaponType.POPCORN);
        check(c1 == 40 && c2 == 80 && p.getGold() == 480 && p.getWeaponInventory().getUpgradeLevel(WeaponType.POPCORN) == 2,
                "Nâng cấp Hạt Ngô: lần 1 giá 40, lần 2 giá 80 (giá gốc x (cấp + 1))");
        boolean notOwned = false;
        try { ShopService.upgradeWeapon(p, WeaponType.ROCKET_FEATHER); } catch (IllegalStateException | NotEnoughCoinException e) { notOwned = e instanceof IllegalStateException; }
        boolean selBad = false;
        try { ShopService.selectWeapon(p, WeaponType.LEMON_LEAF); } catch (IllegalStateException e) { selBad = true; }
        check(notOwned && selBad, "Nâng cấp hoặc chọn vũ khí chưa mua bị chặn");
        check(ShopService.learnSkill(p, SkillType.WIND_FIRERATE) && ShopService.learnSkill(p, SkillType.WIND_FIRERATE) && !ShopService.learnSkill(p, SkillType.WIND_FIRERATE),
                "Cấp 7 có 2 điểm kỹ năng: học 2 cấp Tốc Bắn rồi hết điểm");
        for (WeaponType t : WeaponType.values()) {
            WeaponDef d = gd.weapon(t);
            Weapon w = Weapon.createPlayerWeapon(t, 4);
            if (w.getDamage() != d.damageAt(4) || Math.abs(w.getEffectiveFireRate() - d.fireRateFramesAt(4)) > 0.01f) { check(false, "WeaponDef.damageAt/fireRateFramesAt khớp Weapon ở cấp 4: " + t); }
        }
        check(true, "Công thức chỉ số theo cấp trong WeaponDef khớp vũ khí thật (4 loại, cấp 4)");

        // ===== Loading =====
        GM.startLoading();
        check(GM.getCurrentId() == ScreenId.LOADING, "Khởi động vào màn Loading");
        int frames = 0;
        while (GM.getCurrentId() == ScreenId.LOADING && frames < 2000) {
            step(1);
            frames++;
            if (frames == 60) snap("20_loading");
        }
        check(GM.getCurrentId() == ScreenId.MENU && GM.getProfile() != null && frames >= 120 && frames < 400,
                "Loading nạp xong rồi vào Menu sau " + frames + " frame (tối thiểu 120)");

        // Loading lỗi dữ liệu
        String oldRes = System.getProperty("gachien.res");
        System.setProperty("gachien.res", dir.resolve("khong-co").toString());
        GM.startLoading();
        for (int i = 0; i < 60; i++) step(1);
        boolean err = GM.getCurrentScreen() instanceof LoadingScreen ls && ls.hasError();
        snap("21_loading_error");
        press(KeyEvent.VK_ESCAPE);
        check(err && GM.isQuitRequested(), "Thiếu thư mục res: Loading dừng và báo lỗi, Esc để thoát");
        if (oldRes == null) System.clearProperty("gachien.res"); else System.setProperty("gachien.res", oldRes);
        gd.load();                                          // nạp lại sau lần lỗi (dữ liệu bị xóa khi nạp hỏng)
        AssetLoader.clearCache();

        // ===== Tùy chọn =====
        PlayerProfile prof = PlayerProfile.createDefault();
        prof.setProgress(6, 0, 1000);
        SaveManager sm = new SaveManager(dir.resolve("b6.properties"));
        GM.init(prof, sm);
        step(20);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);                            // Cốt truyện -> Đấu Boss -> Vô Tận -> Cửa hàng -> Tùy chọn
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.OPTIONS, "Menu: Tùy chọn");
        step(20);
        snap("22_options");
        press(KeyEvent.VK_RIGHT);                           // Thường -> Khó
        check(prof.getSettings().getDifficulty() == Difficulty.HARD, "Tùy chọn: ► đổi độ khó Thường -> Khó (chọn tự do)");
        press(KeyEvent.VK_RIGHT);
        check(prof.getSettings().getDifficulty() == Difficulty.EASY, "Đổi độ khó vòng tròn: Khó -> Dễ");
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_LEFT);
        check(prof.getSettings().getMusicVolume() == 75, "Thanh nhạc nền: ←→ đổi 5% mỗi lần (70 -> 75)");
        press(KeyEvent.VK_ESCAPE);
        step(2);
        check(GM.getCurrentId() == ScreenId.MENU && sm.exists() && sm.load().getSettings().getDifficulty() == Difficulty.EASY
                && sm.load().getSettings().getMusicVolume() == 75, "Esc: về Menu và lưu tùy chọn ra file");

        // ===== Cửa hàng =====
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);                            // Cốt truyện -> Đấu Boss -> Vô Tận -> Cửa hàng
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.SHOP, "Menu: Cửa hàng");
        step(30);
        snap("23_shop_weapons");
        press(KeyEvent.VK_DOWN);                            // Trứng Nổ
        press(KeyEvent.VK_ENTER);
        check(prof.getGold() == 600 && prof.getWeaponInventory().isOwned(WeaponType.BOMB_EGG), "Shop: Enter mua Trứng Nổ (1000 -> 600 xu)");
        step(5);
        snap("24_shop_bought");
        press(KeyEvent.VK_ENTER);
        check(prof.getWeaponInventory().getSelectedWeapon() == WeaponType.BOMB_EGG, "Shop: Enter lần nữa chọn Trứng Nổ mang vào màn");
        press(KeyEvent.VK_DOWN);                            // Tia... -> Lông Vũ (index 2)
        press(KeyEvent.VK_ENTER);
        check(prof.getGold() == 600 && !prof.getWeaponInventory().isOwned(WeaponType.ROCKET_FEATHER), "Không đủ xu mua Lông Vũ (900): Pi báo, không mất xu");
        press(KeyEvent.VK_TAB);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        check(prof.getWeaponInventory().getUpgradeLevel(WeaponType.POPCORN) == 2 && prof.getGold() == 600 - 40 - 80,
                "Tab Nâng cấp: Hạt Ngô lên cấp 2 (40 + 80 xu)");
        step(5);
        snap("25_shop_upgrade");
        press(KeyEvent.VK_TAB);
        step(5);
        press(KeyEvent.VK_ENTER);
        check(prof.getSkillTree().getRank(SkillType.POWER_PIERCE) == 1 && prof.getAvailableSkillPoints() == 1, "Tab Cây kỹ năng: Enter học Đạn Xuyên (cấp 6 có 2 điểm, còn 1)");
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        check(prof.getSkillTree().getRank(SkillType.WIND_FIRERATE) == 1 && prof.getAvailableSkillPoints() == 0, "Chọn Tốc Bắn bằng phím mũi tên và học; hết điểm");
        step(5);
        snap("26_shop_skills");
        press(KeyEvent.VK_ENTER);
        check(prof.getSkillTree().getRank(SkillType.WIND_FIRERATE) == 1, "Hết điểm kỹ năng: Enter không học thêm");
        press(KeyEvent.VK_ESCAPE);
        step(2);
        PlayerProfile reloaded = sm.load();
        check(GM.getCurrentId() == ScreenId.MENU && reloaded.getGold() == 480 && reloaded.getWeaponInventory().isOwned(WeaponType.BOMB_EGG)
                && reloaded.getWeaponInventory().getUpgradeLevel(WeaponType.POPCORN) == 2 && reloaded.getSkillTree().getRank(SkillType.POWER_PIERCE) == 1,
                "Thoát Cửa hàng: xu, vũ khí, nâng cấp, kỹ năng đều đã lưu ra file");

        // vũ khí đã chọn và kỹ năng có tác dụng trong ván
        press(KeyEvent.VK_ENTER);                           // Cốt truyện
        press(KeyEvent.VK_ENTER);                           // vào màn 1
        skipDialogue();
        Player pl = GM.getSession().getPlayer();
        check(GM.getCurrentId() == ScreenId.PLAY && pl.getWeapon().getType() == WeaponType.BOMB_EGG && pl.getStats().pierceCount == 2 && pl.getStats().fireRateBonusPct == 10,
                "Vào ván: mang đúng Trứng Nổ đã chọn; kỹ năng Đạn Xuyên và Tốc Bắn +10% đã có hiệu lực");

        // ===== Cây kỹ năng trong ván (Tạm dừng) =====
        prof.setProgress(9, 0, prof.getGold());             // cấp 9 = 3 điểm, đã dùng 2
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        step(30);
        Player pl2 = GM.getSession().getPlayer();
        float rate0 = pl2.getWeapon().getEffectiveFireRate();
        press(KeyEvent.VK_ESCAPE);
        press(KeyEvent.VK_DOWN);                            // Cây kỹ năng
        press(KeyEvent.VK_ENTER);
        check(GM.overlayCount() == 2, "Tạm dừng -> Cây kỹ năng: hai overlay xếp chồng");
        step(10);
        snap("27_pause_skilltree");
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_ENTER);                           // Tốc Bắn cấp 2
        check(prof.getSkillTree().getRank(SkillType.WIND_FIRERATE) == 2 && pl2.getStats().fireRateBonusPct == 20 && pl2.getWeapon().getEffectiveFireRate() < rate0,
                "Học kỹ năng giữa ván: có tác dụng ngay (Tốc Bắn 20%, hồi " + String.format("%.1f", pl2.getWeapon().getEffectiveFireRate()) + " < " + String.format("%.1f", rate0) + ")");
        press(KeyEvent.VK_ESCAPE);
        check(GM.overlayCount() == 1, "Esc: đóng Cây kỹ năng, quay lại Tạm dừng");
        press(KeyEvent.VK_DOWN);                            // Cài đặt
        press(KeyEvent.VK_ENTER);
        step(10);
        snap("28_pause_settings");
        int music0 = prof.getSettings().getMusicVolume();
        press(KeyEvent.VK_LEFT);
        check(GM.overlayCount() == 2 && prof.getSettings().getMusicVolume() == music0 - 5, "Cài đặt trong ván: chỉnh được âm lượng");
        Difficulty d0 = prof.getSettings().getDifficulty();
        press(KeyEvent.VK_UP);
        press(KeyEvent.VK_RIGHT);
        check(prof.getSettings().getDifficulty() == d0, "Cài đặt trong ván: không đổi được độ khó");
        press(KeyEvent.VK_ESCAPE);
        press(KeyEvent.VK_ESCAPE);
        check(GM.overlayCount() == 0 && GM.getCurrentId() == ScreenId.PLAY, "Đóng hết overlay: trở lại ván");

        // ===== Kết quả -> Cửa hàng -> Tiếp tục chiến đấu =====
        prof.setProgress(1, 0, 0);
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        skipDialogue();
        step(5);
        winCurrentStage();
        skipDialogue();
        check(GM.getCurrentId() == ScreenId.RESULT, "Thắng màn 1: sang Kết quả");
        step(60);
        snap("29_result_countdown");
        step(200);
        check(GM.getCurrentId() == ScreenId.SHOP, "Không chạm gì 3 giây: Kết quả tự vào Cửa hàng");
        step(30);
        snap("30_shop_from_result");
        press(KeyEvent.VK_N);
        step(2);
        skipDialogue();
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().stageId == 2, "Cửa hàng: N (Tiếp tục chiến đấu) vào màn 2");
        GM.getSession().getPlayer().takeDamage(99999);
        step(100);
        GM.requestChange(ScreenId.MENU, null);
        step(3);

        // hủy tự vào Cửa hàng khi có thao tác
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        skipDialogue();
        step(5);
        winCurrentStage();
        skipDialogue();
        step(100);
        press(KeyEvent.VK_RIGHT);                           // có thao tác: hủy đếm ngược
        step(250);
        check(GM.getCurrentId() == ScreenId.RESULT, "Có thao tác (phím): hủy tự vào Cửa hàng, ở lại màn Kết quả");
        press(KeyEvent.VK_RIGHT);                           // Chơi lại -> Cửa hàng
        press(KeyEvent.VK_ENTER);                           // nút Cửa hàng
        step(2);
        check(GM.getCurrentId() == ScreenId.SHOP, "Kết quả: nút Cửa hàng vào Cửa hàng");
    }
}
