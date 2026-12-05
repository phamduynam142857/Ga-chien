package gameobject.boss;

import animation.GameConfig;

/** ĐỨNG YÊN (STATIONARY): boss tự lướt về giữa phía trên rồi giữ nguyên độ cao cố định (giai đoạn cuối Thiên Ưng). Hết giai đoạn thì cho đi lại. */
public class StationaryPattern extends AttackPattern {

    private static final float EASE = 3f;

    public StationaryPattern(Boss boss, BossContext ctx) { super(boss, ctx); }

    @Override
    protected void onStart() { boss.setStationary(true); }

    @Override
    protected void onUpdate() {
        if (boss.isEntering()) return;
        float tx = (GameConfig.SCREEN_WIDTH - boss.getWidth()) / 2f, ty = boss.getRestY();
        float nx = boss.getX() + Math.max(-EASE, Math.min(EASE, tx - boss.getX()));
        float ny = boss.getY() + Math.max(-EASE, Math.min(EASE, ty - boss.getY()));
        boss.setPosition(nx, ny);
    }

    @Override
    protected void onStop() { boss.setStationary(false); }
}
