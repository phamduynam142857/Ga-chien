package animation.fx;

import java.awt.Graphics2D;
import java.util.Random;

/** Rung màn hình: không vẽ gì, chỉ cho EffectManager độ lệch (offset) mỗi frame, mạnh dần rồi yếu đi. */
public class ScreenShake extends Effect {

    private static final Random RANDOM = new Random();

    private final float magnitude;
    private int offsetX = 0;
    private int offsetY = 0;

    public ScreenShake(int frames, float magnitude) {
        super(frames);
        this.magnitude = magnitude;
    }

    @Override
    public void update() {
        super.update();
        float strength = magnitude * (1f - progress());
        offsetX = Math.round((RANDOM.nextFloat() * 2f - 1f) * strength);
        offsetY = Math.round((RANDOM.nextFloat() * 2f - 1f) * strength);
    }

    @Override
    public void render(Graphics2D g) { }

    public int getOffsetX() { return isFinished() ? 0 : offsetX; }
    public int getOffsetY() { return isFinished() ? 0 : offsetY; }
}
