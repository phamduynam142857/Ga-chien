package userinterface;

import animation.AssetLoader;
import animation.AudioManager;
import animation.BackgroundDef;
import animation.LoadingTask;
import animation.SpriteCatalog;
import animation.fx.FadeTransition;
import gameobject.data.DialogueScript;
import gameobject.data.GameData;
import gameobject.manager.GameSession;
import gameobject.manager.RewardSystem;
import gameobject.manager.SessionConfig;
import gameobject.manager.StageResult;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.type.EndingType;
import gameobject.type.GameMode;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import userinterface.screen.BossSelectScreen;
import userinterface.screen.DialogueRequest;
import userinterface.screen.DialogueScreen;
import userinterface.screen.EndingRequest;
import userinterface.screen.EndingScreen;
import userinterface.screen.EndlessLobbyScreen;
import userinterface.screen.GameOverScreen;
import userinterface.screen.HowToPlayScreen;
import userinterface.screen.LoadingScreen;
import userinterface.screen.OptionsScreen;
import userinterface.screen.ShopScreen;
import userinterface.screen.SkillTreeScreen;
import userinterface.screen.MenuScreen;
import userinterface.screen.PauseScreen;
import userinterface.screen.PlayScreen;
import userinterface.screen.ResultScreen;
import userinterface.screen.StorySelectScreen;

/**
 * Bộ điều phối giao diện (Singleton + State). GamePanel chỉ chạy vòng lặp và chuyển phím/chuột vào đây,
 * không biết đang ở giao diện nào.
 *
 * Đổi giao diện: giao diện gọi requestChange(); việc đổi thực hiện ở CUỐI frame (onExit cũ, onEnter mới,
 * xóa phím/chuột, mờ dần) để cú bấm cũ không rơi trúng nút ở giao diện mới.
 * Overlay: pushOverlay/popOverlay; khi có overlay chỉ overlay trên cùng được cập nhật.
 */
public class GameManager implements Scene {

    private static final GameManager INSTANCE = new GameManager();

    private final Map<ScreenId, Screen> screens = new EnumMap<>(ScreenId.class);
    private final Deque<Screen> overlays = new ArrayDeque<>();
    private Screen current;
    private ScreenId currentId;
    private ScreenId pendingId;
    private Object pendingParams;
    private InputManager input = new InputManager();
    private PlayerProfile profile;
    private SaveManager saveManager;
    private SessionConfig lastConfig;
    private GameSession session;
    private FadeTransition fade;
    private double fps = 0;
    private String saveWarning = null;
    private String notice = null;
    private int noticeFrames = 0;
    private boolean quitRequested = false;
    private PlayerProfile pendingProfile;
    private SaveManager pendingSave;

    private GameManager() { }

    public static GameManager getInstance() { return INSTANCE; }

    /**
     * Bắt đầu bằng màn Loading: nạp dữ liệu CSV, danh mục sprite, kiểm tra tham chiếu, nạp ảnh theo 4 phần, nạp nền
     * và hồ sơ, mỗi bước một frame. Nạp xong (và đã hiển thị đủ lâu) thì vào Menu. Lỗi thì màn Loading hiện thông báo.
     */
    public void startLoading() {
        screens.clear();
        overlays.clear();
        pendingId = null;
        LoadingTask task = new LoadingTask()
                .add("Đọc luật và dữ liệu game", () -> GameData.get().load())
                .add("Đọc danh mục sprite", SpriteCatalog::loadAll)
                .add("Kiểm tra dữ liệu", () -> {
                    List<String> errors = GameData.get().validate();
                    if (!errors.isEmpty()) throw new IllegalStateException(String.join("; ", errors));
                });
        for (int i = 0; i < 4; i++) {
            final int part = i;
            task.add("Nạp hình ảnh (" + (i + 1) + "/4)", () -> AssetLoader.preloadPart(part, 4));
        }
        task.add("Nạp hình nền", () -> { for (BackgroundDef d : BackgroundDef.all()) AssetLoader.loadImage(d.file()); })
            .add("Nạp âm thanh", () -> AudioManager.get().load())
            .add("Nạp hồ sơ người chơi", () -> {
                SaveManager sm = new SaveManager();
                pendingProfile = sm.load();
                pendingSave = sm;
            });
        current = new LoadingScreen();
        currentId = ScreenId.LOADING;
        current.onEnter(task);
    }

    /** Màn Loading gọi khi xong: nhận hồ sơ đã nạp và vào Menu. */
    public void finishLoading() {
        this.profile = pendingProfile;
        this.saveManager = pendingSave;
        this.saveWarning = saveManager.getLastWarning();
        applyAudioSettings();
        requestChange(ScreenId.MENU, null);
    }

    /** Khởi tạo thẳng với hồ sơ và bộ lưu (bỏ qua Loading, dùng khi kiểm thử), rồi vào Menu. */
    public void init(PlayerProfile profile, SaveManager saveManager) {
        this.profile = profile;
        this.saveManager = saveManager;
        this.saveWarning = saveManager.getLastWarning();
        applyAudioSettings();
        screens.clear();
        overlays.clear();
        pendingId = null;
        current = null;
        enter(ScreenId.MENU, null);
    }

