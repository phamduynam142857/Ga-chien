package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import userinterface.GameFrame;

/**
 * LỚP LÍNH ƯNG (Eagle) - Quái sát thủ trên không.
 * Kế thừa: Enemy -> GameObject.
 * 
 * Đặc điểm:
 * - Xuất phát: Từ góc trên cùng màn hình (y <= 0) bay xuống.
 * - Tốc độ nhanh (speed = 4.0f), máu mỏng (35 HP).
 * - Quỹ đạo di chuyển: Di chuyển theo HÌNH VÒNG CUNG (Curved Arc Swoop).
 *   Lính ưng uốn lượn theo từng cung tròn/elip từ góc trên màn hình bổ nhào xuống,
 *   kết hợp tịnh tiến đều xuống dưới qua đáy màn hình.
 * - Tấn công: Bắn đạn lông vũ sắc nhọn khi đang quét qua tầm ngắm.
 */
public class Eagle extends Enemy {

    // ===== THUỘC TÍNH QUỸ ĐẠO HÌNH VÒNG CUNG =====
    private float arcCenterX;       // Tọa độ X tâm vòng cung
    private float arcCenterY;       // Tọa độ Y tâm vòng cung
    private float radiusX;          // Bán kính ngang (độ rộng vòng cung)
    private float radiusY;          // Bán kính dọc (độ sâu bổ nhào)
    private float angle;            // Góc lượng giác hiện tại (radian)
    private float angularSpeed;     // Tốc độ quét góc (rad/frame)
    private int sweepDirection;     // Chiều quét (+1: trái sang phải, -1: phải sang trái)
    private float verticalDrift;    // Tốc độ tịnh tiến của tâm vòng cung từ trên xuống

    /**
     * Constructor xuất hiện từ góc trên cùng màn hình.
     * @param startX Vị trí X xuất phát (thường ở góc trên trái hoặc góc trên phải)
     */
    public Eagle(float startX) {
        this(startX, -36); // Mặc định xuất hiện ngay trên mép trên màn hình
    }

    /**
     * Constructor với tọa độ tùy chọn ban đầu (thường đặt y <= 0).
     * @param startX Tọa độ X ban đầu
     * @param startY Tọa độ Y ban đầu (<= 0)
     */
    public Eagle(float startX, float startY) {
        // startX, startY, width=50, height=36, speed=4.0f, hp=35, damage=20, rewardExp=30, rewardGold=18, attackCooldown=100
        super(startX, startY, 50, 36, 4.0f, 35, 20, 30, 18, 100);

        this.radiusX = 140.0f;       // Độ rộng vòng cung
        this.radiusY = 100.0f;       // Độ sâu bổ nhào của vòng cung
        this.angularSpeed = 0.045f;  // Tốc độ lượn vòng cung
        this.verticalDrift = 1.8f;   // Tịnh tiến liên tục từ trên xuống dưới

        // Tự động thiết lập hướng vòng cung dựa trên vị trí xuất phát ở góc trên:
        // - Xuất phát từ góc trên trái: lượn vòng cung từ trái sang phải
        // - Xuất phát từ góc trên phải: lượn vòng cung từ phải sang trái
        if (startX < GameFrame.SCREEN_WIDTH / 2f) {
            this.sweepDirection = 1;
            this.angle = 0.0f;
            this.arcCenterX = startX + radiusX;
            this.arcCenterY = startY;
        } else {
            this.sweepDirection = -1;
            this.angle = 0.0f;
            this.arcCenterX = startX - radiusX;
            this.arcCenterY = startY;
        }
    }

    /**
     * Constructor tùy biến các thông số vòng cung nâng cao.
     */
    public Eagle(float startX, float startY, float radiusX, float radiusY, int sweepDirection) {
        super(startX, startY, 50, 36, 4.0f, 35, 20, 30, 18, 100);
        this.radiusX = radiusX;
        this.radiusY = radiusY;
        this.sweepDirection = (sweepDirection >= 0) ? 1 : -1;
        this.angularSpeed = 0.045f;
        this.verticalDrift = 1.8f;
        this.angle = 0.0f;
        this.arcCenterX = (this.sweepDirection == 1) ? (startX + radiusX) : (startX - radiusX);
        this.arcCenterY = startY;
    }

