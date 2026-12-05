package gameobject.manager;

import gameobject.boss.Boss;
import gameobject.boss.BossFactory;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.GameMode;

/**
 * Điều phối một ván theo máy trạng thái RunnerState (Strategy: mỗi chế độ một lớp con).
 * update() là template: kiểm tra người chơi chết, đếm thời gian trong trạng thái, rồi gọi onUpdate() của lớp con.
 * Phần dùng chung của mọi chế độ có boss (sinh boss, thưởng, hút xu sau khi hạ boss) nằm ở đây.
 */
public abstract class StageRunner {

    private static final int COIN_PICKUP_TIMEOUT = 160;

    protected final GameSession session;
    protected final GameRules rules = GameData.get().rules();
    protected RunnerState state = RunnerState.INTRO;
    protected int timer = 0;
    private boolean coinsAttracted = false;

    protected StageRunner(GameSession session) { this.session = session; }

    /** Bắt đầu ván (vào trạng thái INTRO). Gọi một lần sau khi GameSession đã dựng xong. */
    public abstract void start();

    public final void update() {
        if (state == RunnerState.COMPLETE || state == RunnerState.FAILED) return;
        if (session.isPlayerDead()) {
            setState(RunnerState.FAILED);
            return;
        }
        timer++;
        onUpdate();
    }

    protected final void setState(RunnerState s) {
        state = s;
        timer = 0;
        onEnter(s);
    }

    protected abstract void onEnter(RunnerState s);

    protected abstract void onUpdate();

    // ===== BOSS (dùng chung) =====

    /** Sinh boss thật vào ván (bay vào từ phía trên) và rung màn hình khi vào sân. */
    protected void spawnBoss(BossType type, BossMode mode) {
        Boss boss = BossFactory.create(type, mode, session);
        session.spawnEncounterMember(boss);
        boss.onSpawned();
        session.shake(rules.screenShakeFrames());
    }

    /** Vào trạng thái BOSS_DEFEATED: trao thưởng cả trận. */
    protected void enterBossDefeated(BossType type) {
        coinsAttracted = false;
        session.onBossDefeated(type);
    }

    /**
     * Sau khi hạ boss: Cốt truyện và Đấu Boss hút mọi Coin còn trên màn về người chơi (sau một khoảng nhỏ), chờ nhặt xong rồi thắng;
     * chế độ khác thắng ngay.
     */
    protected void updateBossDefeated() {
        GameMode m = session.getConfig().mode;
        boolean magnet = m == GameMode.STORY || m == GameMode.BOSS;
        if (!magnet) { setState(RunnerState.COMPLETE); return; }
        int delay = rules.bossDefeatMagnetDelayFrames();
        if (!coinsAttracted && timer >= delay) {
            session.attractAllCoins();
            coinsAttracted = true;
        }
        if (coinsAttracted && (!session.hasCoinsOnScreen() || timer >= delay + COIN_PICKUP_TIMEOUT)) {
            setState(RunnerState.COMPLETE);
        }
    }

    // ===== TRUY VẤN =====

    public RunnerState getState() { return state; }

    /** Số frame đã trôi qua trong trạng thái hiện tại. */
    public int getStateTimer() { return timer; }

    public boolean isWon() { return state == RunnerState.COMPLETE; }

    public boolean isFinished() { return state == RunnerState.COMPLETE || state == RunnerState.FAILED; }

    public boolean isBossWave() {
        return state == RunnerState.BOSS_WARNING || state == RunnerState.BOSS_FIGHT || state == RunnerState.BOSS_DEFEATED;
    }

    /** Chữ hiển thị ở HUD, ví dụ "WAVE 2/3" hoặc "WAVE 3 - BOSS". */
    public abstract String getWaveLabel();

    public abstract int getWavesCleared();

    /** Boss của ván (null nếu chế độ không có boss cố định, ví dụ Vô tận). */
    public abstract BossType getBossType();
}