    // ===== ĐỔI GIAO DIỆN =====

    /** Yêu cầu chuyển giao diện; thực hiện ở cuối frame hiện tại. */
    public void requestChange(ScreenId id, Object params) {
        this.pendingId = id;
        this.pendingParams = params;
    }

    /** Bắt đầu một ván mới (nhớ cấu hình để Chơi lại). */
    public void startSession(SessionConfig config) {
        this.lastConfig = config;
        requestChange(ScreenId.PLAY, config);
    }

    public void pushOverlay(ScreenId id) { pushOverlay(id, null); }

    public void pushOverlay(ScreenId id, Object params) {
        Screen s = screenFor(id);
        overlays.push(s);
        s.onEnter(params);
        input.clear();
    }

    // ===== LUỒNG CỐT TRUYỆN (hội thoại và kết thúc) =====

    /** Vào một màn Cốt truyện: chiếu đoạn hội thoại đầu màn (PRE) nếu có và chưa xem, rồi bắt đầu ván. */
    public void startStory(int stageId) {
        DialogueScript sc = GameData.get().dialogue(stageId);
        String key = "stage" + stageId + "_PRE";
        Runnable go = () -> startSession(SessionConfig.story(profile, stageId));
        if (sc != null && sc.has("PRE") && !profile.getStoryProgress().hasSeen(key)) {
            requestChange(ScreenId.DIALOGUE, new DialogueRequest(sc, "PRE", key, GameData.get().stage(stageId).background(), false, go));
        } else {
            go.run();
        }
    }

    /**
     * Sau khi thắng ván: màn Cốt truyện chiếu đoạn cuối (POST) rồi tới Kết quả; đoạn POST chỉ chiếu lần đầu,
     * riêng màn cuối chiếu lại mỗi lần thắng nếu có câu hỏi để đổi kết thúc, và sau đó chiếu màn Kết thúc.
     */
    public void showVictory(StageResult r) {
        Runnable toResult = () -> requestChange(ScreenId.RESULT, r);
        if (r.mode != GameMode.STORY) { toResult.run(); return; }
        DialogueScript sc = GameData.get().dialogue(r.stageId);
        boolean last = r.stageId >= GameData.get().stages().size();
        String key = "stage" + r.stageId + "_POST";
        boolean hasQuestion = sc != null && sc.section("POST").stream().anyMatch(l -> l.hasChoices());
        boolean show = sc != null && sc.has("POST") && (!profile.getStoryProgress().hasSeen(key) || (last && hasQuestion));
        Runnable after = last && GameData.get().endingScript() != null ? () -> showEnding(toResult) : toResult;
        if (show) {
            requestChange(ScreenId.DIALOGUE, new DialogueRequest(sc, "POST", key, GameData.get().stage(r.stageId).background(), false, after));
        } else {
            toResult.run();
        }
    }

    /** Tính kết thúc theo lựa chọn, ghi đã mở khóa, lưu và chiếu EndingScreen. */
    public void showEnding(Runnable next) {
        EndingType e = profile.getStoryProgress().computeEnding();
        profile.getStoryProgress().unlockEnding(e);
        saveNow();
        requestChange(ScreenId.ENDING, new EndingRequest(e, next));
    }

    /**
     * Thoát ván đang chơi về Menu (từ Tạm dừng hoặc Cây kỹ năng): giữ xu và EXP đã nhặt, ghi kỷ lục Vô Tận, lưu hồ sơ.
     */
    public void quitSessionToMenu() {
        if (session != null) {
            session.getPlayer().saveTo(profile);
            if (session.getConfig().mode == GameMode.ENDLESS) RewardSystem.settle(session.buildResult(false), profile);
        }
        saveNow();
        requestChange(ScreenId.MENU, null);
    }

    /**
     * CHƠI LẠI TỪ ĐẦU: cất bản sao file lưu cũ (.old), tạo hồ sơ mới hoàn toàn (cấp 1, 0 xu, chưa thắng màn nào, chưa có
     * vũ khí, kỹ năng, kết thúc, kỷ lục), giữ Tùy chọn (độ khó, âm lượng), xóa các màn đã tạo và ván đang nhớ, lưu và về Menu.
     */
    public void resetGame() {
        if (saveManager != null) saveManager.backupToOld();
        PlayerProfile fresh = PlayerProfile.createDefault();
        if (profile != null) {
            java.util.Properties keep = new java.util.Properties();
            profile.getSettings().toProperties(keep, "");
            fresh.getSettings().fromProperties(keep, "");
        }
        profile = fresh;
        session = null;
        lastConfig = null;
        screens.clear();
        saveNow();
        setNotice("Đã xóa tiến trình, bắt đầu lại từ đầu");
        requestChange(ScreenId.MENU, null);
    }

