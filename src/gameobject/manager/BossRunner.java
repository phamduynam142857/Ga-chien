package gameobject.manager;

import animation.GameConfig;
import gameobject.type.BossMode;
import gameobject.type.BossType;

/**
 * Chế độ Đấu Boss: tên boss -> dải WARNING -> đánh boss bản ĐẦY ĐỦ (BossMode.BOSS_MODE: có chuỗi quái nhỏ, lướt, vùng nguy hiểm...)
 * -> thưởng và hút xu -> thắng. Không có wave quái thường, không có hiệu ứng riêng của màn.
 */
public class BossRunner extends StageRunner {

    public static final int INTRO_FRAMES = 120;

    private final BossType bossType;

    public BossRunner(GameSession session, BossType bossType) {
        super(session);
        this.bossType = bossType;
    }

    @Override
    public void start() { setState(RunnerState.INTRO); }

    @Override
    protected void onEnter(RunnerState s) {
        session.setStageEffectsActive(false);
        switch (s) {
            case BOSS_WARNING -> session.getDropManager().resetWaveLimits();
            case BOSS_FIGHT -> spawnBoss(bossType, BossMode.BOSS_MODE);
            case BOSS_DEFEATED -> enterBossDefeated(bossType);
            default -> { }
        }
    }

    @Override
    protected void onUpdate() {
        switch (state) {
            case INTRO -> { if (timer >= INTRO_FRAMES) setState(RunnerState.BOSS_WARNING); }
            case BOSS_WARNING -> { if (timer >= rules.bossWarningSeconds() * GameConfig.FPS) setState(RunnerState.BOSS_FIGHT); }
            case BOSS_FIGHT -> { if (session.getEncounter() != null && session.getEncounter().isCleared()) setState(RunnerState.BOSS_DEFEATED); }
            case BOSS_DEFEATED -> updateBossDefeated();
            default -> { }
        }
    }

    @Override
    public String getWaveLabel() { return state == RunnerState.INTRO ? "ĐẤU BOSS" : "BOSS"; }

    @Override
    public int getWavesCleared() { return 0; }

    @Override
    public BossType getBossType() { return bossType; }
}