    // ===== PHƯƠNG THỨC =====

    /**
     * Cập nhật vị trí DI CHUYỂN THEO HÌNH VÒNG CUNG TỪ TRÊN XUỐNG:
     * - Khi angle tăng từ 0 đến PI:
     *     sin(angle) tăng từ 0 -> 1 -> 0 (tạo độ cong uốn lượn xuống rồi vút lên)
     *     cos(angle) thay đổi theo chiều sweepDirection (quét ngang)
     * - Tâm vòng cung (arcCenterY) tịnh tiến đều xuống dưới (arcCenterY += verticalDrift).
     * - Khi quét hết 1 vòng cung (angle >= PI), tự động nối tiếp vòng cung tiếp theo.
     */
    @Override
    public void update() {
        if (!isAlive) return;

        // Tăng góc quay trên vòng cung
        angle += angularSpeed;

        // Tính tọa độ x, y theo phương trình tham số vòng cung
        if (sweepDirection == 1) {
            // Lượn từ trái sang phải
            x = arcCenterX - radiusX * (float) Math.cos(angle);
        } else {
            // Lượn từ phải sang trái
            x = arcCenterX + radiusX * (float) Math.cos(angle);
        }
        y = arcCenterY + radiusY * (float) Math.sin(angle);

        // Tâm vòng cung tịnh tiến từ trên màn hình xuống dưới
        arcCenterY += verticalDrift;

        // Sau khi hoàn thành một vòng cung (angle >= PI), tiếp tục chu kỳ vòng cung kế tiếp
        if (angle >= Math.PI) {
            angle = 0.0f;
            // Đảo chiều quét ngang và cập nhật tâm vòng cung mới
            sweepDirection = -sweepDirection;
            arcCenterX = (sweepDirection == 1) ? (x + radiusX) : (x - radiusX);
        }

        // Cập nhật bộ đếm tấn công
        updateAttackTimer();

        // Tự hủy khi đã bay vượt khỏi đáy màn hình
        if (y > GameFrame.SCREEN_HEIGHT || isOutOfScreen()) {
            destroy();
        }
    }

    /**
     * Tấn công: Bắn loạt lông vũ sắc nhọn (feather missiles).
     */
    @Override
    public void attack() {
        // =========================================================================
        // NOTE: CHƯA VIẾT ENEMYBULLET - ĐỂ TRỐNG THEO YÊU CẦU
        // TODO: Khi tạo lớp EnemyBullet, thêm logic bắn đạn lông vũ tại đây:
        // =========================================================================
    }

    /**
     * Vẽ Lính ưng lên màn hình.
     * Hiện tại vẽ khối màu đơn giản để nhận diện; sau này sẽ thay thế bằng hình ảnh Sprite.
     */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        // TODO: Thay thế bằng hình ảnh Sprite khi nạp tài nguyên:
        // g.drawImage(sprite, (int) x, (int) y, width, height, null);

        // Khối màu nâu hung đại bàng nhận diện tạm thời
        g.setColor(new Color(139, 69, 19));
        g.fillOval((int) x, (int) y, width, height);

        // Vẽ thanh máu (nếu được kích hoạt)
        drawHealthBar(g);
    }

    /**
     * Rơi vật phẩm khi tiêu diệt.
     */
    @Override
    public void dropItem() {
        // TODO: Khi có hệ thống Item:
        // - 35% rơi Ngôi sao (Star)
        // - 40% rơi Xu (Coin)
    }

    // ===== GETTER / SETTER QUỸ ĐẠO VÒNG CUNG =====
    public float getRadiusX() { return radiusX; }
    public void setRadiusX(float radiusX) { this.radiusX = radiusX; }

    public float getRadiusY() { return radiusY; }
    public void setRadiusY(float radiusY) { this.radiusY = radiusY; }

    public float getAngle() { return angle; }
    public void setAngle(float angle) { this.angle = angle; }

    public float getAngularSpeed() { return angularSpeed; }
    public void setAngularSpeed(float angularSpeed) { this.angularSpeed = angularSpeed; }

    public int getSweepDirection() { return sweepDirection; }
    public void setSweepDirection(int sweepDirection) { this.sweepDirection = sweepDirection; }
}
