package gameobject.data;

import gameobject.type.BossType;
import gameobject.type.Difficulty;

/** Một dòng trong bosses.csv. Máu boss = số hit x HP_PER_HIT (sát thương gốc Hạt Ngô cấp 0). */
public record BossDef(BossType type, String nameVi, String sprite, int[] hits, int[] volley,
                      int bulletDamage, float bulletSpeed, int fireCooldownFrames, int contactDamage,
                      int rewardExp, int rewardScore) {

    public static final int HP_PER_HIT = 10;

    public int getHp(Difficulty d) { return hits[d.ordinal()] * HP_PER_HIT; }

    public int getVolley(Difficulty d) { return volley[d.ordinal()]; }
}
