package tools;

import animation.AudioManager;
import gameobject.data.DialogueLine;
import gameobject.data.DialogueScript;
import gameobject.data.EndlessWaveDef;
import gameobject.data.GameData;
import gameobject.data.GameDataException;
import gameobject.enemy.Enemy;
import gameobject.item.ItemFactory;
import gameobject.manager.BossEncounter;
import gameobject.manager.EndlessRunner;
import gameobject.manager.GameSession;
import gameobject.manager.RunnerState;
import gameobject.manager.SessionConfig;
import gameobject.manager.StageResult;
import gameobject.manager.StoryRunner;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.profile.StoryProgress;
import gameobject.type.EndingType;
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
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import userinterface.GameManager;
import userinterface.InputManager;
import userinterface.ScreenId;
import userinterface.screen.HowToPlayScreen;

/**
 * Kiểm tra tự động cho B8: Vô Tận (hai vòng, boss kèm quái hộ tống, cân bằng theo vòng), hội thoại (đọc file, chọn lựa,
 * điểm Lòng Dũng Cảm), ba kết thúc, màn Hướng dẫn. Ảnh chụp: out/screens/6*.png.
 */
final class B8Checks {

    private static final InputManager IN = new InputManager();
    private static final GameManager GM = GameManager.getInstance();

    private B8Checks() { }

    private static void check(boolean ok, String msg) { HealthCheck.check(ok, msg); }

    private static void step(int n) { for (int i = 0; i < n; i++) { GM.update(IN); IN.endFrame(); } }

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

    private static PlayerProfile cleared(int upTo) {
        PlayerProfile p = PlayerProfile.createDefault();
        for (int i = 1; i <= upTo; i++) p.markStageCleared(i);
        return p;
    }

    private static boolean parseFails(String... lines) {
        try {
            DialogueScript.parse("thử.txt", List.of(lines));
            return false;
        } catch (GameDataException e) {
            return e.getMessage().contains("thử.txt");
        }
    }

    // ===== VÔ TẬN =====

    private static void endless() {
        GameData gd = GameData.get();
        PlayerProfile pf = PlayerProfile.createDefault();
        GameSession s = new GameSession(SessionConfig.endless(pf), new Random(3));
        s.getPlayer().setWeapon(null);
        check(s.getRunner() instanceof EndlessRunner, "Vô Tận: phiên chơi dùng EndlessRunner");
        EndlessRunner r = (EndlessRunner) s.getRunner();
        check(r.getState() == RunnerState.INTRO && r.getCycle() == 1 && r.getWaveLabel().equals("VÔ TẬN"), "Vô Tận: mở đầu bằng màn giới thiệu, vòng 1");

        List<String> bossOrder = new ArrayList<>();
        List<String> expected = new ArrayList<>();
        for (EndlessWaveDef w : gd.endlessWaves()) if (w.isBossWave()) expected.add(w.bossType().name());
        boolean escortStart = false, escortHalf = false, escortWrong = false, labelBoss = false, magnetNone = true;
        boolean sawCycle2 = false, hpScaleOk = false;
        int lastWave = -1;
        for (int f = 0; f < 90000 && r.getCycle() < 3; f++) {
            s.getPlayer().activateShield(100000);
            RunnerState st = r.getState();
            BossEncounter enc = s.getEncounter();
            if (st == RunnerState.BOSS_FIGHT && r.getCycle() == 1 && enc != null && r.getStateTimer() == 1) {
                bossOrder.add(r.getBossType().name());
                labelBoss |= r.getWaveLabel().contains("BOSS");
            }
            int wave = r.getWaveNumber();
            EndlessWaveDef def = gd.endlessWave(Math.max(1, wave));
            if (st == RunnerState.BOSS_FIGHT && r.getCycle() == 1 && enc != null && r.getStateTimer() == 200) {
                int escorts = escortCount(s, enc);
                if (def.escort().atStart() && escorts > 0) escortStart = true;
                if (!def.escort().atStart() && escorts > 0) escortWrong = true;     // chỉ hộ tống nửa máu: lúc này boss còn trên 50% nên chưa có quái
            }
            if (st == RunnerState.BOSS_FIGHT && r.getCycle() == 1 && enc != null && enc.getHpRatio() < 0.45f
                    && def.escort().atHalf() && !def.escort().atStart() && escortCount(s, enc) > 0) escortHalf = true;
            if (r.getCycle() == 2 && !sawCycle2) {
                sawCycle2 = true;
                hpScaleOk = Math.abs(s.getStatScale().hpMult - 1.3f) < 0.001f;
            }
            if (wave != lastWave) lastWave = wave;
            // hạ quái; boss bị bào máu dần để còn thời gian xem quái hộ tống
            for (Enemy e : new ArrayList<>(s.getEnemies())) {
                if (!e.isAlive() || !e.isVisible()) continue;
                boolean member = enc != null && enc.contains(e) && st == RunnerState.BOSS_FIGHT;
                if (member) { if (f % 6 == 0) e.takeDamage(Math.max(1, e.getMaxHp() / 80)); }
                else if (st != RunnerState.BOSS_FIGHT) {                        // quái hộ tống để yên trong lúc đánh boss
                    e.takeDamage(99999);
                    if (e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0);
                }
            }
            s.update();
        }
        check(bossOrder.equals(expected), "Vô Tận: boss xuất hiện đúng thứ tự trong endless_waves.csv (" + bossOrder.size() + "/" + expected.size() + ")");
        check(labelBoss, "Vô Tận: nhãn wave của boss có chữ BOSS");
        check(escortStart, "Vô Tận: boss có 'escort' đầu trận thì có quái hộ tống ngay");
        check(!escortWrong, "Vô Tận: boss chỉ hộ tống nửa máu thì lúc đầu chưa có quái");
        check(escortHalf, "Vô Tận: hộ tống ở nửa máu xuất hiện khi boss còn dưới 50% máu");
        check(sawCycle2 && hpScaleOk, "Vô Tận: sang vòng 2, máu quái nhân 1,3");
        check(r.getCycle() == 3 && r.getWavesCleared() == 30, "Vô Tận: chạy hết hai vòng (30 wave) rồi sang vòng 3");
        check(s.getGoldGained() > 0, "Vô Tận: có xu và EXP khi hạ quái");
        StageResult res = s.buildResult(false);
        check(res.mode == GameMode.ENDLESS && res.stageName.equals("Vô Tận") && res.cycle == 3 && res.wavesCleared == 30, "Vô Tận: kết quả ghi đúng vòng và số wave");
    }

