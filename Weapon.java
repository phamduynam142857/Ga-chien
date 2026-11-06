package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp VŨ KHÍ. Kế thừa GameObject.
 * Mỗi màn chơi người chơi chỉ cầm TỐI ĐA 1 vũ khí (đã chọn sẵn từ kho trước khi vào màn).
 * Vũ khí hiển thị bên cạnh nhân vật và bắn liên tục theo fireRate của riêng nó.
 * Đạn được bắn ra từ ĐẦU NÒNG của vũ khí (mép trên với người chơi, mép dưới với quái).
 *
 * Cách dùng:
 *   Weapon weapon = new Weapon(WeaponType.POPCORN, true);   // vũ khí đã chọn trong kho
 *   // Mỗi frame:
 *   weapon.followOwner(player);                             // đứng cạnh nhân vật
 *   weapon.update();                                        // tự bắn liên tục theo fireRate
 *   projectiles.addAll(weapon.pollProjectiles());           // GamePanel lấy đạn mới ra
 *   // Khi vẽ:
 *   weapon.render(g);
 */
public class Weapon extends GameObject {

    // ===== I. THUỘC TÍNH =====
    private String name;            // tên vũ khí
    private int damage;             // sát thương của mỗi viên đạn
    private long fireRate;          // khoảng cách giữa 2 lần bắn (mili-giây): càng nhỏ bắn càng nhanh
    private long lastShotTime;      // thời điểm bắn gần nhất (mili-giây)
    private boolean isPlayerWeapon; // true = của người chơi, false = của quái

    // BỔ SUNG
    private int level = 1;                  // cấp đạn (tăng khi nhặt Ngôi sao / upgrade())
    private boolean visible = true;         // vũ khí luôn hiển thị bên cạnh nhân vật
    private float projectileSpeed;          // tốc độ bay của đạn
    private final List<Projectile> firedProjectiles = new ArrayList<>(); // đạn vừa bắn, chờ GamePanel lấy

    private static final int WEAPON_WIDTH = 10;     // kích thước vũ khí khi vẽ (dạng nòng súng dọc)
    private static final int WEAPON_HEIGHT = 24;
    private static final int OWNER_GAP = 2;         // khe hở giữa nhân vật và vũ khí
    private static final long MIN_FIRE_RATE = 60;   // giới hạn dưới của fireRate

    // ===== CONSTRUCTOR =====

    /**
     * Tạo vũ khí theo loại cố định (WeaponType): mỗi loại có chỉ số và fireRate riêng.
     * Vũ khí playerOnly (Lá Chanh) mà đưa cho quái/boss (isPlayerWeapon = false) thì báo lỗi.
     */
    public Weapon(WeaponType type, boolean isPlayerWeapon) {
        // x, y cập nhật sau bằng followOwner(); speed = 0 vì vũ khí không tự di chuyển
        super(0, 0, WEAPON_WIDTH, WEAPON_HEIGHT, 0);
        if (type.isPlayerOnly() && !isPlayerWeapon) {
            throw new IllegalArgumentException(type.getName() + " chỉ dành cho người chơi");
        }
        this.name = type.getName();
        this.damage = type.getDamage();
        this.fireRate = type.getFireRate();
        this.projectileSpeed = type.getProjectileSpeed();
        this.isPlayerWeapon = isPlayerWeapon;
        this.lastShotTime = 0;
    }

    // ===== II. PHƯƠNG THỨC =====

    /**
     * Mỗi frame: kiểm tra thời gian hệ thống, đủ chu kỳ fireRate thì khai hỏa.
     * Vũ khí luôn bắn liên tục (người chơi không cần bấm nút bắn).
     * Đạn xuất phát từ ĐẦU NÒNG vũ khí.
     */
    @Override
    public void update() {
        shoot(getMuzzleX(), getMuzzleY()); // shoot() tự bỏ qua nếu chưa đủ fireRate
    }

