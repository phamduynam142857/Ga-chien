package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/**
 * Lớp đại diện cho người chơi (Player), kế thừa từ GameObject[cite: 6].
 * Quản lý các chỉ số sinh tồn, vũ khí duy nhất trong màn chơi, hệ thống nâng cấp và di chuyển chéo.
 */
public class Player extends GameObject {

    // --- Các thuộc tính (Fields)[cite: 6] ---
    private int hp;                    // Lượng máu hiện tại của người chơi[cite: 6]
    private int maxHp;                 // Lượng máu tối đa của người chơi[cite: 6]
    private int level;                 // Cấp độ hiện tại của người chơi[cite: 6]
    private int exp;                   // Điểm kinh nghiệm tích lũy từ việc tiêu diệt kẻ địch[cite: 6]
    private int maxExp;                // Điểm kinh nghiệm cần thiết để đạt cấp tiếp theo[cite: 6]
    private int gold;                  // Số lượng xu vàng thu thập được[cite: 6]
    private Weapon weapon;             // Vũ khí duy nhất được trang bị trong màn chơi hiện tại
    private UpgradeSystem upgradeSystem; // Hệ thống nâng cấp duy nhất (chỉ số sức mạnh, tốc độ)[cite: 6]

    // --- Cờ hiệu trạng thái di chuyển chéo ---
    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    /**
     * Hàm khởi tạo Player, nhận các tham số cơ bản kế thừa từ GameObject (x, y, width, height, speed)[cite: 5].
     * @param x Tọa độ ban đầu theo trục X
     * @param y Tọa độ ban đầu theo trục Y
     * @param width Chiều rộng hiển thị của nhân vật
     * @param height Chiều cao hiển thị của nhân vật
     * @param speed Tốc độ di chuyển cơ bản của nhân vật
     */
    public Player(float x, float y, int width, int height, float speed) {
        super(); // Khởi tạo lớp cha GameObject
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.isAlive = true;

        // Khởi tạo các chỉ số sinh tồn và tài nguyên ban đầu
        this.maxHp = 100;
        this.hp = this.maxHp;
        this.level = 1;
        this.exp = 0;
        this.maxExp = 100;
        this.gold = 0;

        this.upgradeSystem = new UpgradeSystem(); // Khởi tạo hệ thống nâng cấp chung
    }

    /**
     * Cập nhật vị trí di chuyển theo phím bấm, trạng thái vũ khí và giới hạn khung hình[cite: 7].
     */
    @Override
    public void update() {
        if (!isAlive) return;

        // Xử lý di chuyển độc lập giúp nhân vật di chuyển chéo mượt mà
        if (movingUp)    y -= speed;
        if (movingDown)  y += speed;
        if (movingLeft)  x -= speed;
        if (movingRight) x += speed;

        // Giới hạn tọa độ Player trong khung hình màn hình (Giả định kích thước 1000x600)
        if (x < 0) x = 0;
        if (x > 1000 - width) x = 1000 - width;
        if (y < 30) y = 30;
        if (y > 600 - height) y = 600 - height;

        // Cập nhật trạng thái của vũ khí hiện tại trong màn chơi
        if (weapon != null) {
            weapon.update();
        }
    }

    /**
     * Vẽ hình ảnh (sprite) nhân vật và thanh máu (HP bar) lên màn hình game[cite: 7].
     * @param g Đối tượng đồ họa Graphics dùng để vẽ
     */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        // Vẽ tạm nhân vật bằng hình chữ nhật màu vàng
        g.setColor(Color.YELLOW);
        g.fillRect((int) x, (int) y, width, height);

