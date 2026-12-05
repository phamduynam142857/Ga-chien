package gameobject.boss;

import animation.GameConfig;
import gameobject.hazard.DamageZone;
import gameobject.hazard.Hazard;
import java.util.Random;

/**
 * VÙNG SÁT THƯƠNG (DAMAGE_ZONES của Thiên Ưng, giai đoạn cuối): cứ vài giây dựng một vùng đỏ, thường gần người chơi,
 * đứng trong vùng bị mất máu đều. Số vùng cùng lúc tối đa theo mật độ: low = 2, mid = 3, high = 5 (boss_phases.csv).
 */
public class DamageZonesPattern extends AttackPattern {

    public static final int BASE_DAMAGE = 6;
    public static final int TELEGRAPH_FRAMES = 50;
    public static final int DURATION_FRAMES = 360;
    public static final int INTERVAL = 130;
    private static final Random RANDOM = new Random();

    private final int maxZones;
    private int timer;

    public DamageZonesPattern(Boss boss, BossContext ctx, int maxZones) {
        super(boss, ctx);
        this.maxZones = Math.max(1, maxZones);
        this.timer = 40;
    }

    public static int maxZonesFor(String density) {
        return switch (density == null ? "low" : density.trim().toLowerCase()) {
            case "high" -> 5;
            case "mid" -> 3;
            default -> 2;
        };
    }

    @Override
    protected void onUpdate() {
        if (--timer > 0) return;
        timer = INTERVAL;
        int alive = 0;
        for (Hazard h : ctx.getHazards()) if (h instanceof DamageZone && !h.isDone()) alive++;
        if (alive >= maxZones) return;
        int dmg = Math.max(1, Math.round(BASE_DAMAGE * ctx.getStatScale().damageMult));
        for (int attempt = 0; attempt < 14; attempt++) {
            float x, y;
            if (RANDOM.nextInt(100) < 60) {                   // gần người chơi
                x = ctx.getPlayer().getCenterX() - DamageZone.SIZE / 2f + RANDOM.nextInt(361) - 180;
                y = ctx.getPlayer().getCenterY() - DamageZone.SIZE / 2f + RANDOM.nextInt(241) - 120;
            } else {
                x = 20 + RANDOM.nextInt(GameConfig.SCREEN_WIDTH - 40 - DamageZone.SIZE);
                y = 280 + RANDOM.nextInt(GameConfig.SCREEN_HEIGHT - 280 - DamageZone.SIZE);
            }
            x = Math.max(10, Math.min(GameConfig.SCREEN_WIDTH - DamageZone.SIZE - 10, x));
            y = Math.max(240, Math.min(GameConfig.SCREEN_HEIGHT - DamageZone.SIZE - 10, y));
            if (free(x, y)) {
                ctx.spawnHazard(new DamageZone(x, y, dmg, TELEGRAPH_FRAMES, DURATION_FRAMES));
                return;
            }
        }
    }

    private boolean free(float x, float y) {
        for (Hazard h : ctx.getHazards()) {
            if (!(h instanceof DamageZone) || h.isDone()) continue;
            if (Math.abs(h.getX() - x) < DamageZone.SIZE + 10 && Math.abs(h.getY() - y) < DamageZone.SIZE + 10) return false;
        }
        return true;
    }

    public int getMaxZones() { return maxZones; }
}
