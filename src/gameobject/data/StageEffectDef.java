package gameobject.data;

/** Một dòng trong stage_effects.csv: hiệu ứng riêng của màn (vùng làm chậm, sét, gió). */
public record StageEffectDef(int stageId, String effect, String activeDuring, int spawnIntervalFrames,
                             int maxConcurrent, int durationFrames, int sizeW, int sizeH,
                             String strength, int telegraphFrames) { }
