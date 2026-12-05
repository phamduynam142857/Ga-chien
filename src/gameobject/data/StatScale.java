package gameobject.data;

/**
 * Hệ số nhân chỉ số quái, tính một lần lúc sinh quái: độ khó x tăng tiến theo chu kỳ Vô tận.
 * Nhờ vậy lúc va chạm không phải nhân lại.
 */
public class StatScale {

    public final float hpMult;
    public final float damageMult;
    public final float speedMult;
    public final float rewardMult;

    public StatScale(float hpMult, float damageMult, float speedMult, float rewardMult) {
        this.hpMult = hpMult;
        this.damageMult = damageMult;
        this.speedMult = speedMult;
        this.rewardMult = rewardMult;
    }

    /** cycle = 1 là chu kỳ đầu (không tăng thêm). Tăng tiến cộng dồn theo (cycle - 1). */
    public static StatScale of(DifficultyDef d, GameRules r, int cycle) {
        int extra = Math.max(0, cycle - 1);
        float speed = Math.min(1f + r.endlessSpeedPerCycle() * extra, r.endlessSpeedCap());
        return new StatScale(
                d.enemyHpMult() * (1f + r.endlessHpPerCycle() * extra),
                d.enemyDamageMult() * (1f + r.endlessDamagePerCycle() * extra),
                d.enemySpeedMult() * speed,
                d.rewardMult() * (1f + r.endlessRewardPerCycle() * extra));
    }

    public static StatScale none() { return new StatScale(1f, 1f, 1f, 1f); }

    /** Bản có nhân thêm hệ số máu và sát thương (hệ số theo màn Cốt truyện hoặc hệ số nền của Vô Tận) cho quái thường. */
    public StatScale withEnemyMultipliers(float hp, float damage) {
        return new StatScale(hpMult * hp, damageMult * damage, speedMult, rewardMult);
    }
}
