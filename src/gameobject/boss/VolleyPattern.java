package gameobject.boss;

/** LOẠT ĐẠN QUẠT: cứ interval frame bắn một chùm count tia hướng xuống (VOLLEY, VOLLEY_OCCASIONAL). Chỉ đếm khi boss đang ở thế bắn được. */
public class VolleyPattern extends AttackPattern {

    private final int count;
    private final int interval;
    private int timer;

    public VolleyPattern(Boss boss, BossContext ctx, int count, int intervalFrames, int firstDelayFrames) {
        super(boss, ctx);
        this.count = Math.max(1, count);
        this.interval = Math.max(1, intervalFrames);
        this.timer = Math.max(1, firstDelayFrames);
    }

    @Override
    protected void onUpdate() {
        if (!boss.canAttack()) return;
        if (--timer > 0) return;
        timer = interval;
        ctx.spawnProjectiles(Shots.fan(boss, count));
    }

    public int getCount() { return count; }
    public int getInterval() { return interval; }
}
