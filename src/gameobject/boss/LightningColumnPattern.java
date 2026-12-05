package gameobject.boss;

import gameobject.hazard.Hazard;
import gameobject.hazard.LightningStrike;
import java.util.Random;

/**
 * CỘT SÉT (LIGHTNING_COLUMN của Tướng Ưng Sấm): cứ interval frame đánh một cột sét ngay chỗ người chơi đang đứng,
 * kèm (xác suất 35%) một cột thứ hai ở chỗ khác. Thời gian báo trước theo độ khó (telegraph_sec trong boss_phases.csv).
 */
public class LightningColumnPattern extends AttackPattern {

    public static final int DAMAGE = 15;
    public static final int ACTIVE_FRAMES = 12;
    private static final Random RANDOM = new Random();

    private final int telegraphFrames;
    private int timer;

    public LightningColumnPattern(Boss boss, BossContext ctx, int telegraphFrames) {
        super(boss, ctx);
        this.telegraphFrames = Math.max(1, telegraphFrames);
        this.timer = 120;
    }

    @Override
    protected void onUpdate() {
        if (!boss.canAttack()) return;
        if (--timer > 0) return;
        timer = telegraphFrames + 90;
        int dmg = Math.max(1, Math.round(DAMAGE * ctx.getStatScale().damageMult));
        ctx.spawnHazard(new LightningStrike(ctx.getPlayer().getCenterX(), dmg, telegraphFrames, ACTIVE_FRAMES));
        if (RANDOM.nextInt(100) < 35) {
            float x = 60 + RANDOM.nextInt(880);
            if (Math.abs(x - ctx.getPlayer().getCenterX()) > 2 * LightningStrike.WIDTH) {
                ctx.spawnHazard(new LightningStrike(x, dmg, telegraphFrames, ACTIVE_FRAMES));
            }
        }
    }

    public int getTelegraphFrames() { return telegraphFrames; }

    public int countStrikes() {
        int n = 0;
        for (Hazard h : ctx.getHazards()) if (h instanceof LightningStrike && !h.isDone()) n++;
        return n;
    }
}
