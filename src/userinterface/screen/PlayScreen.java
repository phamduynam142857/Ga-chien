package userinterface.screen;

import animation.AudioManager;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.Player;
import gameobject.Weapon;
import gameobject.data.GameData;
import gameobject.data.StageDef;
import gameobject.manager.EndlessRunner;
import gameobject.manager.GameSession;
import gameobject.manager.RewardSystem;
import gameobject.manager.RunnerState;
import gameobject.manager.SessionConfig;
import gameobject.manager.StageResult;
import gameobject.manager.StageRunner;
import gameobject.profile.PlayerProfile;
import gameobject.type.EventType;
import gameobject.type.GameMode;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.BossHpBar;
import userinterface.widget.BossWarningBanner;
import userinterface.widget.HudRenderer;
import userinterface.widget.Theme;
import userinterface.widget.WaveTitleEffect;

/**
 * MÀN CHƠI: chạy một GameSession theo StageRunner và vẽ thế giới + HUD + dải cảnh báo boss + tên wave.
 * Điều khiển: WASD/mũi tên di chuyển, Shift lướt (cần học Lướt Nhanh), R chiêu cuối Quạ Sấm (mở sau khi thắng màn 2),
 * P hoặc Esc tạm dừng.
 * Hết ván (thắng, hoặc chết sau một lúc cho người chơi nhìn) thì ghi hồ sơ, chốt kết quả, lưu, rồi chuyển sang Kết quả / Game Over.
 *
 * Phím thử (chỉ khi chạy với -Dgachien.dev=true): 1-4 đổi vũ khí, U nâng cấp trong màn, L +100 EXP, K học kỹ năng kế tiếp,
 * J khiên, N Sâu Đỏ, H -10 máu, G thêm một quái, B bỏ qua tới boss, T mở khóa chiêu cuối.
 */
public class PlayScreen extends Screen {

    private static final boolean DEV = Boolean.getBoolean("gachien.dev");
    private static final int DEATH_DELAY = 90;
    private static final WeaponType[] KEY_WEAPONS = {
            WeaponType.POPCORN, WeaponType.BOMB_EGG, WeaponType.ROCKET_FEATHER, WeaponType.LEMON_LEAF};

    private final HudRenderer hud = new HudRenderer();
    private final WaveTitleEffect waveTitle = new WaveTitleEffect();
    private final BossWarningBanner banner = new BossWarningBanner();
    private GameSession session;
    private StageRunner runner;
    private ScrollingBackground bg;
    private ScrollingBackground clouds;          // lớp mây của Vô Tận (null ở chế độ khác)
    private StageDef stage;
    private RunnerState lastState;
    private int deathTimer;
    private boolean finishing;
    private String toast = "";
    private int toastTimer = 0;

    @Override
    public void onEnter(Object params) {
        SessionConfig cfg = (SessionConfig) params;
        session = new GameSession(cfg);
        manager.setSession(session);
        runner = session.getRunner();
        stage = cfg.mode == GameMode.STORY ? GameData.get().stage(cfg.stageId) : null;
        // Đấu Boss dùng hình nền của màn Cốt truyện tương ứng với boss
        StageDef bgStage = stage != null ? stage : cfg.mode == GameMode.BOSS ? GameData.get().stage(cfg.bossType.ordinal() + 1) : null;
        boolean endless = cfg.mode == GameMode.ENDLESS;
        bg = new ScrollingBackground(endless ? "endless_bg" : bgStage != null ? bgStage.background() : "stage_1");
        clouds = endless ? new ScrollingBackground("endless_clouds") : null;
        lastState = null;
        deathTimer = 0;
        finishing = false;
        toastTimer = 0;
        session.getEvents().subscribe(EventType.WAVE_STARTED, e -> waveTitle.start(waveTitleText(e.value()), false));
        subscribeSounds();
        AudioManager.get().playMusic("music_battle");
    }

    /** Âm thanh theo sự kiện trong ván (giao diện nghe EventBus, phần lõi không biết gì về âm thanh). */
    private void subscribeSounds() {
        AudioManager a = AudioManager.get();
        var ev = session.getEvents();
        ev.subscribe(EventType.ENEMY_KILLED, e -> { if (!(e.source() instanceof gameobject.boss.Boss)) a.play("enemy_die"); });
        ev.subscribe(EventType.BOSS_DEFEATED, e -> a.play("boss_die"));
        ev.subscribe(EventType.BOSS_PHASE_CHANGED, e -> a.play("boss_phase"));
        ev.subscribe(EventType.PLAYER_DAMAGED, e -> a.play("player_hit"));
        ev.subscribe(EventType.PLAYER_LEVEL_UP, e -> a.play("level_up"));
        ev.subscribe(EventType.PLAYER_SHOT, e -> {
            gameobject.type.WeaponType[] all = gameobject.type.WeaponType.values();
            a.play(switch (all[Math.max(0, Math.min(all.length - 1, e.value()))]) {
                case BOMB_EGG -> "shoot_bomb";
                case ROCKET_FEATHER -> "shoot_rocket";
                case LEMON_LEAF -> "shoot_lemon";
                default -> "shoot_normal";
            });
        });
        ev.subscribe(EventType.ITEM_COLLECTED, e -> {
            if (!(e.source() instanceof gameobject.item.Item it)) return;
            a.play(switch (it.getType()) {
                case COIN -> "coin";
                case PADDY -> "heal";
                case RED_WORM -> "powerup";
                case STRAW_SHIELD -> "shield";
                case STAR -> "star";
            });
        });
    }

