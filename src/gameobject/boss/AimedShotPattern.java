package gameobject.boss;

/** BẮN NHẮM NHANH (Mimi, FAST_SHOT): cứ interval frame bắn một viên thẳng vào người chơi với tốc độ đạn của boss. */
public class AimedShotPattern extends AttackPattern {

    private final int interval;
    private int timer;

    public AimedShotPattern(Boss boss, BossContext ctx, int intervalFrames, int firstDelayFrames) {
        super(boss, ctx);
        this.interval = Math.max(1, intervalFrames);
        this.timer = Math.max(1, firstDelayFrames);
    }

    @Override
    protected void onUpdate() {
        if (!boss.canAttack()) return;
        if (--timer > 0) return;
        timer = interval;
        ctx.spawnProjectiles(java.util.List.of(Shots.aimed(boss)));
    }
}
