package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import userinterface.GameFrame;

/**
 * LỚP GÀ BỊ TẨY NÃO (BrainwashedChicken) - Quái thường cơ bản nhất trong game.
 * Kế thừa: Enemy -> GameObject.
 * 
 * Đặc điểm:
 * - Xuất phát: Từ phía trên cùng màn hình (y <= 0) bay xuống.
 * - Quỹ đạo: Bay từ trên xuống kết hợp lượn sóng Sin nhẹ quanh trục X.
 * - Tấn công: Không chủ động bắn đạn (attackCooldown = 0).
 */
public class BrainwashedChicken extends Enemy {

    // ===== THUỘC TÍNH RIÊNG =====
    private float startX;       // Tọa độ X gốc khi sinh ra
    private float waveTimer;    // Biến đếm góc để tính sóng Sin
    private float amplitude;   // Biên độ lắc lư ngang (pixels)
    private float frequency;   // Tần số dao động sóng Sin

    /**
     * Constructor xuất hiện từ mép trên cùng màn hình.
     * @param x Tọa độ X xuất hiện ở phía trên màn hình
     */
    public BrainwashedChicken(float x) {
        this(x, -40); // Mặc định xuất hiện ngay trên mép trên màn hình
    }

    /**
     * Constructor với tọa độ tùy chọn (thường đặt y <= 0).
     * @param x Tọa độ X ban đầu
     * @param y Tọa độ Y ban đầu
     */
    public BrainwashedChicken(float x, float y) {
        // x, y, width=40, height=40, speed=2.0f, hp=25, damage=10, rewardExp=10, rewardGold=5, attackCooldown=0
        super(x, y, 40, 40, 2.0f, 25, 10, 10, 5, 0);
        this.startX = x;
        this.waveTimer = 0.0f;
        this.amplitude = 35.0f;
        this.frequency = 0.05f;
    }

    /**
     * Constructor tùy biến nâng cao (dùng cho các màn chơi độ khó cao).
     */
    public BrainwashedChicken(float x, float y, float speed, int hp, float amplitude, float frequency) {
        super(x, y, 40, 40, speed, hp, 10, 10, 5, 0);
        this.startX = x;
        this.waveTimer = 0.0f;
        this.amplitude = amplitude;
        this.frequency = frequency;
    }

    // ===== PHƯƠNG THỨC =====

    /**
     * Cập nhật vị trí mỗi khung hình:
     * - Trục Y: tịnh tiến đều từ trên màn hình xuống dưới.
     * - Trục X: dao động điều hòa theo hàm sin quanh vị trí startX.
     */
    @Override
    public void update() {
        if (!isAlive) return;

        // Di chuyển từ trên xuống dưới
        y += speed;

        // Lượn sóng ngang theo trục X
        waveTimer += frequency;
        x = startX + (float) Math.sin(waveTimer) * amplitude;

        // Đảm bảo cập nhật timer tấn công
        updateAttackTimer();

        // Tự hủy khi bay vượt khỏi đáy màn hình
        if (y > GameFrame.SCREEN_HEIGHT || isOutOfScreen()) {
            destroy();
        }
    }

    /**
     * Vẽ Gà bị tẩy não lên màn hình.
     * Hiện tại vẽ khối màu đơn giản để nhận diện; sau này sẽ thay thế bằng hình ảnh Sprite.
     */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        // TODO: Thay thế bằng hình ảnh Sprite khi nạp tài nguyên:
        // g.drawImage(sprite, (int) x, (int) y, width, height, null);

        // Khối màu tím đặc trưng nhận diện tạm thời
        g.setColor(new Color(160, 80, 200));
        g.fillOval((int) x, (int) y, width, height);

        // Vẽ thanh máu (nếu được kích hoạt)
        drawHealthBar(g);
    }

    /**
     * Gà bị tẩy não là quái thường cơ bản, không có chiêu tấn công tầm xa.
     */
    @Override
    public void attack() {
        // NOTE: Gà bị tẩy não chỉ gây sát thương va chạm (kamikaze), không bắn đạn quái.
    }

    /**
     * Tỉ lệ rơi vật phẩm khi bị tiêu diệt.
     */
    @Override
    public void dropItem() {
        // TODO: Khi có hệ thống Item:
        // - 30% rơi Thóc (Paddy) để hồi máu
        // - 50% rơi Xu (Coin)
    }

    // ===== GETTER / SETTER =====
    public float getAmplitude() { return amplitude; }
    public void setAmplitude(float amplitude) { this.amplitude = amplitude; }

    public float getFrequency() { return frequency; }
    public void setFrequency(float frequency) { this.frequency = frequency; }
}
