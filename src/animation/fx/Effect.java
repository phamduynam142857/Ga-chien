package animation.fx;

import java.awt.Graphics2D;

/** Hiệu ứng hình ảnh ngắn, chỉ để hiển thị (không ảnh hưởng luật chơi). Đếm bằng frame. */
public abstract class Effect {

    protected int timer = 0;
    protected final int duration;

    protected Effect(int duration) { this.duration = Math.max(1, duration); }

    public void update() { timer++; }

    public abstract void render(Graphics2D g);

    public boolean isFinished() { return timer >= duration; }

    /** Tiến độ 0..1. */
    protected float progress() { return Math.min(1f, timer / (float) duration); }
}
