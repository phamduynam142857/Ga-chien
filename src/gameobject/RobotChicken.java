package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import userinterface.GameFrame;

/**
 * LỚP GÀ ROBOT (RobotChicken) - Quái cơ giới, đóng vai trò Tanker / Pháo đài bay.
 * Kế thừa: Enemy -> GameObject.
 * 
 * Đặc điểm:
 * - Xuất phát: Từ phía trên cùng màn hình (y <= 0) bay xuống.
 * - Giáp thép kiên cố, lượng máu dày nhất trong nhóm quái thường (120 HP).
 * - Di chuyển: Bay từ trên xuống chốt chặn tại một độ cao cố định (targetY),
 *   sau đó tuần tra qua lại theo chiều ngang màn hình.
 * - Tấn công: Bắn hỏa lực tầm xa liên tục (laser / đạn năng lượng kép).
 * - Hiển thị thanh máu mini trên đầu do có lượng máu lớn.
 */
public class RobotChicken extends Enemy {

    // ===== THUỘC TÍNH RIÊNG =====
    private float targetY;           // Độ cao dừng lại để tuần tra
    private boolean reachedTargetY;  // Đã bay đến vị trí chốt chặn hay chưa
    private int patrolDirection;     // Hướng tuần tra (+1: sang phải, -1: sang trái)

    /**
     * Constructor xuất hiện từ mép trên cùng màn hình.
     * @param x Tọa độ X xuất hiện ở phía trên màn hình
     */
    public RobotChicken(float x) {
        this(x, -55); // Mặc định xuất hiện ngay trên mép trên màn hình
    }

    /**
     * Constructor mặc định cho Gà Robot.
     * @param x Tọa độ X ban đầu
     * @param y Tọa độ Y ban đầu (thường sinh ở ngoài mép trên màn hình: y <= 0)
     */
    public RobotChicken(float x, float y) {
        // x, y, width=55, height=55, speed=1.5f, hp=120, damage=25, rewardExp=40, rewardGold=25, attackCooldown=90
        super(x, y, 55, 55, 1.5f, 120, 25, 40, 25, 90);
        this.targetY = 80.0f; // Vị trí chốt chặn ở 1/5 phía trên màn hình
        this.reachedTargetY = false;
        this.patrolDirection = 1;
        this.showHealthBar = true; // Hiện thanh máu vì là quái trâu
    }

    /**
     * Constructor cho phép tùy biến độ cao tuần tra.
     */
    public RobotChicken(float x, float y, float targetY) {
        super(x, y, 55, 55, 1.5f, 120, 25, 40, 25, 90);
        this.targetY = targetY;
        this.reachedTargetY = false;
        this.patrolDirection = 1;
        this.showHealthBar = true;
    }

    // ===== PHƯƠNG THỨC =====

    /**
     * Cập nhật vị trí mỗi khung hình:
     * - Giai đoạn 1 (Chưa đến targetY): bay thẳng từ trên mép màn hình xuống dưới.
     * - Giai đoạn 2 (Đã đến targetY): dừng bay xuống, chuyển sang tuần tra ngang qua lại.
     */
    @Override
    public void update() {
        if (!isAlive) return;

        if (!reachedTargetY) {
            // Bay từ mép trên màn hình xuống điểm chốt
            y += speed;
            if (y >= targetY) {
                y = targetY;
                reachedTargetY = true;
            }
        } else {
            // Tuần tra qua lại theo chiều ngang
            x += patrolDirection * speed;

            // Đổi hướng khi chạm mép trái
            if (x <= 20) {
                x = 20;
                patrolDirection = 1;
            }
            // Đổi hướng khi chạm mép phải
            else if (x + width >= GameFrame.SCREEN_WIDTH - 20) {
                x = GameFrame.SCREEN_WIDTH - 20 - width;
                patrolDirection = -1;
            }
        }

        // Đếm nhịp hỏa lực
        updateAttackTimer();
    }

    /**
     * Tấn công: Xả đạn kép / laser công nghệ cao nhắm về phía Player.
     */
    @Override
    public void attack() {
        // =========================================================================
        // NOTE: CHƯA VIẾT ENEMYBULLET - ĐỂ TRỐNG THEO YÊU CẦU
        // TODO: Khi tạo lớp EnemyBullet, thêm logic bắn hỏa lực kép/laser tại đây:
        // =========================================================================
    }

    /**
     * Vẽ Gà Robot lên màn hình.
     * Hiện tại vẽ khối màu đơn giản để nhận diện; sau này sẽ thay thế bằng hình ảnh Sprite.
     */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        // TODO: Thay thế bằng hình ảnh Sprite khi nạp tài nguyên:
        // g.drawImage(sprite, (int) x, (int) y, width, height, null);

        // Khối màu xám kim loại nhận diện tạm thời
        g.setColor(new Color(110, 115, 125));
        g.fillRoundRect((int) x, (int) y, width, height, 10, 10);

        // Vẽ thanh máu (hiện thanh máu vì là quái trâu)
        drawHealthBar(g);
    }

    /**
     * Rơi vật phẩm khi tiêu diệt: quái hiếm có tỉ lệ rơi đồ xịn cao.
     */
    @Override
    public void dropItem() {
        // TODO: Khi có hệ thống Item:
        // - 30% rơi Khiên rơm (Straw Shield)
        // - 25% rơi Sâu đỏ (Red Worm) tăng sức mạnh
        // - 70% rơi lượng Xu lớn
    }

    // ===== GETTER / SETTER =====
    public float getTargetY() { return targetY; }
    public void setTargetY(float targetY) { this.targetY = targetY; }

    public boolean isReachedTargetY() { return reachedTargetY; }

    public int getPatrolDirection() { return patrolDirection; }
    public void setPatrolDirection(int patrolDirection) { this.patrolDirection = patrolDirection; }
}
