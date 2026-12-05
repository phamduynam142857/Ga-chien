package gameobject.boss;

import animation.GameConfig;
import gameobject.hazard.Hazard;
import gameobject.hazard.WindZone;
import java.util.Random;

/** GIÓ (WIND_ZONE của Tướng Ưng Sấm): cứ interval frame tạo một dải gió ngang hoặc dọc, báo trước bằng hai nét đứt. Tối đa một dải cùng lúc. */
public class WindZonePattern extends AttackPattern {

    public static final float STRENGTH = 2.5f;
    public static final int TELEGRAPH_FRAMES = 80;
    public static final int DURATION_FRAMES = 240;
    private static final Random RANDOM = new Random();

    private final int interval;
    private int timer;

    public WindZonePattern(Boss boss, BossContext ctx, int intervalFrames) {
        super(boss, ctx);
        this.interval = Math.max(1, intervalFrames);
        this.timer = 150;
    }

    @Override
    protected void onUpdate() {
        if (!boss.canAttack()) return;
        if (--timer > 0) return;
        for (Hazard h : ctx.getHazards()) if (h instanceof WindZone && !h.isDone()) return;   // chờ dải trước tan hết
        timer = interval;
        boolean horizontal = RANDOM.nextBoolean();
        int dir = RANDOM.nextBoolean() ? 1 : -1;
        float pos = horizontal ? 180 + RANDOM.nextInt(GameConfig.SCREEN_HEIGHT - 180 - WindZone.BAND - 20)
                               : 40 + RANDOM.nextInt(GameConfig.SCREEN_WIDTH - 80 - WindZone.BAND);
        ctx.spawnHazard(new WindZone(horizontal, pos, dir, STRENGTH, TELEGRAPH_FRAMES, DURATION_FRAMES));
    }
}
