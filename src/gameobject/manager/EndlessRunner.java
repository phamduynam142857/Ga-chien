package gameobject.manager;

import animation.GameConfig;
import gameobject.data.EndlessWaveDef;
import gameobject.data.GameData;
import gameobject.enemy.Enemy;
import gameobject.item.ItemFactory;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.EventType;
import gameobject.type.ItemType;
import java.util.List;

/**
 * Chế độ Vô Tận: 15 wave theo endless_waves.csv (khởi động, đỉnh, boss ở wave 3, 6, 9, 12, 15, thở xen kẽ). Hết wave 15 thì sang
 * VÒNG (chu kỳ) mới, quay lại wave 1 với quái mạnh hơn (máu, sát thương, tốc độ, thưởng tăng theo chu kỳ: rules.properties).
 * Không bao giờ thắng: kết thúc khi người chơi chết.
 *
 * Wave thường: quái sinh theo chuỗi thành phần và đội hình của wave, đồ rơi theo endless_drops.csv.
 * Wave boss: cảnh báo 3 giây, rồi boss bản ĐẦY ĐỦ (BossMode.BOSS_MODE). Quái hộ tống (cột composition) vào cùng boss và/hoặc khi boss
 * còn một nửa máu tùy cột escort; mỗi lần boss đổi giai đoạn rơi 1 Thóc (endless_drops.csv, dòng BOSS_ESCORT).
 * Hạ boss xong không hút Coin: nghỉ một lúc rồi sang wave kế.
 */
public class EndlessRunner extends StageRunner {

    public static final int INTRO_FRAMES = 120;

    private final List<EndlessWaveDef> waves = GameData.get().endlessWaves();
    private final WaveSpawner spawner = new WaveSpawner();
    private int waveIdx = -1;               // 0-based trong chu kỳ; -1 trước wave đầu
    private int cycle = 1;
    private int wavesCleared = 0;           // cộng dồn qua mọi chu kỳ
    private boolean halfEscortDone = false;

    public EndlessRunner(GameSession session) {
        super(session);
        session.getEvents().subscribe(EventType.BOSS_PHASE_CHANGED, this::onBossPhaseChanged);
    }

    @Override
    public void start() { setState(RunnerState.INTRO); }

    // ===== MÁY TRẠNG THÁI =====

    @Override
    protected void onEnter(RunnerState s) {
        session.setStageEffectsActive(false);
        switch (s) {
            case BOSS_WARNING -> {
                session.getDropManager().resetWaveLimits();
                session.setWaveInfo(current().wave(), -1);
            }
            case BOSS_FIGHT -> {
                session.clearHazards();
                session.resetEncounter();
                halfEscortDone = false;
                spawnBoss(current().bossType(), BossMode.BOSS_MODE);
                if (current().escort().atStart()) loadEscort();
            }
            case BOSS_DEFEATED -> {
                spawner.clear();
                wavesCleared++;
                enterBossDefeated(current().bossType());
            }
            default -> { }
        }
    }

    @Override
    protected void onUpdate() {
        switch (state) {
            case INTRO -> { if (timer >= INTRO_FRAMES) advance(); }
            case WAVE_ACTIVE -> updateWave();
            case WAVE_BREAK -> updateBreak();
            case BOSS_WARNING -> { if (timer >= rules.bossWarningSeconds() * GameConfig.FPS) setState(RunnerState.BOSS_FIGHT); }
            case BOSS_FIGHT -> updateBossFight();
            case BOSS_DEFEATED -> { if (timer >= rules.bossDefeatMagnetDelayFrames()) setState(RunnerState.WAVE_BREAK); }
            default -> { }
        }
    }

    // ===== WAVE =====