    @Override
    public void update(InputManager in) {
        if (finishing) return;
        if (in.consumePressed(KeyEvent.VK_P) || in.consumePressed(KeyEvent.VK_ESCAPE)) {
            manager.pushOverlay(ScreenId.PAUSE);
            return;
        }
        if (toastTimer > 0) toastTimer--;
        Player p = session.getPlayer();

        if (session.isPlayerDead()) {
            session.update();
            if (deathTimer == 0) AudioManager.get().play("player_die");
            if (++deathTimer >= DEATH_DELAY) finish(false);
            return;
        }
        p.setMovement(in.getMoveX(), in.getMoveY());
        if (in.consumePressed(KeyEvent.VK_SHIFT)) {
            if (p.requestDash()) AudioManager.get().play("dash");
            else say("Chưa lướt được (chưa học Lướt Nhanh hoặc đang hồi)");
        }
        if (in.consumePressed(KeyEvent.VK_R)) useSpecial(p);
        if (DEV) devKeys(in, p);

        session.update();
        bg.update();
        if (clouds != null) clouds.update();
        waveTitle.update();
        banner.update();
        trackRunnerState();
        if (runner != null && runner.isWon()) finish(true);
    }

    /** Chữ tên wave; Vô Tận từ vòng 2 ghi thêm số vòng. */
    private String waveTitleText(int wave) {
        String t = "WAVE " + wave;
        if (runner instanceof EndlessRunner er && er.getCycle() > 1) t += "  VÒNG " + er.getCycle();
        return t;
    }

    private void useSpecial(Player p) {
        if (!p.hasSpecialSkill()) say("Chưa mở khóa Quạ Sấm (thắng màn 2 Cốt truyện)");
        else if (!p.useSpecialSkill()) say(p.getSpecialSkill().isActive() ? "" : "Quạ Sấm đang hồi");
        else AudioManager.get().play("thunder");
    }

    /** Khi runner đổi trạng thái: bật dải WARNING lúc tới boss. */
    private void trackRunnerState() {
        if (runner == null || runner.getState() == lastState) return;
        lastState = runner.getState();
        boolean bossPart = lastState == RunnerState.BOSS_WARNING || lastState == RunnerState.BOSS_FIGHT;
        if (bossPart) AudioManager.get().playMusic("music_boss");
        else if (lastState == RunnerState.WAVE_ACTIVE || lastState == RunnerState.INTRO) AudioManager.get().playMusic("music_battle");
        if (lastState == RunnerState.BOSS_WARNING) {
            AudioManager.get().play("boss_warning");
            banner.start(GameData.get().boss(runner.getBossType()).nameVi(),
                    GameData.get().rules().bossWarningSeconds() * GameConfig.FPS);
            showMidDialogue();
        }
    }

    /** Hội thoại giữa màn (đoạn MID, hiện ở màn 3) chiếu đè lên màn chơi lúc boss xuất hiện, chỉ lần đầu. */
    private void showMidDialogue() {
        if (stage == null) return;
        gameobject.data.DialogueScript sc = GameData.get().dialogue(stage.stageId());
        String key = "stage" + stage.stageId() + "_MID";
        if (sc == null || !sc.has("MID") || manager.getProfile().getStoryProgress().hasSeen(key)) return;
        manager.pushOverlay(ScreenId.DIALOGUE, new DialogueRequest(sc, "MID", key, null, true, null));
    }

    private void finish(boolean won) {
        finishing = true;
        PlayerProfile profile = manager.getProfile();
        StageResult r = session.buildResult(won);       // trước settle: cần biết đây có phải lần thắng đầu không
        session.getPlayer().saveTo(profile);            // thua vẫn giữ xu và EXP
        RewardSystem.settle(r, profile);
        manager.saveNow();
        if (won) manager.showVictory(r); else manager.requestChange(ScreenId.GAME_OVER, r);
    }

    // ===== PHÍM THỬ =====

