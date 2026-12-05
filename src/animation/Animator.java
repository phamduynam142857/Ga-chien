package animation;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Bộ phát animation của MỘT đối tượng. Mỗi đối tượng có Animator riêng (đếm khung riêng),
 * nhưng các khung ảnh thì dùng chung bộ nhớ đệm của AssetLoader.
 */
public class Animator {

    private final Map<String, Animation> animations = new HashMap<>();
    private Animation current;
    private String currentName;

    public void addAnimation(String name, Animation a) {
        animations.put(name, a);
        if (current == null) { current = a; currentName = name; }
    }

    /** Chuyển sang animation khác. Gọi lại đúng animation đang chạy thì không reset. */
    public void play(String name) {
        if (name.equals(currentName)) return;
        Animation a = animations.get(name);
        if (a == null) throw new IllegalArgumentException("Không có animation: " + name);
        current = a;
        currentName = name;
        current.reset();
    }

    public void update() {
        if (current != null) current.update();
    }

    /** Vẽ khung hiện tại với góc trên-trái tại (x, y). Trả false nếu chưa có hình để vẽ. */
    public boolean draw(Graphics g, int x, int y) {
        if (current == null) return false;
        g.drawImage(current.getCurrentFrame(), x, y, null);
        return true;
    }

    public BufferedImage getCurrentFrame() { return current == null ? null : current.getCurrentFrame(); }

    public boolean isFinished() { return current != null && current.isFinished(); }

    public int getWidth() { return current == null ? 0 : current.getCurrentFrame().getWidth(); }

    public int getHeight() { return current == null ? 0 : current.getCurrentFrame().getHeight(); }

    /** Cho các quái cùng loại không nhấp nháy đồng bộ. */
    public Animator randomizePhase(Random r) {
        if (current != null) current.setFrameIndex(r.nextInt(current.getFrameCount()));
        return this;
    }

    /** Tạo Animator một animation tên "default" từ sprite trong animations.csv. */
    public static Animator forSprite(String spriteId) {
        return forFrames(AssetLoader.loadSprite(spriteId), SpriteCatalog.get(spriteId));
    }

    /** Như forSprite nhưng nhuộm đỏ (dùng tạm cho đạn của quái cho tới khi có ảnh riêng). */
    public static Animator forSpriteTintedRed(String spriteId) {
        return forFrames(AssetLoader.loadSpriteTintedRed(spriteId), SpriteCatalog.get(spriteId));
    }

    private static Animator forFrames(BufferedImage[] frames, SpriteDef d) {
        Animator an = new Animator();
        an.addAnimation("default", new Animation(frames, d.delay(), d.loop()));
        return an;
    }
}
