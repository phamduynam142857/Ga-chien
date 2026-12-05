package tools;

import gameobject.Player;
import gameobject.data.BossDef;
import gameobject.data.GameData;
import gameobject.type.Difficulty;
import gameobject.enemy.Enemy;
import gameobject.item.Item;
import gameobject.manager.FormationFactory;
import gameobject.manager.GameSession;
import gameobject.manager.RewardSystem;
import gameobject.manager.RunnerState;
import gameobject.manager.SessionConfig;
import gameobject.manager.StageResult;
import gameobject.manager.WaveSpawner;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.type.BossType;
import gameobject.type.EnemyType;
import gameobject.type.EventType;
import gameobject.type.FormationType;
import gameobject.type.ItemType;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import userinterface.GameManager;
import userinterface.InputManager;
import userinterface.ScreenId;

/** Kiểm tra tự động cho B5: đội hình, WaveSpawner, StoryRunner, kết quả/mở khóa, GameManager và các màn hình. Xuất ảnh chụp các màn hình ra out/screens/. */
final class B5Checks {

    private static final InputManager IN = new InputManager();
    private static final GameManager GM = GameManager.getInstance();

    private B5Checks() { }

    private static void check(boolean ok, String msg) { HealthCheck.check(ok, msg); }

    /** Giết mọi quái đang hiện trên màn hình như một người chơi rất mạnh (đi qua đúng đường sự kiện ENEMY_KILLED). */
    private static void cheatKill(GameSession s, boolean includeBoss) {
        for (Enemy e : new ArrayList<>(s.getEnemies())) {
            if (!e.isAlive() || !e.isVisible()) continue;
            boolean member = s.getEncounter() != null && s.getEncounter().contains(e);
            if (member && !includeBoss) continue;
            if (e.takeDamage(99999) && e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0);
        }
    }

