package gameobject.manager;

import animation.GameConfig;
import gameobject.data.StageDef;
import gameobject.enemy.Enemy;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.EventType;
import gameobject.type.FormationType;

/**
 * Chế độ Cốt truyện: tên màn -> 3 wave quái thường (stages.csv) -> cảnh báo boss -> đánh boss -> thưởng -> thắng.
 * Đội hình wave: hàng ngang, chữ V, so le (luân phiên theo số thứ tự wave).
 *
 * Boss thật (gameobject.boss) chạy bản NHẸ (BossMode.STORY, boss_phases.csv). Trong các wave quái thường, hiệu ứng riêng
 * của màn (vùng làm chậm, sét, gió: stage_effects.csv) được bật; vào cảnh báo boss thì tắt hết.
 */
public class StoryRunner extends StageRunner {

    public static final int INTRO_FRAMES = 120;
    private static final FormationType[] FORMATIONS = {FormationType.ROW, FormationType.V_SHAPE, FormationType.STAGGERED};

    private final StageDef stage;
    private final WaveSpawner spawner = new WaveSpawner();
    private int waveIndex = -1;          // 0-based, -1 trước wave đầu
    private int wavesCleared = 0;

    public StoryRunner(GameSession session, StageDef stage) {
        super(session);
        this.stage = stage;
    }

    @Override
    public void start() { setState(RunnerState.INTRO); }

    @Override
    protected void onEnter(RunnerState s) {
        session.setStageEffectsActive(s == RunnerState.WAVE_ACTIVE);
        switch (s) {
            case BOSS_WARNING -> session.getDropManager().resetWaveLimits();
            case BOSS_FIGHT -> {
                session.clearHazards();                       // sét, gió, vùng chậm của wave cũ không theo vào trận boss
                spawnBoss(stage.bossType(), BossMode.STORY);
            }
            case BOSS_DEFEATED -> enterBossDefeated(stage.bossType());
            default -> { }
        }
    }

    @Override
    protected void onUpdate() {
        switch (state) {
            case INTRO -> { if (timer >= INTRO_FRAMES) startNextWave(); }
            case WAVE_ACTIVE -> updateWave();
            case WAVE_BREAK -> updateBreak();
            case BOSS_WARNING -> { if (timer >= rules.bossWarningSeconds() * GameConfig.FPS) setState(RunnerState.BOSS_FIGHT); }
            case BOSS_FIGHT -> { if (session.getEncounter() != null && session.getEncounter().isCleared()) setState(RunnerState.BOSS_DEFEATED); }
            case BOSS_DEFEATED -> updateBossDefeated();
            default -> { }
        }
    }

    // ===== WAVE =====

    private void startNextWave() {
        waveIndex++;
        spawner.loadWave(stage.waves().get(waveIndex), FORMATIONS[waveIndex % FORMATIONS.length]);
        session.getDropManager().resetWaveLimits();
        session.setWaveInfo(waveIndex + 1, spawner.getTotal());
        session.getEvents().publish(EventType.WAVE_STARTED, this, waveIndex + 1);
        setState(RunnerState.WAVE_ACTIVE);
    }

    private void updateWave() {
        spawner.update(session, rules.maxEnemiesOnScreen());
        int alive = session.countAliveEnemies();
        session.setWaveInfo(waveIndex + 1, spawner.getRemaining() + alive);
        if (spawner.isDone() && alive == 0) {
            wavesCleared++;
            session.getEvents().publish(EventType.WAVE_CLEARED, this, waveIndex + 1);
            setState(RunnerState.WAVE_BREAK);
        }
    }

    /** Nghỉ tối thiểu wave_break_frames; chờ nhặt hết vật phẩm nhưng không quá gấp đôi thời gian đó. */
    private void updateBreak() {
        int min = rules.waveBreakFrames();
        if (timer < min) return;
        if (!session.getItems().isEmpty() && timer < 2 * min) return;
        if (waveIndex + 1 < stage.waves().size()) startNextWave();
        else setState(RunnerState.BOSS_WARNING);
    }

    /** Chỉ để thử (phím B khi chạy -Dgachien.dev=true): xóa quái còn lại rồi nhảy thẳng tới cảnh báo boss. */
    public void devSkipToBoss() {
        for (Enemy e : session.getEnemies()) e.destroy();
        waveIndex = stage.waves().size() - 1;
        setState(RunnerState.BOSS_WARNING);
    }

    // ===== HIỂN THỊ =====

    @Override
    public String getWaveLabel() {
        if (state == RunnerState.INTRO) return "MÀN " + stage.stageId();
        if (isBossWave() || state == RunnerState.COMPLETE) return "WAVE " + (stage.waves().size() + 1) + " - BOSS";
        return "WAVE " + Math.max(1, waveIndex + 1) + "/" + stage.waves().size();
    }

    @Override
    public int getWavesCleared() { return wavesCleared; }

    public StageDef getStage() { return stage; }

    @Override
    public BossType getBossType() { return stage.bossType(); }
}
