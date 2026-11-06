package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import userinterface.GameFrame;

/**
 * LỚP VỊT LÍNH (SoldierDuck) - Quái cơ động, mang phong cách lính chiến.
 * Kế thừa: Enemy -> GameObject.
 * 
 * Đặc điểm:
 * - Xuất phát: Từ phía trên cùng màn hình (y <= 0) bay xuống.
 * - Quỹ đạo: Di chuyển theo đường Zigzag (đổi hướng ngang khi chạm mép màn hình và hạ thấp dần độ cao).
 * - Tấn công: Định kỳ thả trứng/bắn đạn hướng về người chơi.
 */
public class SoldierDuck extends Enemy {

    // ===== THUỘC TÍNH RIÊNG =====
    private int directionX;          // Hướng di chuyển ngang (+1: sang phải, -1: sang trái)
    private float horizontalSpeed;   // Tốc độ di chuyển ngang

    /**
     * Constructor xuất hiện từ mép trên cùng màn hình.
     * @param x Tọa độ X xuất hiện ở phía trên màn hình
     */
    public SoldierDuck(float x) {
        this(x, -45); // Mặc định xuất hiện ngay trên mép trên màn hình
    }

    /**
     * Constructor mặc định cho Vịt lính với tọa độ ban đầu.
     * @param x Tọa độ X ban đầu
     * @param y Tọa độ Y ban đầu (thường <= 0)
     */
    public SoldierDuck(float x, float y) {
        // x, y, width=45, height=45, speed=1.8f (tốc độ hạ độ cao), hp=50, damage=15, rewardExp=20, rewardGold=12, attackCooldown=120
        super(x, y, 45, 45, 1.8f, 50, 15, 20, 12, 120);
        this.directionX = 1;
        this.horizontalSpeed = 3.0f;
    }

    /**
     * Constructor tùy biến hướng xuất phát và vận tốc.
     */
    public SoldierDuck(float x, float y, int directionX, float horizontalSpeed) {
        super(x, y, 45, 45, 1.8f, 50, 15, 20, 12, 120);
        this.directionX = directionX;
        this.horizontalSpeed = horizontalSpeed;
    }

    // ===== PHƯƠNG THỨC =====

    /**
     * Cập nhật vị trí mỗi khung hình:
     * - Tịnh tiến từ trên xuống dưới theo trục Y.
     * - Di chuyển ngang theo directionX * horizontalSpeed.
     * - Khi chạm biên trái/phải màn hình: đảo chiều di chuyển ngang và hạ thấp xuống một nấc.
     */
    @Override
    public void update() {
        if (!isAlive) return;

        // Di chuyển ngang
        x += directionX * horizontalSpeed;

        // Tịnh tiến liên tục từ trên xuống dưới
        y += speed * 0.6f;

        // Bật ngược lại khi chạm mép trái màn hình
        if (x <= 10) {
            x = 10;
            directionX = 1;
            y += 20; // Hạ thấp độ cao thêm một nấc khi đổi hướng
        }
        // Bật ngược lại khi chạm mép phải màn hình
        else if (x + width >= GameFrame.SCREEN_WIDTH - 10) {
            x = GameFrame.SCREEN_WIDTH - 10 - width;
            directionX = -1;
            y += 20; // Hạ thấp độ cao thêm một nấc khi đổi hướng
        }

        // Đếm cooldown và kích hoạt attack() khi đến lượt
        updateAttackTimer();

        // Tự hủy nếu bay lọt khỏi đáy màn hình
        if (y > GameFrame.SCREEN_HEIGHT || isOutOfScreen()) {
            destroy();
        }
    }

    /**
     * Tấn công: Thả trứng nổ hoặc bắn đạn thẳng xuống người chơi.
     */
    @Override
    public void attack() {
        // =========================================================================
        // NOTE: CHƯA VIẾT ENEMYBULLET - ĐỂ TRỐNG
        // TODO: Khi tạo lớp EnemyBullet, thêm logic khởi tạo đạn quái tại đây:
        // =========================================================================
    }

    /**
     * Vẽ Vịt lính lên màn hình.
     * Hiện tại vẽ khối màu đơn giản để nhận diện; sau này sẽ thay thế bằng hình ảnh Sprite.
     */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        // TODO: Thay thế bằng hình ảnh Sprite khi nạp tài nguyên:
        // g.drawImage(sprite, (int) x, (int) y, width, height, null);

        // Khối màu vàng đặc trưng nhận diện tạm thời
        g.setColor(new Color(255, 215, 0));
        g.fillOval((int) x, (int) y, width, height);

        // Vẽ thanh máu (nếu được kích hoạt)
        drawHealthBar(g);
    }

    /**
     * Rơi vật phẩm khi bị tiêu diệt.
     */
    @Override
    public void dropItem() {
        // TODO: Khi có hệ thống Item:
        // - 40% rơi Xu (Coin)
        // - 20% rơi Thóc (Paddy)
    }

    // ===== GETTER / SETTER =====
    public int getDirectionX() { return directionX; }
    public void setDirectionX(int directionX) { this.directionX = directionX; }

    public float getHorizontalSpeed() { return horizontalSpeed; }
    public void setHorizontalSpeed(float horizontalSpeed) { this.horizontalSpeed = horizontalSpeed; }
}
