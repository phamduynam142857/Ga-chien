package gameobject.manager;

import gameobject.type.GameMode;

/**
 * Tình huống lúc quái chết, DropManager dùng để quyết định rơi gì.
 * waveNumber: số wave hiển thị (Vô tận không quay về 1, wave 16 là chu kỳ 2). remainingInWave: số quái còn lại của wave
 * kể cả quái vừa chết (để rải đồ đảm bảo đều trong wave).
 */
public class DropContext {

    public final GameMode mode;
    public final int waveNumber;
    public final int cycle;
    public final float playerHpRatio;
    public final boolean weaponAtMaxLevel;
    public final int remainingInWave;

    public DropContext(GameMode mode, int waveNumber, int cycle, float playerHpRatio,
                       boolean weaponAtMaxLevel, int remainingInWave) {
        this.mode = mode;
        this.waveNumber = waveNumber;
        this.cycle = cycle;
        this.playerHpRatio = playerHpRatio;
        this.weaponAtMaxLevel = weaponAtMaxLevel;
        this.remainingInWave = remainingInWave;
    }
}
