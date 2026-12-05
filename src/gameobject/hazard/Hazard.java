package gameobject.hazard;

import gameobject.GameObject;
import gameobject.Player;
import gameobject.type.HazardEffect;
import gameobject.type.HazardState;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * VÙNG NGUY HIỂM (abstract): lá sen, vùng làm chậm, gió, sét, vùng sát thương, vạch báo trước.
 * Vòng đời cố định (TEMPLATE METHOD): TELEGRAPH (báo trước, chưa gây hại) -> ACTIVE (tác dụng)
 * -> FADING (mờ dần {@link #FADE_FRAMES} frame, hết tác dụng) -> DONE (GameSession xóa khỏi danh sách).
 * Lớp con chỉ cần vẽ từng giai đoạn và nói ra tác dụng; CollisionManager gọi applyTo() khi người chơi chạm vùng đang ACTIVE.
 */
public abstract class Hazard extends GameObject {

    public static final int FADE_FRAMES = 15;

    private final HazardEffect effect;
    private final int telegraphFrames;
    private final int activeFrames;
    private HazardState state;
    private int timer = 0;

    protected Hazard(float x, float y, int width, int height, HazardEffect effect, int telegraphFrames, int activeFrames) {
        super(x, y, width, height, 0);
        this.effect = effect;
        this.telegraphFrames = Math.max(0, telegraphFrames);
        this.activeFrames = Math.max(1, activeFrames);
        this.state = this.telegraphFrames > 0 ? HazardState.TELEGRAPH : HazardState.ACTIVE;
    }

    @Override
    public final void update() {
        if (state == HazardState.DONE) return;
        timer++;
        switch (state) {
            case TELEGRAPH -> { onTelegraphTick(); if (timer >= telegraphFrames) enter(HazardState.ACTIVE); }
            case ACTIVE -> { onActiveTick(); if (timer >= activeFrames) enter(HazardState.FADING); }
            case FADING -> { if (timer >= FADE_FRAMES) enter(HazardState.DONE); }
            default -> { }
        }
    }

    private void enter(HazardState s) {
        state = s;
        timer = 0;
        if (s == HazardState.DONE) destroy();
        else if (s == HazardState.ACTIVE) onActivated();
    }

    @Override
    public final void render(Graphics g) {
        if (state == HazardState.DONE) return;
        Graphics2D g2 = (Graphics2D) g.create();
        switch (state) {
            case TELEGRAPH -> drawTelegraph(g2, telegraphFrames <= 0 ? 1f : timer / (float) telegraphFrames);
            case ACTIVE -> drawActive(g2, 1f);
            case FADING -> drawActive(g2, Math.max(0f, 1f - timer / (float) FADE_FRAMES));
            default -> { }
        }
        g2.dispose();
    }

    /**
     * Tác dụng lên người chơi khi người chơi chạm vùng đang ACTIVE (CollisionManager gọi mỗi frame).
     * @return sát thương cần gây (0 = không gây sát thương); làm chậm, đẩy thì tự áp lên Player bên trong
     */
    public int applyTo(Player p) { return 0; }

    /** Chặn đạn của người chơi (lá sen). */
    public boolean blocksBullets() { return false; }

    /** true = vẽ SAU người chơi và quái (sét, vạch báo trước); false = vẽ dưới đất. */
    public boolean isOverlay() { return false; }

    protected void onTelegraphTick() { }
    protected void onActiveTick() { }
    protected void onActivated() { }

    protected abstract void drawTelegraph(Graphics2D g, float progress);

    /** alpha 1 khi đang tác dụng, giảm về 0 khi mờ dần. */
    protected abstract void drawActive(Graphics2D g, float alpha);

    public boolean isTelegraphing() { return state == HazardState.TELEGRAPH; }
    public boolean isActive() { return state == HazardState.ACTIVE; }
    public boolean isDone() { return state == HazardState.DONE; }
    public HazardState getState() { return state; }
    public HazardEffect getEffect() { return effect; }
    /** Số frame đã trôi qua trong giai đoạn hiện tại. */
    public int getStateTimer() { return timer; }
}