    private static void step(int n) {
        for (int i = 0; i < n; i++) {
            GM.update(IN);
            IN.endFrame();
        }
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

    static void run() throws Exception {
        // ===== Thành phần quái và đội hình =====
        List<EnemyType> comp = WaveSpawner.parseComposition("4V+4Q");
        check(comp.size() == 8 && comp.get(0) == EnemyType.SOLDIER_DUCK && comp.get(4) == EnemyType.CROW, "Thành phần \"4V+4Q\": 4 Vịt lính rồi 4 Quạ");
        boolean threw = false;
        try { WaveSpawner.parseComposition("4X"); } catch (IllegalArgumentException e) { threw = true; }
        check(threw && WaveSpawner.parseComposition("3G+2R+1U").size() == 6, "Thành phần sai ký hiệu bị từ chối; \"3G+2R+1U\" có 6 quái");

        boolean slotsOk = true;
        for (FormationType f : FormationType.values()) {
            for (int n : new int[]{1, 4, 10, 20}) {
                List<FormationFactory.Slot> sl = FormationFactory.slots(f, n);
                if (sl.size() != n) slotsOk = false;
                for (FormationFactory.Slot s : sl) if (s.x() < 20 || s.x() > 890 || s.delay() < 0) slotsOk = false;
            }
        }
        check(slotsOk, "Mọi đội hình (8 kiểu x 4 số lượng) cho vị trí trong màn hình và độ trễ hợp lệ");
        List<FormationFactory.Slot> v = FormationFactory.slots(FormationType.V_SHAPE, 7);
        List<FormationFactory.Slot> vi = FormationFactory.slots(FormationType.V_INVERTED, 7);
        List<FormationFactory.Slot> row = FormationFactory.slots(FormationType.ROW, 10);
        check(v.get(0).delay() == 0 && Math.abs(v.get(0).x() - 465) < 1 && vi.get(0).delay() > 0 && row.get(8).delay() == 120 && row.get(7).delay() == 0,
                "Chữ V: quái giữa đi trước; chữ V ngược: quái giữa đi sau; hàng ngang 10 quái chia 2 hàng cách nhau 120 frame");

        // ===== WaveSpawner: giới hạn quái cùng lúc =====
        {
            GameSession s = new GameSession(SessionConfig.story(PlayerProfile.createDefault(), 1), new Random(1), false);
            WaveSpawner sp = new WaveSpawner();
            sp.loadWave("30G", FormationType.ROW);
            int maxAlive = 0;
            for (int i = 0; i < 400; i++) { sp.update(s, 20); maxAlive = Math.max(maxAlive, s.getEnemies().size()); }
            check(maxAlive == 20 && sp.getRemaining() == 10, "Giới hạn 20 quái cùng lúc: wave 30 quái, sinh 20, 10 chờ trong hàng đợi");
            for (int i = 0; i < 12; i++) s.getEnemies().get(i).destroy();
            s.getEnemies().removeIf(e -> !e.isAlive());
            for (int i = 0; i < 5; i++) sp.update(s, 20);
            check(sp.isDone() && s.getEnemies().size() <= 20, "Có chỗ trống thì quái chờ được sinh nốt");
        }

        // ===== StoryRunner: chạy trọn màn 1 =====
        PlayerProfile pf = PlayerProfile.createDefault();
        GameSession s = new GameSession(SessionConfig.story(pf, 1), new Random(5));
        Player p = s.getPlayer();
        List<RunnerState> seq = new ArrayList<>();
        int introFrames = 0, warnFrames = 0, itemsBefore = 0, itemsAfter = 0, enemiesDuringWarning = 0;
        RunnerState last = null;
        int bossFightFrames = 0;
        for (int f = 0; f < 40000 && !s.getRunner().isFinished(); f++) {
            RunnerState st = s.getRunner().getState();
            if (st != last) {
                seq.add(st);
                last = st;
            }
            if (st == RunnerState.INTRO) introFrames++;
            if (st == RunnerState.BOSS_WARNING) { warnFrames++; enemiesDuringWarning += s.getEnemies().size(); }
            if (st == RunnerState.BOSS_FIGHT) { bossFightFrames++; itemsBefore = s.getItems().size(); }
            if (f % 100 == 0) p.activateShield(300);
            boolean killBoss = st == RunnerState.BOSS_FIGHT && bossFightFrames > 100;
            cheatKill(s, killBoss);
            int itemsPre = s.getItems().size();
            s.update();
            if (st == RunnerState.BOSS_FIGHT && s.getRunner().getState() == RunnerState.BOSS_DEFEATED) itemsAfter = s.getItems().size() - itemsPre;
        }
        if (seq.get(seq.size() - 1) != s.getRunner().getState()) seq.add(s.getRunner().getState());   // trạng thái cuối (COMPLETE) vừa đặt trong frame cuối
        List<RunnerState> expected = List.of(RunnerState.INTRO, RunnerState.WAVE_ACTIVE, RunnerState.WAVE_BREAK,
                RunnerState.WAVE_ACTIVE, RunnerState.WAVE_BREAK, RunnerState.WAVE_ACTIVE, RunnerState.WAVE_BREAK,
                RunnerState.BOSS_WARNING, RunnerState.BOSS_FIGHT, RunnerState.BOSS_DEFEATED, RunnerState.COMPLETE);
        check(seq.equals(expected), "Màn 1 đi đúng chuỗi trạng thái: tên màn, 3 wave (mỗi wave nghỉ), cảnh báo boss, đánh boss, thưởng, thắng" + (seq.equals(expected) ? "" : " (thực tế " + seq + ")"));
        check(introFrames == 120 && warnFrames == 240 && enemiesDuringWarning == 0,
                "Tên màn 120 frame; cảnh báo boss đúng 3 giây (" + warnFrames + " frame) và không sinh quái trong lúc đó");
        check(s.getEncounter() != null && s.getEncounter().getMainBoss().getMaxHp() == GameData.get().boss(BossType.BOSS_TURKEY).getHp(Difficulty.NORMAL) && s.getEncounter().isCleared(),
                "Boss Gà Tây độ Thường: máu theo số hit trong bosses.csv; hạ cả nhóm mới thắng");
        check(itemsAfter >= 7, "Hạ boss: phần thưởng chắc chắn rơi ra (>= 7 vật phẩm: 1 Sao, 1 Thóc, 4 Coin, 1 Khiên), thực tế " + itemsAfter);
        StageResult r = s.buildResult(true);
        check(r.won && r.wavesCleared == 3 && r.firstClear && r.newlyUnlockedStage == 2 && r.kills >= 25 && r.expGained >= 100 + 10 * 20,
                "Kết quả: thắng, 3 wave, lần thắng đầu, mở màn 2, hạ " + r.kills + " quái, EXP " + r.expGained);
        check(s.getPlayer().getGold() > 0, "Xu được hút về người chơi sau khi hạ boss (" + s.getPlayer().getGold() + " xu)");
        p.saveTo(pf);
        RewardSystem.settle(r, pf);
        check(pf.isStageCleared(1) && pf.isStageUnlocked(2) && !pf.isStageUnlocked(3) && pf.isBossUnlocked(BossType.BOSS_TURKEY) && pf.isBossUnlocked(BossType.BOSS_DUCK_CAPTAIN) == false,
                "Chốt kết quả: màn 1 đã thắng, mở màn 2, chưa mở màn 3; Boss 1 mở, Boss 2 chưa");
        GameSession replay = new GameSession(SessionConfig.story(pf, 1), new Random(5));
        check(Math.abs(replay.getRewardMultiplier() - 0.5f) < 1e-4 && !replay.buildResult(true).firstClear && replay.buildResult(true).newlyUnlockedStage == 0,
                "Chơi lại màn 1: thưởng x0,5, không còn là lần thắng đầu");

        // người chơi chết
        {
            GameSession d = new GameSession(SessionConfig.story(PlayerProfile.createDefault(), 1), new Random(5));
            d.getPlayer().takeDamage(99999);
            d.update();
            check(d.isPlayerDead() && !d.buildResult(false).won, "Người chơi chết: ván kết thúc thua");
        }

        // ===== GameManager: chuyển giao diện =====
        PlayerProfile profile = PlayerProfile.createDefault();
        Path tmp = Files.createTempDirectory("gachien-b5").resolve("save.properties");
        SaveManager sm = new SaveManager(tmp);
        GM.init(profile, sm);
        check(GM.getCurrentId() == ScreenId.MENU, "Khởi động vào Menu");
        step(20);
        snap("01_menu");
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.STORY_SELECT, "Menu: Enter ở nút Cốt truyện sang màn chọn màn");
        step(20);
        snap("02_story_select");
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.STORY_SELECT, "Màn 2 đang khóa: Enter không vào được");
        press(KeyEvent.VK_LEFT);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Chọn màn 1 rồi Enter: chiếu hội thoại đầu màn trước khi chơi");
        press(KeyEvent.VK_ESCAPE);                                 // bỏ qua hội thoại
        step(1);
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession() != null && GM.getSession().getConfig().stageId == 1, "Bỏ qua hội thoại (Esc): vào màn chơi");

        step(60);
        snap("03_play_intro");
        step(200);
        // chơi thật một lúc để có quái trên màn hình
        GM.getSession().getPlayer().activateShield(2000);
        step(250);
        snap("04_play_wave");

        // tạm dừng
        int t0 = GM.getSession().getRunner().getStateTimer();
        press(KeyEvent.VK_ESCAPE);
        check(GM.hasOverlay(), "Esc: mở màn Tạm dừng (overlay)");
        step(60);
        snap("05_pause");
        check(GM.getSession().getRunner().getStateTimer() == t0 + 0 || GM.getSession().getRunner().getStateTimer() == t0, "Khi tạm dừng, thế giới đứng yên hoàn toàn (60 frame trôi qua, bộ đếm trạng thái không đổi)");
        press(KeyEvent.VK_ESCAPE);
        step(5);
        check(!GM.hasOverlay() && GM.getSession().getRunner().getStateTimer() != t0, "Esc lần nữa: tiếp tục chơi");
        GM.onFocusLost();
        check(GM.hasOverlay(), "Mất focus cửa sổ: tự tạm dừng");
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);                                   // Tiếp tục -> Cây kỹ năng -> Cài đặt -> Thoát về menu
        press(KeyEvent.VK_ENTER);
        step(2);
        snap("06_confirm_quit");
        press(KeyEvent.VK_Y);
        step(2);
        check(GM.getCurrentId() == ScreenId.MENU && sm.exists(), "Thoát về menu có xác nhận; hồ sơ được lưu ra file");

        // thắng màn 1 qua giao diện
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.PLAY, "Menu -> Chọn màn -> Chơi (mặc định chọn màn 1 chưa thắng)");
        GameSession gs = GM.getSession();
        boolean snapWarn = false, snapBoss = false;
        for (int f = 0; f < 40000 && GM.getCurrentId() == ScreenId.PLAY; f++) {
            GameSession cur = GM.getSession();
            cur.getPlayer().activateShield(100);
            RunnerState st = cur.getRunner().getState();
            cheatKill(cur, st == RunnerState.BOSS_FIGHT && cur.getRunner().getStateTimer() > 160);
            if (st == RunnerState.BOSS_WARNING && cur.getRunner().getStateTimer() == 100 && !snapWarn) { snapWarn = true; snap("07_boss_warning"); }
            if (st == RunnerState.BOSS_FIGHT && cur.getRunner().getStateTimer() == 150 && !snapBoss) { snapBoss = true; snap("08_boss_fight"); }
            step(1);
        }
        check(GM.getCurrentId() == ScreenId.DIALOGUE && GM.getProfile().isStageCleared(1), "Thắng màn: chiếu hội thoại cuối màn, hồ sơ đã ghi màn 1 đã thắng");
        press(KeyEvent.VK_ESCAPE);
        step(1);
        check(GM.getCurrentId() == ScreenId.RESULT, "Hết hội thoại cuối màn: sang màn Kết quả");
        step(30);
        snap("09_result");
        press(KeyEvent.VK_ENTER);
        step(2);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Kết quả: Enter (Màn tiếp) chiếu hội thoại đầu màn 2");
        press(KeyEvent.VK_ESCAPE);
        step(1);
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().stageId == 2, "Bỏ qua hội thoại: vào màn 2");
        step(20);
        snap("10_story_stage2");

        // chết -> Game Over -> chơi lại
        gs = GM.getSession();
        gs.getPlayer().takeDamage(99999);
        step(120);
        check(GM.getCurrentId() == ScreenId.GAME_OVER, "Hết máu: sang màn Game Over sau một lúc");
        step(30);
        snap("11_game_over");
        press(KeyEvent.VK_ENTER);
        step(2);
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().stageId == 2 && !GM.getSession().isPlayerDead(), "Game Over: Chơi lại vào lại đúng màn 2");

        // chọn màn sau khi thắng màn 1
        press(KeyEvent.VK_ESCAPE);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_Y);
        step(2);
        press(KeyEvent.VK_ENTER);
        step(2);
        step(20);
        snap("12_story_select_after");
        check(GM.getProfile().isStageUnlocked(2) && GM.getCurrentId() == ScreenId.STORY_SELECT, "Chọn màn sau khi thắng màn 1: màn 2 đã mở");
        if (Files.exists(tmp)) System.out.println("      Ảnh các màn hình: out/screens/*.png");
    }
}