    /** Sang wave kế (hết wave 15 thì sang chu kỳ mới). Wave boss vào cảnh báo, wave thường sinh quái. */
    private void advance() {
        waveIdx++;
        if (waveIdx >= waves.size()) {
            waveIdx = 0;
            cycle++;
            session.setCycle(cycle);
        }
        EndlessWaveDef def = current();
        if (def.isBossWave()) {
            setState(RunnerState.BOSS_WARNING);
            return;
        }
        spawner.loadWave(def.composition(), def.formation());
        session.getDropManager().startEndlessWave(def.wave(), cycle);
        session.setWaveInfo(def.wave(), spawner.getTotal());
        session.getEvents().publish(EventType.WAVE_STARTED, this, def.wave());
        setState(RunnerState.WAVE_ACTIVE);
    }

    private void updateWave() {
        spawner.update(session, rules.maxEnemiesOnScreen());
        int alive = session.countAliveEnemies();
        session.setWaveInfo(current().wave(), spawner.getRemaining() + alive);
        if (spawner.isDone() && alive == 0) {
            wavesCleared++;
            session.getEvents().publish(EventType.WAVE_CLEARED, this, current().wave());
            setState(RunnerState.WAVE_BREAK);
        }
    }

    /** Nghỉ tối thiểu wave_break_frames; chờ nhặt hết vật phẩm nhưng không quá gấp đôi thời gian đó. */
    private void updateBreak() {
        int min = rules.waveBreakFrames();
        if (timer < min) return;
        if (!session.getItems().isEmpty() && timer < 2 * min) return;
        advance();
    }

    // ===== BOSS =====

    private void updateBossFight() {
        spawner.update(session, rules.maxEnemiesOnScreen());
        BossEncounter enc = session.getEncounter();
        if (enc == null) return;
        if (!halfEscortDone && current().escort().atHalf() && enc.getHpRatio() * 100f <= rules.endlessEscortHalfPct()) {
            halfEscortDone = true;
            loadEscort();
        }
        if (enc.isCleared()) setState(RunnerState.BOSS_DEFEATED);
    }

    private void loadEscort() { spawner.loadWave(current().composition(), current().formation()); }

    /** Mỗi lần boss đổi giai đoạn rơi 1 Thóc tại chỗ boss. */
    private void onBossPhaseChanged(GameEvent e) {
        if (!isBossWave() || !(e.source() instanceof Enemy boss)) return;
        session.spawnItems(ItemFactory.createMany(ItemType.PADDY, boss.getCenterX(), boss.getCenterY(), 1, 0));
    }

    // ===== TRUY VẤN =====

    private EndlessWaveDef current() { return waves.get(Math.max(0, waveIdx)); }

    public int getCycle() { return cycle; }

    /** Số wave trong chu kỳ hiện tại (1 đến 15). 0 trước wave đầu. */
    public int getWaveNumber() { return waveIdx < 0 ? 0 : current().wave(); }

    @Override
    public String getWaveLabel() {
        if (state == RunnerState.INTRO) return "VÔ TẬN";
        String s = "WAVE " + current().wave();
        if (cycle > 1) s += "  VÒNG " + cycle;
        if (current().isBossWave()) s += " - BOSS";
        return s;
    }

    @Override
    public int getWavesCleared() { return wavesCleared; }

    /** Boss của wave hiện tại (null nếu đang ở wave thường). */
    @Override
    public BossType getBossType() { return waveIdx >= 0 && isBossWave() ? current().bossType() : null; }

    // ===== CHỈ ĐỂ THỬ =====

    /** Phím thử và kiểm thử: bỏ quái còn lại rồi nhảy tới đầu wave `wave` (1 đến 15) của chu kỳ `newCycle`. */
    public void devJumpTo(int newCycle, int wave) {
        for (Enemy e : session.getEnemies()) e.destroy();
        spawner.clear();
        session.clearHazards();
        if (newCycle != cycle) { cycle = Math.max(1, newCycle); session.setCycle(cycle); }
        waveIdx = Math.max(1, Math.min(waves.size(), wave)) - 2;     // advance() cộng 1
        if (waveIdx < -1) waveIdx = -1;
        advance();
    }
}