    private void devKeys(InputManager in, Player player) {
        int[] codes = {KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4};
        for (int i = 0; i < codes.length; i++) {
            if (in.consumePressed(codes[i])) {
                player.setWeapon(Weapon.createPlayerWeapon(KEY_WEAPONS[i], 0));
                say("Đổi vũ khí: " + player.getWeapon().getName());
            }
        }
        if (in.consumePressed(KeyEvent.VK_U)) say(player.upgradeWeapon() ? "Vũ khí +1 cấp trong màn" : "Vũ khí đã tối đa trong màn");
        if (in.consumePressed(KeyEvent.VK_L)) player.gainExp(100);
        if (in.consumePressed(KeyEvent.VK_H)) say(player.takeDamage(10) ? "Mất 10 máu" : "Không mất máu");
        if (in.consumePressed(KeyEvent.VK_J)) player.activateShield(300);
        if (in.consumePressed(KeyEvent.VK_N)) player.boostFireRate(400);
        if (in.consumePressed(KeyEvent.VK_G)) session.spawnEnemy(gameobject.type.EnemyType.SOLDIER_DUCK, 100 + (float) Math.random() * 700);
        if (in.consumePressed(KeyEvent.VK_B) && runner instanceof gameobject.manager.StoryRunner sr) sr.devSkipToBoss();
        if (in.consumePressed(KeyEvent.VK_B) && runner instanceof EndlessRunner er) {       // nhảy tới wave boss kế tiếp
            int w = er.getWaveNumber();
            int next = (w / 3 + 1) * 3;
            if (next > 15) er.devJumpTo(er.getCycle() + 1, 3); else er.devJumpTo(er.getCycle(), next);
        }
        if (in.consumePressed(KeyEvent.VK_T)) { player.unlockSpecialSkill(); say("Đã mở khóa Quạ Sấm"); }
        if (in.consumePressed(KeyEvent.VK_K)) {
            boolean learned = false;
            for (SkillType t : SkillType.values()) {
                if (player.learnSkill(t)) { say("Học: " + GameData.get().skill(t).nameVi() + " (cấp " + player.getSkillTree().getRank(t) + ")"); learned = true; break; }
            }
            if (!learned) say("Không còn điểm kỹ năng hoặc đã học hết");
        }
    }

    private void say(String s) { toast = s; toastTimer = 200; }

    // ===== VẼ =====

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        Graphics2D world = (Graphics2D) g.create();
        world.translate(session.getEffects().getShakeOffsetX(), session.getEffects().getShakeOffsetY());
        bg.render(world);
        if (clouds != null) clouds.render(world);
        session.renderWorld(world);
        world.dispose();

        hud.render(g, session);
        waveTitle.render(g);
        banner.render(g);
        if (runner != null && runner.getState() == RunnerState.BOSS_FIGHT && session.getEncounter() != null) {
            BossHpBar.render(g, GameData.get().boss(runner.getBossType()).nameVi(), session.getEncounter().getHpRatio());
        }
        if (runner != null && runner.getState() == RunnerState.INTRO) intro(g);

        if (DEV) {
            Theme.text(g, String.format("FPS %.0f   quái %d   đạn %d   vật phẩm %d   %s", manager.getFps(), session.getEnemies().size(),
                    session.getProjectiles().size(), session.getItems().size(), runner == null ? "" : runner.getState()),
                    10, GameConfig.SCREEN_HEIGHT - 12, new Color(255, 255, 255, 200), 12, false);
        }
        if (toastTimer > 0) Theme.text(g, toast, 330, 120, new Color(255, 255, 140), 14, true);
        if (session.isPlayerDead()) {
            Theme.dim(g, Math.min(150, deathTimer * 3));
        }
    }

    private void intro(Graphics2D g) {
        float a = Math.min(1f, Math.min(runner.getStateTimer() / 20f, (gameobject.manager.StoryRunner.INTRO_FRAMES - runner.getStateTimer()) / 25f));
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, Math.max(0f, a)));
        if (stage != null) {
            Theme.outlined(g2, "MÀN " + stage.stageId(), GameConfig.SCREEN_WIDTH / 2, 260, Color.WHITE, 54);
            Theme.centered(g2, stage.nameVi(), GameConfig.SCREEN_WIDTH / 2, 300, Theme.GOLD, 24, true);
        } else if (runner instanceof EndlessRunner) {
            Theme.outlined(g2, "VÔ TẬN", GameConfig.SCREEN_WIDTH / 2, 260, Color.WHITE, 54);
            Theme.centered(g2, "Trụ càng lâu càng tốt", GameConfig.SCREEN_WIDTH / 2, 300, Theme.GOLD, 24, true);
        } else {
            Theme.outlined(g2, "ĐẤU BOSS", GameConfig.SCREEN_WIDTH / 2, 260, Color.WHITE, 54);
            Theme.centered(g2, GameData.get().boss(runner.getBossType()).nameVi(), GameConfig.SCREEN_WIDTH / 2, 300, Theme.GOLD, 24, true);
        }
        g2.dispose();
    }

    public GameSession getSession() { return session; }
}
