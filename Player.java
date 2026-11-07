package gameobject;

import userinterface.GameFrame;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.List;

/**
 * Lớp đại diện cho người chơi (Player), kế thừa từ GameObject.
 * Quản lý các chỉ số sinh tồn, vũ khí duy nhất trong màn chơi, hệ thống nâng cấp và di chuyển chéo.
 */
public class Player extends GameObject {

    // --- Các thuộc tính (Fields) ---
    private int hp;                    // Lượng máu hiện tại của người chơi
    private int maxHp;                 // Lượng máu tối đa của người chơi
    private int level;                 // Cấp độ hiện tại của người chơi
    private int exp;                   // Điểm kinh nghiệm tích lũy từ việc tiêu diệt kẻ địch
    private int maxExp;                // Điểm kinh nghiệm cần thiết để đạt cấp tiếp theo
    private int gold;                  // Số lượng xu vàng thu thập được
    private Weapon weapon;             // Vũ khí duy nhất được trang bị trong màn chơi hiện tại
    private UpgradeSystem upgradeSystem; // Hệ thống nâng cấp duy nhất (chỉ số sức mạnh, tốc độ)

    // --- Cờ hiệu trạng thái di chuyển chéo ---
    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    /**
     * Hàm khởi tạo Player, nhận các tham số cơ bản kế thừa từ GameObject (x, y, width, height, speed).
     * @param x Tọa độ ban đầu theo trục X
     * @param y Tọa độ ban đầu theo trục Y
     * @param width Chiều rộng hiển thị của nhân vật
     * @param height Chiều cao hiển thị của nhân vật
     * @param speed Tốc độ di chuyển cơ bản của nhân vật
     */
    public Player(float x, float y, int width, int height, float speed) {
        super(x, y, width, height, speed); // GameObject đã gán x, y, width, height, speed và isAlive = true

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
     * Cập nhật vị trí di chuyển theo phím bấm, giới hạn khung hình và trạng thái vũ khí.
     * Vũ khí bám theo nhân vật và tự bắn liên tục theo fireRate (không cần bấm nút bắn).
     */
    @Override
    public void update() {
        if (!isAlive) return;

        // Xử lý di chuyển độc lập giúp nhân vật di chuyển chéo mượt mà
        if (movingUp)    y -= speed;
        if (movingDown)  y += speed;
        if (movingLeft)  x -= speed;
        if (movingRight) x += speed;

        // Giới hạn tọa độ Player trong khung hình; bên phải chừa chỗ cho vũ khí đứng cạnh nhân vật
        int reserved = (weapon != null) ? weapon.getReservedWidth() : 0;
        if (x < 0) x = 0;
        if (x > GameFrame.SCREEN_WIDTH - width - reserved) x = GameFrame.SCREEN_WIDTH - width - reserved;
        if (y < 30) y = 30;
        if (y > GameFrame.SCREEN_HEIGHT - height) y = GameFrame.SCREEN_HEIGHT - height;

        // Vũ khí đi theo nhân vật (đặt SAU khi đã chốt vị trí) rồi tự bắn khi đủ chu kỳ
        if (weapon != null) {
            weapon.followOwner(this);
            weapon.update();
        }
    }

    /**
     * Vẽ hình ảnh (sprite) nhân vật, vũ khí bên cạnh và thanh máu (HP bar) lên màn hình game.
     * @param g Đối tượng đồ họa Graphics dùng để vẽ
     */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        // Vẽ tạm nhân vật bằng hình chữ nhật màu vàng
        g.setColor(Color.YELLOW);
        g.fillRect((int) x, (int) y, width, height);

        // Vẽ vũ khí đang cầm, đứng bên cạnh nhân vật
        if (weapon != null) {
            weapon.render(g);
        }

        // Vẽ thanh máu (HP Bar) phía trên đầu Player
        g.setColor(Color.RED);
        g.fillRect((int) x, (int) y - 10, width, 5);
        g.setColor(Color.GREEN);
        int currentHpWidth = (int) (((double) hp / maxHp) * width);
        g.fillRect((int) x, (int) y - 10, currentHpWidth, 5);
    }

    /**
     * Trả về vùng hình chữ nhật va chạm (đã thu nhỏ biên độ nhẹ để chuẩn xác).
     * @return Rectangle khung va chạm của Player
     */
    @Override
    public Rectangle getBounds() {
        int offset = 8;
        return new Rectangle((int) x + offset, (int) y + offset, width - (offset * 2), height - (offset * 2));
    }