    /** Thông báo ngắn hiện ở Menu khoảng 3 giây. */
    public void setNotice(String text) { notice = text; noticeFrames = 240; }

    /** Thông báo còn hiệu lực, hoặc null. */
    public String getNotice() { return noticeFrames > 0 ? notice : null; }

    public void popOverlay() {
        if (overlays.isEmpty()) return;
        overlays.pop().onExit();
        input.clear();
    }

    private void enter(ScreenId id, Object params) {
        while (!overlays.isEmpty()) overlays.pop().onExit();
        if (current != null) current.onExit();
        current = screenFor(id);
        currentId = id;
        input.clear();
        AudioManager.get().setDucked(false);
        playMusicFor(id);
        current.onEnter(params);
        fade = new FadeTransition(true, 14);
    }

    private Screen screenFor(ScreenId id) {
        Screen s = screens.get(id);
        if (s == null) {
            s = switch (id) {
                case MENU -> new MenuScreen();
                case STORY_SELECT -> new StorySelectScreen();
                case BOSS_SELECT -> new BossSelectScreen();
                case ENDLESS_LOBBY -> new EndlessLobbyScreen();
                case DIALOGUE -> new DialogueScreen();
                case ENDING -> new EndingScreen();
                case HOW_TO_PLAY -> new HowToPlayScreen();
                case PLAY -> new PlayScreen();
                case PAUSE -> new PauseScreen();
                case RESULT -> new ResultScreen();
                case GAME_OVER -> new GameOverScreen();
                case OPTIONS -> new OptionsScreen();
                case SKILL_TREE -> new SkillTreeScreen();
                case SHOP -> new ShopScreen();
                default -> throw new UnsupportedOperationException("Giao diện " + id + " chưa có (làm ở các bước sau)");
            };
            screens.put(id, s);
        }
        return s;
    }

    // ===== SCENE =====

    /** Âm lượng nhạc và hiệu ứng theo Tùy chọn của hồ sơ (gọi khi nạp hồ sơ và mỗi lần chỉnh thanh âm lượng). */
    public void applyAudioSettings() {
        if (profile == null) return;
        AudioManager.get().setVolumes(profile.getSettings().getMusicVolume(), profile.getSettings().getSfxVolume());
    }

    /** Nhạc nền theo giao diện: PLAY tự chọn nhạc wave/boss; Kết quả và Game Over dừng nhạc để nghe nhạc hiệu thắng/thua. */
    private void playMusicFor(ScreenId id) {
        AudioManager a = AudioManager.get();
        switch (id) {
            case MENU, OPTIONS, STORY_SELECT, BOSS_SELECT, ENDLESS_LOBBY, HOW_TO_PLAY, DIALOGUE -> a.playMusic("music_menu");
            case SHOP -> a.playMusic("music_shop");
            case ENDING -> a.playMusic("music_ending");
            case RESULT, GAME_OVER -> a.stopMusic();
            default -> { }
        }
    }

    @Override
    public void update(InputManager in) {
        AudioManager.get().tick();
        if (noticeFrames > 0) noticeFrames--;
        this.input = in;
        Screen top = overlays.peek();
        if (top != null) top.update(in); else current.update(in);
        if (fade != null) { fade.update(); if (fade.isFinished()) fade = null; }
        if (pendingId != null) {
            ScreenId id = pendingId;
            Object params = pendingParams;
            pendingId = null;
            pendingParams = null;
            enter(id, params);
        }
    }

    @Override
    public void render(Graphics2D g) {
        current.render(g);
        List<Screen> list = new ArrayList<>(overlays);      // từ trên xuống dưới
        for (int i = list.size() - 1; i >= 0; i--) list.get(i).render(g);
        if (fade != null) fade.render(g);
    }

    @Override
    public void setFps(double fps) { this.fps = fps; }

    /** Mất focus giữa ván thì tự tạm dừng. */
    @Override
    public void onFocusLost() {
        if (current instanceof PlayScreen && overlays.isEmpty()) pushOverlay(ScreenId.PAUSE);
    }

    // ===== HỒ SƠ =====

    /** Lưu hồ sơ ngay (sau khi xong ván, mua đồ, đổi tùy chọn, thoát). */
    public void saveNow() {
        if (saveManager != null && profile != null) {
            if (!saveManager.save(profile)) saveWarning = saveManager.getLastWarning();
        }
    }

    public void quit() {
        saveNow();
        AudioManager.get().shutdown();
        quitRequested = true;
    }

    public boolean isQuitRequested() { return quitRequested; }

    public PlayerProfile getProfile() { return profile; }
    public SessionConfig getLastConfig() { return lastConfig; }
    public GameSession getSession() { return session; }
    public void setSession(GameSession s) { this.session = s; }
    public double getFps() { return fps; }
    public String getSaveWarning() { return saveWarning; }
    public ScreenId getCurrentId() { return currentId; }
    public Screen getCurrentScreen() { return current; }
    public boolean hasOverlay() { return !overlays.isEmpty(); }
    public int overlayCount() { return overlays.size(); }
}
