package gameobject.boss;

import animation.GameConfig;
import gameobject.hazard.Hazard;
import gameobject.hazard.LotusLeaf;
import java.util.Random;

/**
 * LÁ SEN NGẪU NHIÊN (LOTUS_RANDOM): khoảng 180 frame sinh một lá sen ở vùng giữa boss và người chơi, sống 600 frame,
 * chặn đạn của người chơi. Tổng số lá sen đang có (của mọi boss) không vượt maxLeaves. Bản nhỏ dùng cho captain tách đôi.
 */
public class LotusPattern extends AttackPattern {

    public static final int INTERVAL = 180;
    public static final int LIFE_FRAMES = 600;
    private static final Random RANDOM = new Random();

    private final int maxLeaves;
    private final boolean small;
    private int timer;

    public LotusPattern(Boss boss, BossContext ctx, int maxLeaves, boolean small) {
        super(boss, ctx);
        this.maxLeaves = Math.max(1, maxLeaves);
        this.small = small;
        this.timer = 90;
    }

    @Override
    protected void onUpdate() {
        if (!boss.canAttack()) return;
        if (--timer > 0) return;
        timer = INTERVAL - 30 + RANDOM.nextInt(61);
        int alive = 0;
        for (Hazard h : ctx.getHazards()) if (h instanceof LotusLeaf && !h.isDone()) alive++;
        if (alive >= maxLeaves) return;
        int w = small ? LotusLeaf.SMALL_W : LotusLeaf.BIG_W, h = small ? LotusLeaf.SMALL_H : LotusLeaf.BIG_H;
        for (int attempt = 0; attempt < 12; attempt++) {
            float x = 40 + RANDOM.nextInt(GameConfig.SCREEN_WIDTH - 80 - w);
            float y = 230 + RANDOM.nextInt(190);
            if (farFromOtherLeaves(x, y)) {
                ctx.spawnHazard(new LotusLeaf(x, y, small, LIFE_FRAMES));
                return;
            }
        }
    }

    private boolean farFromOtherLeaves(float x, float y) {
        for (Hazard h : ctx.getHazards()) {
            if (!(h instanceof LotusLeaf) || h.isDone()) continue;
            if (Math.abs(h.getX() - x) < 130 && Math.abs(h.getY() - y) < 100) return false;
        }
        return true;
    }

    public boolean isSmall() { return small; }
    public int getMaxLeaves() { return maxLeaves; }
}