        // Vẽ thanh máu (HP Bar) phía trên đầu Player
        g.setColor(Color.RED);
        g.fillRect((int) x, (int) y - 10, width, 5);
        g.setColor(Color.GREEN);
        int currentHpWidth = (int) (((double) hp / maxHp) * width);
        g.fillRect((int) x, (int) y - 10, currentHpWidth, 5);
    }

    /**
     * Trả về vùng hình chữ nhật va chạm (đã thu nhỏ biên độ nhẹ để chuẩn xác)[cite: 7].
     * @return Rectangle khung va chạm của Player
     */
    @Override
    public Rectangle getBounds() {
        int offset = 8;
        return new Rectangle((int) x + offset, (int) y + offset, width - (offset * 2), height - (offset * 2));
    }

    /**
     * Xử lý logic thay đổi tọa độ dựa trên phím điều hướng[cite: 7].
     * @param direction Hướng di chuyển
     */
    public void move(int direction) {
        // Phương thức hỗ trợ di chuyển theo hướng cơ bản
    }

    /**
     * Kích hoạt hành động bắn đạn của vũ khí duy nhất được trang bị trong màn chơi[cite: 7].
     */
    public void shoot() {
        if (!isAlive || weapon == null) return;
        weapon.shoot(this.x, this.y);
    }

    /**
     * Thiết lập vũ khí cố định cho người chơi trong màn chơi hiện tại (Mỗi màn một vũ khí).
     * @param weapon Đối tượng vũ khí của màn chơi
     */
    public void setWeapon(Weapon weapon) {
        this.weapon = weapon;
    }

    /**
     * Lấy thông tin vũ khí đang sử dụng trong màn.
     * @return Weapon hiện tại
     */
    public Weapon getWeapon() {
        return weapon;
    }

    /**
     * Trừ lượng máu hiện tại khi nhận sát thương; kích hoạt trạng thái tử vong nếu máu về 0[cite: 7].
     * @param damage Lượng sát thương nhận vào
     */
    public void takeDamage(int damage) {
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.isAlive = false;
        }
    }

    /**
     * Hồi phục lượng máu cho nhân vật khi nhặt được vật phẩm hỗ trợ (như hạt thóc)[cite: 7].
     * @param amount Lượng máu hồi phục
     */
    public void heal(int amount) {
        this.hp += amount;
        if (this.hp > maxHp) {
            this.hp = maxHp;
        }
    }

    /**
     * Cộng dồn điểm kinh nghiệm và tự động gọi hàm thăng cấp nếu đạt mốc[cite: 7, 8].
     * @param amount Lượng EXP nhận được
     */
    public void gainExp(int amount) {
        this.exp += amount;
        if (this.exp >= maxExp) {
            levelUp();
        }
    }

    /**
     * Tăng cấp độ, nâng giới hạn máu tối đa và gia tăng chỉ số (Nội bộ)[cite: 8].
     */
    private void levelUp() {
        this.level++;
        this.exp -= maxExp;
        this.maxExp = (int) (maxExp * 1.2);
        this.maxHp += 20;
        this.hp = maxHp;
    }

    /**
     * Cộng thêm xu vàng khi người chơi nhặt được vật phẩm thưởng[cite: 8].
     * @param amount Số lượng vàng cộng thêm
     */
    public void addGold(int amount) {
        this.gold += amount;
    }

    /**
     * Áp dụng các mốc nâng cấp tổng quát cho nhân vật qua giao diện/hệ thống chung[cite: 8].
     */
    public void applyUpgrade() {
        if (upgradeSystem != null) {
            // Thực hiện logic nâng cấp tổng quát chỉ số qua cửa hàng hoặc điểm kinh nghiệm
        }
    }

    /**
     * Xử lý khi người chơi nhặt được ngôi sao tăng cấp vũ khí trong ván đấu:
     * - Tăng cấp độ tạm thời cho vũ khí hiện tại của màn chơi (tối đa cấp 5).
     * - Cấp độ này được giữ nguyên đến hết màn chơi và sẽ được reset khi sang màn mới.
     */
    public void applyTemporaryWeaponUpgrade() {
        if (weapon != null) {
            weapon.upgrade(); // Gọi hàm nâng cấp của vũ khí (đã được giới hạn cấp tối đa là 5)
        }
    }

    /**
     * Xử lý sự kiện nhấn phím xuống để bật cờ di chuyển chéo.
     * @param keyCode Mã phím được nhấn
     */
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_UP) movingUp = true;
        if (keyCode == KeyEvent.VK_S || keyCode == KeyEvent.VK_DOWN) movingDown = true;
        if (keyCode == KeyEvent.VK_A || keyCode == KeyEvent.VK_LEFT) movingLeft = true;
        if (keyCode == KeyEvent.VK_D || keyCode == KeyEvent.VK_RIGHT) movingRight = true;
    }

    /**
     * Xử lý sự kiện thả phím để tắt cờ di chuyển.
     * @param keyCode Mã phím được thả
     */
    public void keyReleased(int keyCode) {
        if (keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_UP) movingUp = false;
        if (keyCode == KeyEvent.VK_S || keyCode == KeyEvent.VK_DOWN) movingDown = false;
        if (keyCode == KeyEvent.VK_A || keyCode == KeyEvent.VK_LEFT) movingLeft = false;
        if (keyCode == KeyEvent.VK_D || keyCode == KeyEvent.VK_RIGHT) movingRight = false;
    }

    // --- Các phương thức Getter tiêu chuẩn ---
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getGold() { return gold; }
}