    /** Vẽ vũ khí bên cạnh nhân vật; đầu nòng được tô sáng để thấy đạn ra từ đâu. */
    @Override
    public void render(Graphics g) {
        if (!visible) return;
        // TODO: thay hình chữ nhật bằng sprite khi có ảnh
        g.setColor(isPlayerWeapon ? Color.ORANGE : Color.MAGENTA);
        g.fillRect((int) x, (int) y, width, height);

        // Đầu nòng (nơi đạn bay ra)
        g.setColor(Color.WHITE);
        int muzzleY = isPlayerWeapon ? (int) y : (int) y + height - 3;
        g.fillRect((int) x, muzzleY, width, 3);
    }

    /** Vùng va chạm của vũ khí. */
    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    /**
     * Tạo một viên đạn mới tại (spawnX, spawnY) và đưa vào danh sách đạn vừa bắn.
     * Chỉ bắn khi đã đủ thời gian hồi (fireRate).
     * Người chơi bắn lên trên (dirY = -1), quái bắn xuống dưới (dirY = +1).
     * (spawnX, spawnY) là điểm đầu nòng; Projectile tự đặt đuôi đạn đúng điểm này.
     */
    public void shoot(float spawnX, float spawnY) {
        if (!canShoot()) return;
        lastShotTime = System.currentTimeMillis();

        float dirY = isPlayerWeapon ? -1f : 1f;
        firedProjectiles.add(new Projectile(spawnX, spawnY, damage, projectileSpeed,
                0f, dirY, isPlayerWeapon));
    }

    /** Nâng cấp vũ khí: tăng sát thương, giảm thời gian chờ giữa 2 lần bắn. */
    public void upgrade() {
        level++;
        damage += 2;
        fireRate = Math.max(MIN_FIRE_RATE, (long) (fireRate * 0.9));
    }

    /** Sát thương hiện tại (truyền cho đạn khi bắn). */
    public int getDamage() {
        return damage;
    }

    /** Đặt lại tốc độ bắn (ví dụ khi nhặt Sâu Đỏ). */
    public void setFireRate(long fireRate) {
        this.fireRate = Math.max(MIN_FIRE_RATE, fireRate);
    }

    // ===== BỔ SUNG: hàm hỗ trợ =====

    /** Đã đủ thời gian hồi để bắn viên tiếp theo chưa. */
    public boolean canShoot() {
        return System.currentTimeMillis() - lastShotTime >= fireRate;
    }

    /**
     * Đặt vũ khí đứng bên cạnh chủ (cạnh phải của nhân vật), thẳng hàng với đỉnh nhân vật.
     * Gọi mỗi frame trước update() để vũ khí đi theo nhân vật.
     */
    public void followOwner(GameObject owner) {
        this.x = owner.getX() + owner.getWidth() + OWNER_GAP;
        this.y = owner.getY();
    }

    /** Đặt vị trí vũ khí thủ công (nếu không dùng followOwner). */
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /** Tọa độ X của đầu nòng: giữa chiều ngang vũ khí. */
    public float getMuzzleX() {
        return getCenterX();
    }

    /** Tọa độ Y của đầu nòng: mép trên (người chơi bắn lên) hoặc mép dưới (quái bắn xuống). */
    public float getMuzzleY() {
        return isPlayerWeapon ? y : y + height;
    }

    /**
     * Lấy toàn bộ đạn vừa bắn ra rồi xóa khỏi vũ khí.
     * GamePanel gọi hàm này mỗi frame để thêm đạn vào danh sách đạn đang bay.
     */
    public List<Projectile> pollProjectiles() {
        List<Projectile> result = new ArrayList<>(firedProjectiles);
        firedProjectiles.clear();
        return result;
    }

    // ===== BỔ SUNG: getter / setter =====
    public String getName() { return name; }
    public long getFireRate() { return fireRate; }
    public boolean isPlayerWeapon() { return isPlayerWeapon; }
    public int getLevel() { return level; }

    public void setVisible(boolean visible) { this.visible = visible; }
    public void setProjectileSpeed(float projectileSpeed) { this.projectileSpeed = projectileSpeed; }
}
