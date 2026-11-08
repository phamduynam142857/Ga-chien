package animation;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Quản lý các Animation theo tên trạng thái ("idle", "hit", "die"...) của MỘT đối tượng.
 * GameObject.render() chỉ cần gọi draw(); nếu chưa có sprite (draw trả false) thì tự vẽ hình dự phòng.
 */
public class Animator {

    private final Map<String, Animation> animations = new HashMap<>();
    private Animation current;
    private String currentName;

    public void addAnimation(String name, Animation animation) {
        animations.put(name, animation);
        if (current == null) play(name);
    }

    /** Chuyển sang animation khác (nếu đang chạy đúng animation đó thì giữ nguyên). */
    public void play(String name) {
        if (name.equals(currentName)) return;
        Animation next = animations.get(name);
        if (next == null) return;
        current = next;
        currentName = name;
        current.reset();
    }

    public void update() {
        if (current != null) current.update();
    }

    /** @return true nếu đã vẽ được sprite; false nếu chưa có ảnh (nơi gọi vẽ hình dự phòng). */
    public boolean draw(Graphics g, int x, int y, int width, int height) {
        if (current == null) return false;
        BufferedImage frame = current.getCurrentFrame();
        if (frame == null) return false;
        g.drawImage(frame, x, y, width, height, null);
        return true;
    }

    public boolean isFinished() { return current != null && current.isFinished(); }

    /**
     * Tạo nhanh Animator một trạng thái "idle" từ ảnh prefix_0.png, prefix_1.png...
     * @return null nếu chưa có ảnh (đối tượng sẽ dùng hình dự phòng).
     */
    public static Animator createIdle(String prefix, int frameCount, int frameDelay) {
        BufferedImage[] frames = AssetLoader.loadFrames(prefix, frameCount);
        if (frames.length == 0) return null;
        Animator animator = new Animator();
        animator.addAnimation("idle", new Animation(frames, frameDelay, true));
        return animator;
    }
}
