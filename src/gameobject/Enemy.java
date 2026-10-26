package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * LỚP QUÁI CHUNG (abstract). Kế thừa GameObject.
 * Chứa những thứ MỌI loại quái đều có. Từng loại quái cụ thể (BasicEnemy, ZigzagEnemy,
 * ShooterEnemy...) kế thừa lớp này và tự viết lại update() theo cách di chuyển riêng.
 */
public abstract class Enemy extends GameObject {

    // ===== I. THUỘC TÍNH =====
    private int hp;          // máu hiện tại
    private int maxHp;       // máu tối đa khi khởi tạo
    private int damage;      // sát thương gây ra khi va chạm người chơi
    private int rewardExp;   // exp thưởng cho người chơi khi bị tiêu diệt
    private int rewardGold;  // vàng rơi ra khi bị tiêu diệt

    // BỔ SUNG: bộ đếm để attack() không bắn mỗi frame (lớp con dùng qua updateAttackTimer())
    private int attackCooldown;  // số frame giữa 2 lần tấn công (0 = không tấn công)
    private int attackTimer = 0;

    // ===== CONSTRUCTOR (BỔ SUNG) =====
    // Lớp con truyền chỉ số riêng của mình vào đây qua super(...)
    public Enemy(float x, float y, int width, int height, float speed,
                 int hp, int damage, int rewardExp, int rewardGold, int attackCooldown) {
        super(x, y, width, height, speed);
        this.hp = hp;
        this.maxHp = hp;           // maxHp = hp lúc mới sinh ra
        this.damage = damage;
        this.rewardExp = rewardExp;
        this.rewardGold = rewardGold;
        this.attackCooldown = attackCooldown;
    }

    // ===== II. PHƯƠNG THỨC =====

    /**
     * Lớp con BẮT BUỘC tự viết: quỹ đạo di chuyển riêng của từng loại quái.
     * Trong update() của lớp con: gọi updateAttackTimer() và checkOffScreen().
     */
    @Override
    public abstract void update();

    /** Vẽ quái và thanh máu nhỏ. Lớp con có thể ghi đè để đổi màu/sprite. */
    @Override
    public void render(Graphics g) {
        // TODO: thay hình vuông bằng sprite khi có ảnh
        g.setColor(Color.RED);
        g.fillRect((int) x, (int) y, width, height);
        drawHealthBar(g);
    }

    /** Vùng va chạm của quái (dùng đúng kích thước đối tượng). */
    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    /** Trúng đạn: trừ máu; về 0 thì isAlive = false. */
    public void takeDamage(int damage) {
        hp -= damage;
        if (hp <= 0) {
            hp = 0;
            isAlive = false;
            // GHI CHÚ: dropItem() nên do CollisionManager/GamePanel gọi khi phát hiện quái chết,
            // để lớp quản lý nhận được Item và thêm vào danh sách vật phẩm.
        }
    }

    /** Tấn công/bắn đạn về phía người chơi. Mặc định không làm gì; lớp con tấn công được thì ghi đè. */
    public void attack() {
        // TODO: cần lớp Projectile và nơi chứa đạn của địch.
        // Gợi ý: trả về Projectile, hoặc truyền GameWorld/ObjectManager vào hàm.
    }

    /** Rơi vật phẩm ngẫu nhiên khi chết. */
    public void dropItem() {
        // TODO: cần lớp Item (các lớp con là các item).
        // Gợi ý: random 0-100, nếu < 30 thì tạo Item tại (getCenterX(), getCenterY()).
    }

    // ===== BỔ SUNG: hàm hỗ trợ cho lớp con =====

    /** Đếm frame; đủ attackCooldown thì tự gọi attack(). Lớp con gọi mỗi frame trong update(). */
    protected void updateAttackTimer() {
        if (attackCooldown <= 0) return;   // quái không tấn công
        attackTimer++;
        if (attackTimer >= attackCooldown) {
            attackTimer = 0;
            attack();
        }
    }

    /** Vẽ thanh máu nhỏ phía trên quái. */
    protected boolean showHealthBar = false;   // mặc định ẩn

    protected void drawHealthBar(Graphics g) {
        if(!showHealthBar) return;
        //Lớp boss chỉ cần đặt showHealthBar = true; trong constructor.
        //Khi đó các lớp quái thường vẫn gọi drawHealthBar(g) mà không vẽ gì.
        int barHeight = 4;
        int barY = (int) y - 6;
        g.setColor(Color.DARK_GRAY);
        g.fillRect((int) x, barY, width, barHeight);
        g.setColor(Color.GREEN);
        g.fillRect((int) x, barY, (int) (width * ((float) hp / maxHp)), barHeight);
    }

    // ===== BỔ SUNG: getter =====
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getDamage() { return damage; }
    public int getRewardExp() { return rewardExp; }
    public int getRewardGold() { return rewardGold; }
}