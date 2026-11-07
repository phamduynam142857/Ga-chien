package gameobject;

import java.awt.Graphics;
import java.awt.Rectangle;
import userinterface.GameFrame;
/**
 * Lớp trừu tượng cha của MỌI đối tượng trong game (Player, Enemy, Projectile, Item...).
 * Không thể tạo trực tiếp bằng "new GameObject(...)", chỉ tạo qua lớp con.
 */
public abstract class GameObject {

    /** Tọa độ hiện tại trên màn hình 2D. */
    protected float x, y;

    /** Kích thước đối tượng (dùng để vẽ và tính va chạm). */
    protected int width, height;

    /** Tốc độ di chuyển cơ bản. */
    protected float speed;

    /** true = đang hoạt động; false = đã chết/bị hủy, GamePanel sẽ xóa khỏi danh sách. */
    protected boolean isAlive;

    // ===== CONSTRUCTOR (BỔ SUNG) =====
    // Lớp con bắt buộc gọi super(...) ở dòng đầu tiên của constructor.
    public GameObject(float x, float y, int width, int height, float speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.isAlive = true; // mới tạo ra thì mặc định còn sống
    }

    // ===== II. PHƯƠNG THỨC =====

    /** Trừu tượng: mỗi frame cập nhật vị trí, trạng thái, AI. Lớp con BẮT BUỘC viết lại. */
    public abstract void update();

    /** Trừu tượng: lớp con tự quyết định cách vẽ mình lên màn hình. */
    public abstract void render(Graphics g);

    /**
     * Trả về hình chữ nhật bao quanh đối tượng, dùng cho CollisionManager.
     * Lớp con có thể ghi đè (Player thu nhỏ vùng va chạm).
     */
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    // ===== BỔ SUNG: getter/setter =====
    // Lớp khác (GamePanel, CollisionManager) không đọc được field protected nên cần các hàm này.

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

    // ===== BỔ SUNG: hàm tiện ích =====

    /** Đánh dấu đối tượng đã bị hủy. */
    public void destroy() {
        this.isAlive = false;
    }

    /** Tọa độ tâm theo trục X (sử dụng cho bắn đạn từ giữa người, vật phẩm rơi ra sau khi tiêu diệt cũng từ đây). */
    public float getCenterX() { return x + width / 2f; }

    /** Tọa độ tâm theo trục Y(tương tự getCenterX). */
    public float getCenterY() { return y + height / 2f; }

    /**
     * BỔ SUNG: true nếu đối tượng đã ra HẲN khỏi màn hình ở bất kỳ cạnh nào (trên/dưới/trái/phải).
     * Dùng cho đạn (bay mọi hướng): if (isOutOfScreen()) isAlive = false;
     */
    public boolean isOutOfScreen() {
        return x + width < 0 || x > GameFrame.SCREEN_WIDTH
                || y + height < 0 || y > GameFrame.SCREEN_HEIGHT;
    }

    /** Kiểm tra va chạm với một đối tượng khác. */
    public boolean intersects(GameObject other) {
        return getBounds().intersects(other.getBounds());
    }
}