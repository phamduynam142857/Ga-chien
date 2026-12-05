package gameobject.data;

import gameobject.type.BossType;
import java.util.List;

/**
 * Một dòng trong stages.csv. waves: ba chuỗi thành phần quái, ví dụ "6G+4V".
 * hpMult, damageMult: hệ số nhân máu và sát thương của quái thường trong màn này (nhân thêm lên độ khó); boss không bị nhân
 * (boss có số hit và sát thương đạn riêng trong bosses.csv).
 */
public record StageDef(int stageId, String nameVi, String background, List<String> waves,
                       BossType bossType, String dialogueFile, String special, float hpMult, float damageMult) { }
