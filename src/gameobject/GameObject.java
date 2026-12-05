package gameobject;

import animation.Animator;
import animation.GameConfig;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Lớp trừu tượng cha của MỌI đối tượng trong game (Player, Enemy, Projectile, Item, Hazard...).
 * Không thể tạo trực tiếp bằng "new GameObject(...)", chỉ tạo qua lớp con.
 * Không phụ thuộc userinterface: kích thước màn hình lấy từ animation.GameConfig.
 */
public abstract class GameObject {

    /** Tọa độ góc trên-trái trên màn hình 2D. */
    protected float x, y;

    /** Kích thước đối tượng (dùng để vẽ và tính va chạm). */
    protected int width, height;

    /** Tốc độ di chuyển cơ bản (px/frame). */
    protected float speed;

    /** true = đang hoạt động; false = đã chết/bị hủy, GameSession sẽ xóa khỏi danh sách. */
    protected boolean isAlive;

    /** Bộ phát animation của đối tượng này (có thể null nếu chưa có sprite, lúc đó lớp con vẽ hình tạm). */
    protected Animator animator;

    // Lớp con bắt buộc gọi super(...) ở dòng đầu tiên của constructor.
    public GameObject(float x, float y, int width, int height, float speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.isAlive = true;
    }

    // ===== PHƯƠNG THỨC TRỪU TƯỢNG =====

    /** Mỗi frame cập nhật vị trí, trạng thái, AI. Lớp con BẮT BUỘC viết lại. */
    public abstract void update();

    /** Lớp con tự quyết định cách vẽ mình lên màn hình. */
    public abstract void render(Graphics g);

    // ===== VA CHẠM =====

    /** Hình chữ nhật bao quanh đối tượng, dùng cho CollisionManager. Lớp con có thể ghi đè (Player thu nhỏ vùng va chạm). */
    public Rectangle getBounds() {
        return new Rectangle(Math.round(x), Math.round(y), width, height);
    }

    public boolean intersects(GameObject other) {
        return getBounds().intersects(other.getBounds());
    }

    // ===== ANIMATION =====

    public void setAnimator(Animator a) { this.animator = a; }

    public Animator getAnimator() { return animator; }

    /** Gọi trong update() của lớp con để animation chạy tiếp. */
    protected void updateAnimation() {
        if (animator != null) animator.update();
    }

    /** Vẽ sprite hiện tại tại vị trí đối tượng. Trả false nếu chưa có sprite (lớp con tự vẽ hình tạm). */
    protected boolean drawSprite(Graphics g) {
        return animator != null && animator.draw(g, Math.round(x), Math.round(y));
    }

    // ===== TIỆN ÍCH =====

    /** Đánh dấu đối tượng đã bị hủy. */
    public void destroy() { this.isAlive = false; }

    public float getCenterX() { return x + width / 2f; }

    public float getCenterY() { return y + height / 2f; }

    /** true nếu đối tượng đã ra HẲN khỏi màn hình ở bất kỳ cạnh nào. */
    public boolean isOutOfScreen() {
        return x + width < 0 || x > GameConfig.SCREEN_WIDTH
                || y + height < 0 || y > GameConfig.SCREEN_HEIGHT;
    }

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