    /**
     * Xử lý logic thay đổi tọa độ dựa trên phím điều hướng.
     * @param direction Hướng di chuyển
     */
    public void move(int direction) {
        // Phương thức hỗ trợ di chuyển theo hướng cơ bản
    }

    /**
     * Bắn thêm một lần bằng tay từ ĐẦU NÒNG của vũ khí (ví dụ cho kỹ năng đặc biệt).
     * Bình thường không cần gọi: vũ khí đã tự bắn liên tục trong update().
     * Vẫn tuân theo fireRate nên gọi dồn dập cũng không bắn nhanh hơn.
     */
    public void shoot() {
        if (!isAlive || weapon == null) return;
        weapon.shoot(weapon.getMuzzleX(), weapon.getMuzzleY());
    }

    /**
     * Lấy toàn bộ đạn vừa được vũ khí bắn ra rồi xóa khỏi vũ khí.
     * GamePanel gọi mỗi frame sau update() để thêm đạn vào danh sách đạn đang bay.
     * @return danh sách đạn mới (rỗng nếu chưa có vũ khí hoặc chưa tới lượt bắn)
     */
    public List<Projectile> pollProjectiles() {
        if (weapon == null) return Collections.emptyList();
        return weapon.pollProjectiles();
    }

    /**
     * Thiết lập vũ khí cố định cho người chơi trong màn chơi hiện tại (Mỗi màn một vũ khí).
     * Thường dùng: player.setWeapon(inventory.createSelectedWeapon());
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
     * Trừ lượng máu hiện tại khi nhận sát thương; kích hoạt trạng thái tử vong nếu máu về 0.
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
     * Hồi phục lượng máu cho nhân vật khi nhặt được vật phẩm hỗ trợ (như hạt thóc).
     * @param amount Lượng máu hồi phục
     */
    public void heal(int amount) {
        this.hp += amount;
        if (this.hp > maxHp) {
            this.hp = maxHp;
        }
    }

    /**
     * Cộng dồn điểm kinh nghiệm và tự động gọi hàm thăng cấp nếu đạt mốc.
     * @param amount Lượng EXP nhận được
     */
    public void gainExp(int amount) {
        this.exp += amount;
        if (this.exp >= maxExp) {
            levelUp();
        }
    }

    /**
     * Tăng cấp độ, nâng giới hạn máu tối đa và gia tăng chỉ số (Nội bộ).
     */
    private void levelUp() {
        this.level++;
        this.exp -= maxExp;
        this.maxExp = (int) (maxExp * 1.2);
        this.maxHp += 20;
        this.hp = maxHp;
    }

    /**
     * Cộng thêm xu vàng khi người chơi nhặt được vật phẩm thưởng.
     * @param amount Số lượng vàng cộng thêm
     */
    public void addGold(int amount) {
        this.gold += amount;
    }

    /**
     * Trừ vàng khi mua vũ khí / nâng cấp ở cửa hàng.
     * Việc kiểm tra đủ tiền do WeaponInventory làm trước (ném NotEnoughCoinException),
     * nên ở đây chỉ chặn trường hợp gọi sai.
     * @param amount Số vàng cần trừ
     */
    public void spendGold(int amount) {
        if (amount < 0 || amount > gold) {
            throw new IllegalArgumentException("Không thể trừ " + amount + " xu (đang có " + gold + ")");
        }
        this.gold -= amount;
    }

    /**
     * Áp dụng các mốc nâng cấp tổng quát cho nhân vật qua giao diện/hệ thống chung.
     */
    public void applyUpgrade() {
        if (upgradeSystem != null) {
            // Thực hiện logic nâng cấp tổng quát chỉ số qua cửa hàng hoặc điểm kinh nghiệm
        }
    }

    /**
     * Xử lý khi người chơi nhặt được ngôi sao tăng cấp vũ khí trong ván đấu:
     * - Tăng cấp độ tạm thời cho vũ khí hiện tại của màn chơi (tối đa Weapon.MAX_MATCH_LEVEL = 5 cấp).
     * - Cấp độ này được giữ nguyên đến hết màn chơi và sẽ được reset khi sang màn mới
     *   (vì mỗi màn tạo vũ khí mới từ WeaponInventory).
     * @return true nếu nâng được, false nếu chưa có vũ khí hoặc đã đạt cấp tối đa của màn
     */
    public boolean applyTemporaryWeaponUpgrade() {
        return weapon != null && weapon.upgrade();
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
    public UpgradeSystem getUpgradeSystem() { return upgradeSystem; }
}
