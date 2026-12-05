package animation;

import java.awt.image.BufferedImage;

/** Một chuỗi khung hình. Đếm bằng frame game: cứ frameDelay frame thì chuyển khung. */
public class Animation {

    private final BufferedImage[] frames;
    private final int frameDelay;
    private final boolean loop;
    private int index = 0;
    private int timer = 0;
    private boolean finished = false;

    public Animation(BufferedImage[] frames, int frameDelay, boolean loop) {
        this.frames = frames;
        this.frameDelay = frameDelay;
        this.loop = loop;
    }

    public void update() {
        if (finished || frames.length <= 1 || frameDelay <= 0) return;
        timer++;
        if (timer >= frameDelay) {
            timer = 0;
            index++;
            if (index >= frames.length) {
                if (loop) {
                    index = 0;
                } else {
                    index = frames.length - 1;
                    finished = true;
                }
            }
        }
    }

    public BufferedImage getCurrentFrame() { return frames[index]; }

    public void reset() { index = 0; timer = 0; finished = false; }

    public boolean isFinished() { return finished; }

    public int getFrameCount() { return frames.length; }

    public void setFrameIndex(int i) { index = Math.floorMod(i, frames.length); timer = 0; }
}
