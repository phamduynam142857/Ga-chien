package animation.fx;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Chuỗi nổ liên tiếp trong một vùng (boss bị hạ, người chơi hết máu): mỗi 7 frame một vụ nổ nhỏ ở vị trí ngẫu nhiên
 * quanh tâm, vụ cuối to nhất. Vị trí ngẫu nhiên lấy từ hạt giống theo tọa độ nên cùng chỗ cho cùng hình.
 */
public class BurstEffect extends Effect {

    private static final int GAP = 7;
    private final float cx, cy, spread;
    private final int count;
    private final Random rnd;
    private final List<ExplosionEffect> active = new ArrayList<>();
    private int spawned;

    public BurstEffect(float cx, float cy, float spread, int count) {
        super(count * GAP + 24);
        this.cx = cx;
        this.cy = cy;
        this.spread = spread;
        this.count = Math.max(1, count);
        this.rnd = new Random(Math.round(cx * 31 + cy));
    }

    @Override
    public void update() {
        super.update();
        if (spawned < count && timer % GAP == 1) {
            boolean last = spawned == count - 1;
            float ox = last ? 0 : (rnd.nextFloat() * 2 - 1) * spread;
            float oy = last ? 0 : (rnd.nextFloat() * 2 - 1) * spread * 0.7f;
            float radius = last ? spread * 1.3f : 22f + rnd.nextFloat() * 24f;
            active.add(new ExplosionEffect(cx + ox, cy + oy, radius));
            spawned++;
        }
        for (ExplosionEffect e : active) e.update();
        active.removeIf(ExplosionEffect::isFinished);
    }

    @Override
    public void render(Graphics2D g) {
        for (ExplosionEffect e : active) e.render(g);
    }

    /** Số vụ nổ đã sinh (kiểm thử). */
    public int getSpawned() { return spawned; }
}
