package gameobject;

import animation.Animator;
import animation.GameConfig;

import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Lớp trừu tượng cha của MỌI đối tượng trong game (Character, Weapon, Projectile, Item, SpecialSkill...).
 * Không thể tạo trực tiếp, chỉ tạo qua lớp con.
 */
public abstract class GameObject {

    // ===== FIELD =====

    /** Tọa độ góc trên-trái trên màn hình 2D. */
    protected float x, y;

    /** Kích thước (dùng để vẽ và tính va chạm). */
    protected int width, height;

    /** Tốc độ di chuyển cơ bản (pixel mỗi frame). */
    protected float speed;

    /** true = đang hoạt động; false = đã chết/bị hủy (GamePanel sẽ xóa khỏi danh sách). */
    protected boolean isAlive;

    /** Hoạt ảnh của đối tượng; null = chưa có sprite, dùng hình dự phòng. */
    protected Animator animator;

    // ===== CONSTRUCTOR =====

    public GameObject(float x, float y, int width, int height, float speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.isAlive = true;
    }

    // ===== PHƯƠNG THỨC TRỪU TƯỢNG =====

    /** Mỗi frame: cập nhật vị trí, trạng thái, AI. */
    public abstract void update();

    /** Vẽ đối tượng lên màn hình. */
    public abstract void render(Graphics g);

    // ===== VA CHẠM =====

    /** Hình chữ nhật bao quanh đối tượng (dùng cho CollisionManager). Lớp con có thể ghi đè. */
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public boolean intersects(GameObject other) {
        return getBounds().intersects(other.getBounds());
    }

    // ===== TIỆN ÍCH =====

    /** Đánh dấu đối tượng đã bị hủy (sẽ bị xóa khỏi danh sách). */
    public void destroy() {
        this.isAlive = false;
    }

    public float getCenterX() { return x + width / 2f; }
    public float getCenterY() { return y + height / 2f; }

    /** true nếu đối tượng đã ra HẲN khỏi màn hình ở bất kỳ cạnh nào. */
    public boolean isOutOfScreen() {
        return x + width < 0 || x > GameConfig.SCREEN_WIDTH
                || y + height < 0 || y > GameConfig.SCREEN_HEIGHT;
    }

    // ===== HOẠT ẢNH =====

    public void setAnimator(Animator animator) { this.animator = animator; }

    /** Lớp con gọi mỗi frame trong update() để chạy hoạt ảnh. */
    protected void updateAnimation() {
        if (animator != null) animator.update();
    }

    /**
     * Vẽ sprite nếu có.
     * @return true nếu đã vẽ; false thì lớp con tự vẽ hình dự phòng.
     */
    protected boolean drawSprite(Graphics g) {
        return animator != null && animator.draw(g, (int) x, (int) y, width, height);
    }

    // ===== GETTER / SETTER =====

    public float getX() { return x; }
    public float getY() { return y; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }

    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { this.isAlive = alive; }
}