    private static int escortCount(GameSession s, BossEncounter enc) {
        int n = 0;
        for (Enemy e : s.getEnemies()) if (e.isAlive() && !enc.contains(e)) n++;
        return n;
    }

    private static void endlessScreens() throws Exception {
        PlayerProfile prof = cleared(2);
        Path tmp = Files.createTempDirectory("gachien-b8").resolve("save.properties");
        GM.init(prof, new SaveManager(tmp));
        step(20);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.ENDLESS_LOBBY, "Menu: nút VÔ TẬN mở sảnh Vô Tận");
        step(30);
        snap("60_endless_lobby");
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.PLAY && GM.getSession().getConfig().mode == GameMode.ENDLESS, "Sảnh Vô Tận: BẮT ĐẦU vào ván Vô Tận");
        step(60);
        snap("61_endless_intro");
        step(300);
        snap("62_endless_wave");
        GM.getSession().getPlayer().takeDamage(99999);
        step(130);
        check(GM.getCurrentId() == ScreenId.GAME_OVER, "Hết máu trong Vô Tận: sang Game Over");
        step(30);
        snap("63_endless_game_over");
        press(KeyEvent.VK_ESCAPE);
        step(2);
        check(GM.getCurrentId() == ScreenId.MENU, "Game Over Vô Tận: Esc về Menu");
    }

    // ===== HỘI THOẠI =====

    private static void dialogueData() {
        GameData gd = GameData.get();
        for (int n = 1; n <= 5; n++) {
            DialogueScript sc = gd.dialogue(n);
            check(sc != null && sc.has("PRE") && sc.has("POST"), "Hội thoại màn " + n + ": có đoạn PRE và POST");
        }
        check(gd.dialogue(3).has("MID") && gd.dialogue(3).section("MID").stream().anyMatch(DialogueLine::hasChoices), "Màn 3 có đoạn MID kèm câu hỏi lựa chọn");
        check(gd.endingScript() != null && gd.endingScript().has("FORGIVE") && gd.endingScript().has("LEAVE") && gd.endingScript().has("REVENGE"),
                "Lời kết có đủ ba kết thúc");
        List<DialogueLine> fin = gd.dialogue(5).section("POST");
        DialogueLine q = fin.get(fin.size() - 1);
        check(q.choices().size() == 3 && q.choices().get(0).choiceId().equals(StoryProgress.FINAL_CHOICE_ID)
                && q.choices().get(0).result().equals("FORGIVE") && q.choices().get(2).result().equals("REVENGE"), "Câu hỏi cuối màn 5: ba lựa chọn, kết quả khớp tên kết thúc");

        DialogueScript ok = DialogueScript.parse("mẫu.txt", List.of("# ghi chú", "[PRE]", "Coco|portrait_coco|Xin chào | có dấu gạch", "||Lời dẫn", "?|q1|Có|courage=+2;result=YES", "?|q1|Không"));
        // dòng lựa chọn gắn vào dòng thoại ngay trước nó: ở đây là dòng lời dẫn
        List<DialogueLine> ls = ok.section("pre");
        check(ls.size() == 2 && ls.get(0).text().equals("Xin chào | có dấu gạch") && ls.get(1).isNarration() && ls.get(1).choices().size() == 2
                && ls.get(1).choices().get(0).courageDelta() == 2 && ls.get(1).choices().get(0).result().equals("YES") && ls.get(1).choices().get(1).result().equals("2"),
                "Đọc file hội thoại: dấu | trong lời, lời dẫn, lựa chọn và hiệu ứng");
        check(parseFails("Coco|portrait_coco|trước đoạn"), "File hội thoại: dòng thoại trước tên đoạn báo lỗi kèm tên file");
        check(parseFails("[PRE]", "Coco|portrait_coco|a", "?|q|chỉ một"), "File hội thoại: câu hỏi chỉ có một lựa chọn báo lỗi");
        check(parseFails("[PRE]", "Coco|portrait_coco|a", "?|q1|A", "?|q2|B"), "File hội thoại: hai mã câu hỏi khác nhau trên một dòng thoại báo lỗi");
        check(parseFails("[PRE]", "Coco|portrait_coco|a", "?|q1|A|bravery=1", "?|q1|B"), "File hội thoại: hiệu ứng không biết báo lỗi");
        check(parseFails("[PRE]", "Coco|portrait_coco|a", "?|q1|A|courage=nhiều", "?|q1|B"), "File hội thoại: courage không phải số báo lỗi");
        check(parseFails("[PRE]", "Coco|portrait_coco"), "File hội thoại: thiếu lời thoại báo lỗi");
        check(parseFails("[PRE]", "[PRE]"), "File hội thoại: trùng tên đoạn báo lỗi");
    }

    private static void storyProgress() throws Exception {
        StoryProgress sp = new StoryProgress();
        sp.answer("stage3_mimi", "FORGIVE", 2);
        sp.answer("stage3_mimi", "COLD", 0);
        check(sp.getCourage() == 0 && sp.getChoice("stage3_mimi").equals("COLD"), "Trả lời lại câu hỏi: thay kết quả và hoàn điểm dũng cảm cũ, không cộng dồn");
        sp.answer("stage3_mimi", "FORGIVE", 2);
        sp.answer(StoryProgress.FINAL_CHOICE_ID, "FORGIVE", 0);
        check(sp.computeEnding() == EndingType.FORGIVE, "Kết thúc: chọn Tha thứ và đủ dũng cảm -> A Tha thứ");
        sp.answer("stage3_mimi", "COLD", 0);
        check(sp.computeEnding() == EndingType.LEAVE, "Kết thúc: chọn Tha thứ nhưng thiếu dũng cảm -> B Ra đi");
        sp.answer(StoryProgress.FINAL_CHOICE_ID, "LEAVE", 0);
        check(sp.computeEnding() == EndingType.LEAVE, "Kết thúc: chọn Ra đi -> B Ra đi");
        sp.answer("stage3_mimi", "FORGIVE", 2);
        sp.answer(StoryProgress.FINAL_CHOICE_ID, "REVENGE", 0);
        check(sp.computeEnding() == EndingType.REVENGE, "Kết thúc: chọn Trả thù dù đủ dũng cảm -> C Trả thù");
        check(new StoryProgress().computeEnding() == EndingType.LEAVE, "Kết thúc: chưa chọn gì -> B Ra đi");

        PlayerProfile pf = PlayerProfile.createDefault();
        pf.getStoryProgress().answer("stage3_mimi", "FORGIVE", 2);
        pf.getStoryProgress().markSeen("stage1_PRE");
        pf.getStoryProgress().unlockEnding(EndingType.REVENGE);
        Path file = Files.createTempDirectory("gachien-b8s").resolve("save.properties");
        SaveManager sm = new SaveManager(file);
        sm.save(pf);
        StoryProgress back = sm.load().getStoryProgress();
        back.answer("stage3_mimi", "FORGIVE", 2);                    // trả lời lại sau khi nạp phải hoàn điểm cũ
        check(back.getCourage() == 2 && back.hasSeen("stage1_PRE") && back.isEndingUnlocked(EndingType.REVENGE) && "FORGIVE".equals(back.getChoice("stage3_mimi")),
                "Lưu và nạp: điểm dũng cảm, lựa chọn, thoại đã xem, kết thúc đã mở được giữ nguyên");
    }

    private static void dialogueFlow() throws Exception {
        PlayerProfile prof = cleared(4);
        Path tmp = Files.createTempDirectory("gachien-b8d").resolve("save.properties");
        SaveManager sm = new SaveManager(tmp);
        GM.init(prof, sm);
        step(10);

        // ĐẦU MÀN (PRE): chiếu lần đầu, lần sau vào thẳng ván
        GM.startStory(1);
        step(2);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Vào màn 1 lần đầu: chiếu hội thoại đầu màn");
        step(40);
        snap("64_dialogue_narration");
        press(KeyEvent.VK_ENTER);
        step(60);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        step(60);
        snap("65_dialogue_master");
        press(KeyEvent.VK_ESCAPE);
        step(2);
        check(GM.getCurrentId() == ScreenId.PLAY && prof.getStoryProgress().hasSeen("stage1_PRE"), "Esc bỏ qua hội thoại: vào ván và ghi đã xem");
        GM.startStory(1);
        step(2);
        check(GM.getCurrentId() == ScreenId.PLAY, "Vào lại màn 1: hội thoại đã xem nên vào thẳng ván");
        GM.requestChange(ScreenId.MENU, null);
        step(3);

        // GIỮA MÀN 3 (MID): overlay lúc boss xuất hiện, có câu hỏi không bỏ qua được
        GM.startSession(SessionConfig.story(prof, 3));
        step(3);
        GM.getSession().getPlayer().activateShield(1_000_000);
        ((StoryRunner) GM.getSession().getRunner()).devSkipToBoss();
        int guard = 0;
        while (!GM.hasOverlay() && guard++ < 1500) { GM.getSession().getPlayer().activateShield(1_000_000); step(1); }
        check(GM.hasOverlay() && GM.getCurrentId() == ScreenId.PLAY, "Màn 3: hội thoại giữa màn hiện như overlay khi boss xuất hiện");
        step(60);
        snap("66_dialogue_mid");
        press(KeyEvent.VK_ENTER);                                   // hiện hết lời Mimi
        press(KeyEvent.VK_ENTER);                                   // sang dòng Coco có câu hỏi
        step(80);                                                   // gõ hết chữ
        snap("67_dialogue_choice");
        press(KeyEvent.VK_ESCAPE);
        check(GM.hasOverlay(), "Câu hỏi lựa chọn: Esc không bỏ qua được");
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_UP);
        press(KeyEvent.VK_ENTER);                                   // lựa chọn đầu: Tha thứ (courage +2)
        step(2);
        check(!GM.hasOverlay() && prof.getStoryProgress().getCourage() == 2 && "FORGIVE".equals(prof.getStoryProgress().getChoice("stage3_mimi"))
                && prof.getStoryProgress().hasSeen("stage3_MID"), "Chọn Tha thứ: +2 Lòng Dũng Cảm, kết quả ghi lại, đóng hội thoại");
        check(GM.getSession().getRunner().getState() == RunnerState.BOSS_WARNING || GM.getSession().getRunner().getState() == RunnerState.BOSS_FIGHT, "Sau hội thoại giữa màn: ván tiếp tục");
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        GM.startSession(SessionConfig.story(prof, 3));
        step(3);
        ((StoryRunner) GM.getSession().getRunner()).devSkipToBoss();
        for (int i = 0; i < 400; i++) { GM.getSession().getPlayer().activateShield(1_000_000); step(1); }
        check(!GM.hasOverlay(), "Vào lại màn 3: hội thoại giữa màn không chiếu lần hai");
        GM.requestChange(ScreenId.MENU, null);
        step(3);
    }

    private static StageResult stageResult(int stageId) {
        GameSession s = new GameSession(SessionConfig.story(GM.getProfile(), stageId), new Random(1), false);
        return s.buildResult(true);
    }

    private static void ending() throws Exception {
        PlayerProfile prof = cleared(4);
        prof.getStoryProgress().answer("stage3_mimi", "FORGIVE", 2);
        Path tmp = Files.createTempDirectory("gachien-b8e").resolve("save.properties");
        SaveManager sm = new SaveManager(tmp);
        GM.init(prof, sm);
        step(10);

        // chiếu POST màn 5 (tới câu hỏi cuối): chọn Tha thứ
        GM.showVictory(stageResult(5));
        step(2);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Thắng màn 5: chiếu hội thoại cuối màn");
        step(60);
        press(KeyEvent.VK_ENTER);                                   // lời Thiên Ưng hiện hết
        press(KeyEvent.VK_ENTER);                                   // sang dòng Coco có câu hỏi
        step(100);
        snap("68_final_choice");
        press(KeyEvent.VK_ENTER);                                   // Tha thứ
        step(2);
        check(GM.getCurrentId() == ScreenId.ENDING && prof.getStoryProgress().isEndingUnlocked(EndingType.FORGIVE), "Chọn Tha thứ (đủ dũng cảm): vào màn Kết thúc A, đã mở khóa");
        step(80);
        snap("69_ending_page");
        press(KeyEvent.VK_ENTER);
        step(60);
        press(KeyEvent.VK_ESCAPE);                                  // nhảy tới tấm biển
        step(70);
        snap("70_ending_forgive");
        press(KeyEvent.VK_ENTER);
        step(2);
        check(GM.getCurrentId() == ScreenId.RESULT, "Đóng màn Kết thúc: sang màn Kết quả");

        // chơi lại màn 5: câu hỏi cuối hiện lại để đổi kết thúc
        GM.showVictory(stageResult(5));
        step(2);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Thắng lại màn 5: câu hỏi cuối hiện lại để đổi kết thúc");
        step(60);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        step(100);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);                                   // Trả thù
        step(2);
        check(GM.getCurrentId() == ScreenId.ENDING && prof.getStoryProgress().isEndingUnlocked(EndingType.REVENGE), "Chọn Trả thù: vào kết thúc C, mở khóa thêm một kết thúc");
        step(30);
        press(KeyEvent.VK_ESCAPE);
        step(70);
        snap("71_ending_revenge");
        press(KeyEvent.VK_ENTER);
        step(2);
        check(GM.getCurrentId() == ScreenId.RESULT, "Kết thúc C xong: sang màn Kết quả");

        // thắng màn khác: hội thoại cuối màn chiếu một lần rồi thôi
        GM.showVictory(stageResult(2));
        step(2);
        check(GM.getCurrentId() == ScreenId.DIALOGUE, "Thắng màn 2 lần đầu: chiếu hội thoại cuối màn");
        press(KeyEvent.VK_ESCAPE);
        step(2);
        check(GM.getCurrentId() == ScreenId.RESULT && prof.getStoryProgress().hasSeen("stage2_POST"), "Bỏ qua hội thoại cuối màn: sang Kết quả và ghi đã xem");
        GM.showVictory(stageResult(2));
        step(2);
        check(GM.getCurrentId() == ScreenId.RESULT, "Thắng lại màn 2: không chiếu lại hội thoại cuối màn");
        GM.showVictory(new GameSession(SessionConfig.endless(prof), new Random(1), false).buildResult(true));
        step(2);
        check(GM.getCurrentId() == ScreenId.RESULT, "Ván Vô Tận: không có hội thoại, tới thẳng Kết quả");
    }

    private static void howToPlay() throws Exception {
        PlayerProfile prof = cleared(2);
        Path tmp = Files.createTempDirectory("gachien-b8h").resolve("save.properties");
        GM.init(prof, new SaveManager(tmp));
        step(20);
        for (int i = 0; i < 5; i++) press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.HOW_TO_PLAY, "Menu: nút HƯỚNG DẪN mở màn hướng dẫn");
        for (int i = 0; i < HowToPlayScreen.TABS.length; i++) {
            step(10);
            snap("7" + (2 + i) + "_how_to_play_" + (i + 1));
            check(((HowToPlayScreen) GM.getCurrentScreen()).getPage() == i, "Hướng dẫn: trang " + (i + 1) + " (" + HowToPlayScreen.TABS[i] + ")");
            press(KeyEvent.VK_RIGHT);
        }
        check(((HowToPlayScreen) GM.getCurrentScreen()).getPage() == 0, "Hướng dẫn: hết trang cuối thì quay lại trang đầu");
        press(KeyEvent.VK_LEFT);
        check(((HowToPlayScreen) GM.getCurrentScreen()).getPage() == HowToPlayScreen.TABS.length - 1, "Hướng dẫn: ← ở trang đầu nhảy sang trang cuối");
        press(KeyEvent.VK_ESCAPE);
        step(2);
        check(GM.getCurrentId() == ScreenId.MENU, "Hướng dẫn: Esc về Menu");
    }


    // ===== ÂM THANH =====

    private static void audio() throws Exception {
        AudioManager au = AudioManager.get();
        int rows = 0;
        for (var r : animation.DataLoader.readCsv(animation.GameConfig.DATA_DIR + "/audio.csv")) if (!r.get("id").isBlank()) rows++;
        int loaded = au.load();
        check(loaded == rows && au.getWarnings().isEmpty(), "Âm thanh: nạp đủ " + rows + " âm trong audio.csv, không cảnh báo");
        boolean silent = false, badLen = false;
        for (String id : au.ids()) {
            if (au.peakOf(id) < 2000) silent = true;
            boolean music = id.startsWith("music_");
            int len = au.lengthOf(id);
            if (music ? len < AudioManager.RATE * 8 : (len < AudioManager.RATE / 50 || len > AudioManager.RATE * 4)) badLen = true;
        }
        check(!silent, "Âm thanh: không file nào im lặng");
        check(!badLen, "Âm thanh: nhạc dài từ 8 giây, hiệu ứng từ 20 ms tới 4 giây");
        // mọi âm mà giao diện gọi đều có trong audio.csv
        String[] used = {"shoot_normal", "shoot_bomb", "shoot_rocket", "shoot_lemon", "enemy_die", "boss_die", "boss_phase", "boss_warning", "coin", "heal", "powerup", "shield", "star",
                "player_hit", "player_die", "level_up", "dash", "thunder", "win", "lose", "ui_move", "ui_click", "ui_buy", "ui_deny", "dialogue", "ending_chime",
                "music_menu", "music_battle", "music_boss", "music_shop", "music_ending"};
        boolean allThere = true;
        for (String u : used) if (!au.has(u)) { allThere = false; System.out.println("      thiếu âm: " + u); }
        check(allThere, "Âm thanh: mọi id mà giao diện gọi đều có trong audio.csv");

        au.resetStats();
        au.play("không_có_âm_này");
        au.play("coin");
        au.play("coin");
        check(au.getPlayCount("coin") == 1 && au.getPlayCount("không_có_âm_này") == 0, "Phát âm: id lạ bỏ qua không lỗi; phát dồn cùng một frame chỉ tính một lần");
        au.tick(); au.tick(); au.tick();
        au.play("coin");
        check(au.getPlayCount("coin") == 2, "Phát âm: sang frame sau phát lại được");

        // âm lượng theo hồ sơ
        PlayerProfile prof = cleared(2);
        prof.getSettings().setMusicVolume(40);
        prof.getSettings().setSfxVolume(55);
        GM.init(prof, new SaveManager(Files.createTempDirectory("gachien-b8a").resolve("save.properties")));
        step(5);
        check(au.getMusicVolume() == 40 && au.getSfxVolume() == 55, "Nạp hồ sơ: âm lượng nhạc và hiệu ứng theo Tùy chọn");
        check("music_menu".equals(au.getCurrentMusic()), "Menu: phát nhạc menu");
        int moves = au.getPlayCount("ui_move"), clicks = au.getPlayCount("ui_click");
        press(KeyEvent.VK_DOWN);
        check(au.getPlayCount("ui_move") == moves + 1, "Menu: đổi nút có tiếng ui_move");
        press(KeyEvent.VK_UP);
        press(KeyEvent.VK_ENTER);
        check(au.getPlayCount("ui_click") == clicks + 1 && GM.getCurrentId() == ScreenId.STORY_SELECT && "music_menu".equals(au.getCurrentMusic()), "Bấm nút: tiếng ui_click, nhạc menu giữ nguyên khi sang màn chọn màn");
        press(KeyEvent.VK_ESCAPE);
        step(2);

        // Tùy chọn: thanh âm lượng
        for (int i = 0; i < 4; i++) press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        check(GM.getCurrentId() == ScreenId.OPTIONS, "Menu: mở Tùy chọn để thử âm lượng");
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_RIGHT);
        check(au.getMusicVolume() == prof.getSettings().getMusicVolume() && au.getMusicVolume() == 45, "Tùy chọn: kéo thanh nhạc nền áp dụng ngay vào âm thanh (40 -> 45)");
        press(KeyEvent.VK_ESCAPE);
        step(2);

        // Cửa hàng: nhạc, mua, không đủ xu
        prof.setProgress(6, 0, 1000);
        GM.requestChange(ScreenId.SHOP, null);
        step(3);
        check("music_shop".equals(au.getCurrentMusic()), "Cửa hàng: phát nhạc cửa hàng");
        int buys = au.getPlayCount("ui_buy"), denies = au.getPlayCount("ui_deny");
        for (int i = 0; i < 3; i++) step(3);
        press(KeyEvent.VK_DOWN);                                    // Trứng Nổ (400 xu)
        press(KeyEvent.VK_ENTER);
        check(au.getPlayCount("ui_buy") == buys + 1, "Cửa hàng: mua thành công có tiếng ui_buy");
        prof.setProgress(6, 0, 0);
        press(KeyEvent.VK_DOWN);                                    // Lông Vũ (900 xu) khi hết xu
        press(KeyEvent.VK_ENTER);
        check(au.getPlayCount("ui_deny") == denies + 1, "Cửa hàng: không đủ xu có tiếng ui_deny");
        GM.requestChange(ScreenId.MENU, null);
        step(3);

        // Trong ván: nhạc wave, tiếng bắn, nhặt đồ, trúng đòn, lên cấp, Tạm dừng, boss
        prof.setProgress(6, 0, 0);
        GM.startSession(SessionConfig.story(prof, 1));
        step(3);
        GameSession s = GM.getSession();
        s.getPlayer().activateShield(1_000_000);
        check("music_battle".equals(au.getCurrentMusic()), "Vào ván: phát nhạc chiến đấu");
        step(120);
        check(au.getPlayCount("shoot_normal") > 0, "Trong ván: bắn Hạt Ngô có tiếng shoot_normal");
        int coins = au.getPlayCount("coin");
        s.spawnItems(List.of(ItemFactory.create(ItemType.COIN, s.getPlayer().getCenterX(), s.getPlayer().getCenterY())));
        step(5);
        check(au.getPlayCount("coin") > coins, "Nhặt xu: có tiếng coin");
        int heals = au.getPlayCount("heal");
        s.spawnItems(List.of(ItemFactory.create(ItemType.PADDY, s.getPlayer().getCenterX(), s.getPlayer().getCenterY())));
        step(5);
        check(au.getPlayCount("heal") > heals, "Nhặt Hạt Thóc: có tiếng heal");
        int lv = au.getPlayCount("level_up");
        s.getPlayer().gainExp(100_000);
        step(3);
        check(au.getPlayCount("level_up") > lv, "Lên cấp: có tiếng level_up");
        int kills = au.getPlayCount("enemy_die");
        for (int i = 0; i < 600 && au.getPlayCount("enemy_die") == kills; i++) {
            for (Enemy e : new ArrayList<>(s.getEnemies())) if (e.isAlive() && e.isVisible()) { e.takeDamage(99999); if (e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0); }
            step(1);
        }
        check(au.getPlayCount("enemy_die") > kills, "Hạ quái: có tiếng enemy_die");
        press(KeyEvent.VK_ESCAPE);
        check(GM.hasOverlay() && au.isDucked(), "Tạm dừng: nhạc nền nhỏ lại");
        press(KeyEvent.VK_ESCAPE);
        check(!GM.hasOverlay() && !au.isDucked(), "Hết tạm dừng: nhạc nền trở lại bình thường");
        ((StoryRunner) GM.getSession().getRunner()).devSkipToBoss();
        for (int i = 0; i < 1200 && !"music_boss".equals(au.getCurrentMusic()); i++) { GM.getSession().getPlayer().activateShield(1_000_000); step(1); }
        check("music_boss".equals(au.getCurrentMusic()) && au.getPlayCount("boss_warning") > 0, "Boss xuất hiện: còi báo và đổi sang nhạc boss");
        int hits = au.getPlayCount("player_hit");
        GM.getSession().getEvents().publish(EventType.PLAYER_DAMAGED, GM.getSession().getPlayer(), 1);
        step(2);
        check(au.getPlayCount("player_hit") > hits, "Trúng đòn: có tiếng player_hit");
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        GM.startSession(SessionConfig.story(prof, 1));                // ván mới không có khiên: để hết máu thật
        step(3);
        GM.getSession().getPlayer().takeDamage(99999);
        step(130);
        check(GM.getCurrentId() == ScreenId.GAME_OVER && au.getCurrentMusic() == null && au.getPlayCount("lose") > 0 && au.getPlayCount("player_die") > 0,
                "Hết máu: tiếng player_die, Game Over dừng nhạc và phát nhạc hiệu thua");

        // Kết quả, hội thoại, kết thúc
        int wins = au.getPlayCount("win");
        GM.showVictory(stageResult(1));
        step(3);
        press(KeyEvent.VK_ESCAPE);
        step(3);
        check(GM.getCurrentId() == ScreenId.RESULT && au.getPlayCount("win") > wins && au.getCurrentMusic() == null, "Thắng màn: màn Kết quả phát nhạc hiệu thắng, nhạc nền dừng");
        prof.getStoryProgress().answer("stage3_mimi", "FORGIVE", 2);
        GM.showVictory(stageResult(5));
        step(3);
        check("music_menu".equals(au.getCurrentMusic()), "Hội thoại toàn màn hình: phát nhạc menu");
        int chimes = au.getPlayCount("ending_chime");
        step(60);
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ENTER);
        step(100);
        press(KeyEvent.VK_ENTER);
        step(3);
        check(GM.getCurrentId() == ScreenId.ENDING && "music_ending".equals(au.getCurrentMusic()), "Màn Kết thúc: phát nhạc kết thúc");
        step(30);
        press(KeyEvent.VK_ESCAPE);
        check(au.getPlayCount("ending_chime") > chimes, "Màn Kết thúc: tấm biển có tiếng chuông");

        // file hỏng hoặc thiếu: báo cảnh báo, game vẫn chạy
        Path res = Files.createTempDirectory("gachien-b8res");
        Files.createDirectories(res.resolve("data"));
        Files.createDirectories(res.resolve("audio/sfx"));
        Files.copy(animation.GameConfig.resPath("audio/sfx/coin.wav"), res.resolve("audio/sfx/coin.wav"));
        byte[] fake = new byte[200];
        Files.write(res.resolve("audio/sfx/hong.wav"), fake);
        Files.writeString(res.resolve("data/audio.csv"), "id,category,file,gain,note\ncoin,SFX,sfx/coin.wav,1,tốt\nthieu,SFX,sfx/thieu.wav,1,không có file\nhong,SFX,sfx/hong.wav,1,sai định dạng\n", java.nio.charset.StandardCharsets.UTF_8);
        String old = System.getProperty("gachien.res");
        System.setProperty("gachien.res", res.toString());
        int n = au.load();
        check(n == 1 && au.getWarnings().size() == 2 && au.has("coin") && !au.has("thieu") && !au.has("hong"), "File âm thanh thiếu hoặc sai định dạng: bỏ qua kèm cảnh báo, âm tốt vẫn nạp");
        au.play("thieu");
        au.playMusic("không_có");
        check(au.getCurrentMusic() == null, "Phát âm hoặc nhạc không có: không lỗi");
        if (old == null) System.clearProperty("gachien.res"); else System.setProperty("gachien.res", old);
        check(au.load() == rows, "Nạp lại với thư mục res thật: đủ âm thanh");
    }


    private static double rms(short[] a, int from, int to) {
        double sum = 0;
        for (int i = from; i < to; i++) sum += (double) a[i] * a[i];
        return Math.sqrt(sum / Math.max(1, to - from));
    }

    /** Kiểm tra bộ trộn bằng mẫu thật, không cần loa: âm lượng, fade, lặp nhạc, đổi nhạc, giảm nhạc khi Tạm dừng. */
    private static void mixer() {
        AudioManager au = AudioManager.get();
        int C = AudioManager.chunkSize();
        au.load();
        au.setVirtual(true);
        au.setVolumes(100, 100);
        au.resetStats();
        au.play("coin");
        short[] a = au.mixForTest(20);
        check(rms(a, 0, C * 4) > 500 && au.voiceCount() == 0, "Bộ trộn: hiệu ứng ra mẫu thật rồi tự kết thúc");
        au.setVolumes(100, 0);
        au.tick(); au.tick(); au.tick();
        au.play("coin");
        check(rms(au.mixForTest(10), 0, C * 10) == 0, "Bộ trộn: âm lượng hiệu ứng 0 thì im lặng");
        au.setVolumes(100, 100);

        au.playMusic("music_menu");
        short[] m = au.mixForTest(60);
        double early = rms(m, 0, C), late = rms(m, C * 45, C * 60);
        check(early < late * 0.5 && late > 300, "Bộ trộn: nhạc vào nhỏ dần lên (fade-in)");
        int musicChunks = au.lengthOf("music_menu") / C + 20;
        short[] loop = au.mixForTest(musicChunks);
        check(rms(loop, C * (musicChunks - 10), C * musicChunks) > 300, "Bộ trộn: nhạc hết bài thì lặp lại, không im lặng");
        double normal = rms(au.mixForTest(30), 0, C * 30);
        au.setDucked(true);
        double ducked = rms(au.mixForTest(30), 0, C * 30);
        au.setDucked(false);
        check(ducked < normal * 0.5 && ducked > 0, "Bộ trộn: Tạm dừng làm nhạc nền nhỏ đi");
        au.setVolumes(0, 100);
        check(rms(au.mixForTest(10), 0, C * 10) == 0, "Bộ trộn: âm lượng nhạc 0 thì im lặng");
        au.setVolumes(100, 100);
        au.playMusic("music_boss");
        short[] sw = au.mixForTest(60);
        check(au.voiceCount() == 1 && "music_boss".equals(au.getCurrentMusic()) && rms(sw, C * 45, C * 60) > 300, "Bộ trộn: đổi nhạc thì bài cũ tắt dần, chỉ còn bài mới");
        au.stopMusic();
        au.mixForTest(60);
        check(au.voiceCount() == 0 && au.getCurrentMusic() == null, "Bộ trộn: dừng nhạc thì tắt dần rồi hết âm");
        for (int i = 0; i < 40; i++) { au.tick(); au.tick(); au.tick(); au.play("coin"); au.play("enemy_die"); au.play("shoot_normal"); au.tick(); au.tick(); au.tick(); }
        check(au.voiceCount() <= 24, "Bộ trộn: giới hạn số hiệu ứng phát cùng lúc");
        au.setVirtual(false);
        au.resetStats();
    }


    // ===== HIỆU ỨNG =====

    private static void effects() throws Exception {
        PlayerProfile prof = cleared(2);
        GM.init(prof, new SaveManager(Files.createTempDirectory("gachien-b8f").resolve("save.properties")));
        step(5);
        GM.startSession(SessionConfig.story(prof, 1));
        step(3);
        GameSession s = GM.getSession();
        s.getPlayer().activateShield(1_000_000);
        step(100);
        s.getEffects().clear();
        s.getPlayer().gainExp(100_000);
        step(14);
        check(s.getEffects().size() > 0, "Lên cấp: có hiệu ứng vòng sáng LevelUpBurst");
        snap("76_level_up_burst");
        step(70);

        // chuỗi nổ: số vụ nổ sinh ra đúng, tự kết thúc
        animation.fx.BurstEffect b = new animation.fx.BurstEffect(500, 200, 90f, 9);
        int frames = 0;
        while (!b.isFinished() && frames < 400) { b.update(); frames++; }
        check(b.getSpawned() == 9 && b.isFinished() && frames < 120, "BurstEffect: sinh đủ 9 vụ nổ rồi tự kết thúc (" + frames + " frame)");

        // hạ boss: chuỗi nổ + rung + chớp
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        GM.startSession(SessionConfig.story(prof, 1));
        step(3);
        s = GM.getSession();
        s.getPlayer().activateShield(1_000_000);
        s.getPlayer().setWeapon(null);
        ((StoryRunner) s.getRunner()).devSkipToBoss();
        for (int i = 0; i < 2500 && s.getRunner().getState() != RunnerState.BOSS_FIGHT; i++) { s.getPlayer().activateShield(1_000_000); step(1); }
        step(200);
        s.getEffects().clear();
        BossEncounter enc = s.getEncounter();
        for (Enemy e : new ArrayList<>(enc.getMembers())) if (e.isAlive()) { e.takeDamage(99999); if (e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0); }
        step(24);
        snap("77_boss_burst");
        check(s.getEffects().size() >= 3, "Hạ boss: chuỗi nổ, chớp và rung màn hình cùng chạy (" + s.getEffects().size() + " hiệu ứng)");

        // người chơi hết máu: nổ tại chỗ
        GM.requestChange(ScreenId.MENU, null);
        step(3);
        GM.startSession(SessionConfig.story(prof, 1));
        step(60);
        s = GM.getSession();
        s.getEffects().clear();
        s.getPlayer().takeDamage(99999);
        step(25);
        check(s.getEffects().size() >= 2, "Hết máu: Coco nổ tung (nổ liên tiếp và rung màn hình)");
        snap("78_death_burst");
    }

    // ===== CHẠY =====

    static void run() throws Exception {
        endless();
        endlessScreens();
        dialogueData();
        storyProgress();
        dialogueFlow();
        ending();
        howToPlay();
        audio();
        mixer();
        effects();
    }
}
