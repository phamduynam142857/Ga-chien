package gameobject.boss;

import animation.GameConfig;
import gameobject.hazard.WarningLine;
import java.util.Random;

/**
 * LƯỚT RA KHỎI MÀN HÌNH (OFFSCREEN_DASH của Tướng Ưng Sấm, DASH_PHASE của Thiên Ưng): boss bay sang mép phải, biến mất,
 * vạch đỏ báo trước hiện ở độ cao người chơi đang đứng, rồi boss lao từ phải sang trái xuyên màn hình và bay vào lại từ phía trên.
 * Trong lúc lướt boss BẤT TỬ và không bắn. totalDashes <= 0: lướt mãi; ngược lại lướt đủ số lần rồi dừng (các chiêu khác của giai đoạn vẫn chạy).
 */
public class DashPattern extends AttackPattern {

    public static final float LEAVE_SPEED = 16f;
    public static final float DASH_SPEED = 20f;
    private static final Random RANDOM = new Random();

    private enum Step { WAIT, LEAVE, TELEGRAPH, DASH, RETURN }

    private final int totalDashes;
    private final int telegraphFrames;
    private final int intervalFrames;
    private Step step = Step.WAIT;
    private int timer;
    private int dashesDone = 0;
    private float lane;

    public DashPattern(Boss boss, BossContext ctx, int totalDashes, int telegraphFrames, int intervalFrames, int firstDelayFrames) {
        super(boss, ctx);
        this.totalDashes = totalDashes;
        this.telegraphFrames = Math.max(1, telegraphFrames);
        this.intervalFrames = Math.max(1, intervalFrames);
        this.timer = Math.max(1, firstDelayFrames);
    }

    @Override
    protected void onUpdate() {
        switch (step) {
            case WAIT -> {
                if (finished() || !boss.canAttack()) return;
                if (--timer > 0) return;
                float maxLane = GameConfig.SCREEN_HEIGHT - boss.getHeight() - 10;
                lane = Math.max(100, Math.min(maxLane, ctx.getPlayer().getCenterY() - boss.getHeight() / 2f));
                boss.setInvulnerable(true);
                boss.setMoveSuspended(true);
                step = Step.LEAVE;
            }
            case LEAVE -> {
                float ny = boss.getY() + Math.max(-9f, Math.min(9f, lane - boss.getY()));
                boss.setPosition(boss.getX() + LEAVE_SPEED, ny);
                if (boss.getX() > GameConfig.SCREEN_WIDTH + 8) {
                    boss.setPosition(GameConfig.SCREEN_WIDTH + 40, lane);
                    ctx.spawnHazard(new WarningLine(lane, boss.getHeight(), telegraphFrames));
                    timer = telegraphFrames;
                    step = Step.TELEGRAPH;
                }
            }
            case TELEGRAPH -> {
                if (--timer <= 0) { ctx.shake(14); step = Step.DASH; }
            }
            case DASH -> {
                boss.setPosition(boss.getX() - DASH_SPEED, lane);
                if (boss.getX() + boss.getWidth() < -30) step = Step.RETURN;
            }
            case RETURN -> {
                boss.setPosition(80 + RANDOM.nextInt(Math.max(1, GameConfig.SCREEN_WIDTH - 160 - boss.getWidth())), -boss.getHeight());
                boss.reenter();
                dashesDone++;
                timer = intervalFrames;
                step = Step.WAIT;
            }
        }
    }

    @Override
    protected void onStop() {
        if (step == Step.WAIT) return;
        if (step == Step.RETURN || step == Step.DASH || step == Step.LEAVE || step == Step.TELEGRAPH) {
            boss.setPosition(GameConfig.SCREEN_WIDTH / 2f - boss.getWidth() / 2f, -boss.getHeight());
            boss.reenter();
        }
        step = Step.WAIT;
    }

    private boolean finished() { return totalDashes > 0 && dashesDone >= totalDashes; }

    public int getDashesDone() { return dashesDone; }
    public int getTotalDashes() { return totalDashes; }
    public boolean isDashing() { return step != Step.WAIT; }
}
