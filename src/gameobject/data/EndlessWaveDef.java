package gameobject.data;

import gameobject.type.BossType;
import gameobject.type.EscortTiming;
import gameobject.type.FormationType;

/**
 * Một dòng trong endless_waves.csv. Wave boss có bossType khác null; composition là quái hộ tống,
 * escort cho biết boss gọi chúng lúc nào (đầu trận, khi còn nửa máu, hoặc cả hai).
 */
public record EndlessWaveDef(int wave, String role, String composition, FormationType formation,
                             String formationText, BossType bossType, EscortTiming escort) {

    public boolean isBossWave() { return bossType != null; }
}
