package animation;

import java.awt.image.BufferedImage;

/** Một chuỗi khung hình. Mỗi frameDelay frame của game thì đổi sang khung kế tiếp. */
public class Animation {

    private final BufferedImage[] frames;
    private final int frameDelay;
    private final boolean loop;

    private int index = 0;
    private int timer = 0;
    private boolean finished = false;

    public Animation(BufferedImage[] frames, int frameDelay, boolean loop) {
        this.frames = frames;
        this.frameDelay = Math.max(1, frameDelay);
        this.loop = loop;
    }

    /** Gọi mỗi frame của game. */
    public void update() {
        if (finished || frames.length <= 1) return;
        if (++timer >= frameDelay) {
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

    public BufferedImage getCurrentFrame() {
        return frames.length == 0 ? null : frames[index];
    }

    public void reset() {
        index = 0;
        timer = 0;
        finished = false;
    }

    public boolean isFinished() { return finished; }
}
