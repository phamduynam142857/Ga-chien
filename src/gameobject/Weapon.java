package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp VŨ KHÍ. Kế thừa GameObject.
 * Mỗi màn chơi người chơi chỉ cầm TỐI ĐA 1 vũ khí (đã chọn sẵn từ kho trước khi vào màn).
 * Vũ khí luôn hiển thị bên cạnh nhân vật và bắn liên tục theo fireRate của riêng nó.
 * Đạn được bắn ra từ ĐẦU NÒNG của vũ khí (mép trên với người chơi, mép dưới với quái).
 *
 * Vũ khí người chơi: luôn bắn thẳng lên.
 * Vũ khí quái/boss: có thể đổi kiểu bắn bằng setFirePattern (thẳng, nhắm người chơi, tỏa quạt, vòng tròn).
 *
 * Cách dùng (người chơi): Player tự lo followOwner() + update() trong Player.update()
 *   player.setWeapon(inventory.createSelectedWeapon());   // trước khi vào màn
 *   // Mỗi frame, GamePanel gọi player.update() rồi lấy đạn mới:
 *   projectiles.addAll(player.pollProjectiles());
 *
 * Cách dùng (boss):
 *   Weapon bossGun = new Weapon(WeaponType.SONIC_BEAM, false);
 *   bossGun.setTarget(player);                      // cần cho kiểu AIMED
 *   bossGun.setFirePattern(FirePattern.CIRCLE);     // đổi kiểu bắn bất cứ lúc nào (ví dụ theo giai đoạn boss)
 */
public class Weapon extends GameObject {

    // ===== I. THUỘC TÍNH =====
    private String name;            // tên vũ khí
    private int damage;             // sát thương của mỗi viên đạn
    private long fireRate;          // khoảng cách giữa 2 lần bắn (mili-giây): càng nhỏ bắn càng nhanh
    private long lastShotTime;      // thời điểm bắn gần nhất (mili-giây)
    private boolean isPlayerWeapon; // true = của người chơi, false = của quái

    // BỔ SUNG
    private final WeaponType type;          // loại vũ khí (để upgrade() biết cộng bao nhiêu)
    private int permanentLevel = 0;         // số cấp nâng cấp VĨNH VIỄN mua ở cửa hàng (áp dụng ngay khi tạo vũ khí)
    private int matchLevel = 0;             // số cấp nâng cấp TRONG MÀN (nhặt vật phẩm), mất khi hết màn
    private float projectileSpeed;          // tốc độ bay của đạn
    private final List<Projectile> firedProjectiles = new ArrayList<>(); // đạn vừa bắn, chờ GamePanel lấy

    // Kiểu bắn (chỉ áp dụng cho vũ khí của quái/boss)
    private FirePattern firePattern = FirePattern.STRAIGHT;
    private int bulletCount = FirePattern.STRAIGHT.getDefaultBulletCount(); // số viên mỗi lần bắn (FAN, CIRCLE)
    private GameObject target;              // mục tiêu để nhắm (thường là Player), dùng cho AIMED

    private static final int WEAPON_WIDTH = 10;     // kích thước vũ khí khi vẽ (dạng nòng súng dọc)
    private static final int WEAPON_HEIGHT = 24;
    private static final int OWNER_GAP = 2;         // khe hở giữa nhân vật và vũ khí
    public static final int MAX_MATCH_LEVEL = 5;    // số cấp nâng cấp TRONG MÀN tối đa (nhặt vật phẩm)
    private static final double FAN_STEP = Math.toRadians(20); // góc lệch giữa 2 viên liền kề khi bắn tỏa quạt
    private static final double DOWN = Math.PI / 2;            // góc "thẳng xuống" (trục Y màn hình hướng xuống)
    private static final double UP = -Math.PI / 2;             // góc "thẳng lên"

    // ===== CONSTRUCTOR =====

    /**
     * Tạo vũ khí theo loại cố định (WeaponType): mỗi loại có chỉ số và fireRate riêng.
     * Vũ khí playerOnly (Lá Chanh) mà đưa cho quái/boss (isPlayerWeapon = false) thì báo lỗi.
     */
    public Weapon(WeaponType type, boolean isPlayerWeapon) {
        this(type, 0, isPlayerWeapon);
    }

    /**
     * Tạo vũ khí và áp luôn permanentLevel cấp nâng cấp VĨNH VIỄN (mua ở cửa hàng).
     * Mỗi lần vào màn mới sẽ tạo vũ khí mới bằng hàm này, nên nâng cấp trong màn (upgrade())
     * của màn trước tự động biến mất, còn nâng cấp vĩnh viễn thì luôn được áp lại.
     */
    public Weapon(WeaponType type, int permanentLevel, boolean isPlayerWeapon) {
        // x, y cập nhật sau bằng followOwner(); speed = 0 vì vũ khí không tự di chuyển
        super(0, 0, WEAPON_WIDTH, WEAPON_HEIGHT, 0);
        if (type.isPlayerOnly() && !isPlayerWeapon) {
            throw new IllegalArgumentException(type.getName() + " chỉ dành cho người chơi");
        }
        this.type = type;
        this.name = type.getName();
        this.damage = type.getDamage();
        this.fireRate = type.getFireRate();
        this.projectileSpeed = type.getProjectileSpeed();
        this.isPlayerWeapon = isPlayerWeapon;
        this.lastShotTime = 0;

        // Áp các cấp nâng cấp vĩnh viễn (không tính vào matchLevel)
        for (int i = 0; i < permanentLevel; i++) {
            applyUpgradeStep();
        }
        this.permanentLevel = Math.max(0, permanentLevel);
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
     * Khai hỏa tại (spawnX, spawnY) = điểm đầu nòng. Chỉ bắn khi đã đủ thời gian hồi (fireRate).
     *  - Vũ khí người chơi: bắn thẳng lên.
     *  - Vũ khí quái/boss: bắn theo firePattern (STRAIGHT, AIMED, FAN, CIRCLE).
     * Đạn tạo ra được bỏ vào danh sách chờ, GamePanel lấy bằng pollProjectiles().
     */
    public void shoot(float spawnX, float spawnY) {
        if (!canShoot()) return;
        lastShotTime = System.currentTimeMillis();

        if (isPlayerWeapon) {
            fireAtAngle(spawnX, spawnY, UP);
            return;
        }

        switch (firePattern) {
            case STRAIGHT -> fireAtAngle(spawnX, spawnY, DOWN);
            case AIMED -> fireAtAngle(spawnX, spawnY, angleToTarget(spawnX, spawnY));
            case FAN -> {
                // Các viên lệch đều quanh hướng thẳng xuống, ví dụ 3 viên: -20°, 0°, +20°
                for (int i = 0; i < bulletCount; i++) {
                    double offset = (i - (bulletCount - 1) / 2.0) * FAN_STEP;
                    fireAtAngle(spawnX, spawnY, DOWN + offset);
                }
            }
            case CIRCLE -> {
                // Các viên tỏa đều 360 độ
                for (int i = 0; i < bulletCount; i++) {
                    fireAtAngle(spawnX, spawnY, 2 * Math.PI * i / bulletCount);
                }
            }
        }
    }

    /**
     * Nâng cấp TRONG MÀN (khi nhặt vật phẩm nâng cấp như Ngôi sao).
     * Chỉ có tác dụng với vũ khí của màn này; màn sau tạo vũ khí mới nên không giữ lại.
     * Nâng cấp vĩnh viễn mua ở cửa hàng được áp qua constructor Weapon(type, permanentLevel, isPlayerWeapon).
     * Tối đa MAX_MATCH_LEVEL (5) cấp trong một màn.
     * @return true nếu nâng cấp được, false nếu đã đạt cấp tối đa của màn
     */
    public boolean upgrade() {
        if (matchLevel >= MAX_MATCH_LEVEL) return false;
        matchLevel++;
        applyUpgradeStep();
        return true;
    }

    /**
     * Một bước nâng cấp: mức tăng phụ thuộc từng loại (xem WeaponType).
     * Cộng sát thương riêng của loại đó và nhân fireRate với hệ số riêng (nhỏ hơn 1 = bắn nhanh hơn).
     */
    private void applyUpgradeStep() {
        damage += type.getUpgradeDamage();
        fireRate = (long) (fireRate * type.getUpgradeFireRateFactor());
    }

    /** Sát thương hiện tại (truyền cho đạn khi bắn). */
    public int getDamage() {
        return damage;
    }

    /** Đặt lại tốc độ bắn (ví dụ khi nhặt Sâu Đỏ). Không giới hạn, vì chỉ có tác dụng trong màn chơi. */
    public void setFireRate(long fireRate) {
        this.fireRate = fireRate;
    }

    // ===== BỔ SUNG: hàm hỗ trợ =====

    /** Đã đủ thời gian hồi để bắn viên tiếp theo chưa. */
    public boolean canShoot() {
        return System.currentTimeMillis() - lastShotTime >= fireRate;
    }

    /** Bắn một viên theo góc (radian): 0 = sang phải, PI/2 = xuống, -PI/2 = lên. */
    private void fireAtAngle(float spawnX, float spawnY, double angle) {
        float dirX = (float) Math.cos(angle);
        float dirY = (float) Math.sin(angle);
        firedProjectiles.add(new Projectile(spawnX, spawnY, damage, projectileSpeed,
                dirX, dirY, isPlayerWeapon));
    }

    /** Góc từ điểm bắn tới tâm mục tiêu. Không có mục tiêu thì bắn thẳng xuống. */
    private double angleToTarget(float fromX, float fromY) {
        if (target == null) return DOWN;
        double dx = target.getCenterX() - fromX;
        double dy = target.getCenterY() - fromY;
        if (dx == 0 && dy == 0) return DOWN;
        return Math.atan2(dy, dx);
    }

    /**
     * Đặt vũ khí đứng bên cạnh chủ (cạnh phải của nhân vật), thẳng hàng với đỉnh nhân vật.
     * Gọi mỗi frame trước update() để vũ khí đi theo nhân vật.
     */
    public void followOwner(GameObject owner) {
        this.x = owner.getX() + owner.getWidth() + OWNER_GAP;
        this.y = owner.getY();
    }

    /**
     * Bề ngang vũ khí + khe hở: phần chỗ trống bên phải nhân vật cần chừa để vũ khí không bị ra ngoài màn hình
     * (Player dùng giá trị này khi giới hạn tọa độ x).
     */
    public int getReservedWidth() {
        return width + OWNER_GAP;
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

    // ===== BỔ SUNG: kiểu bắn của quái/boss =====

    /** Đổi kiểu bắn (chỉ có tác dụng với vũ khí quái/boss). Số viên được đặt về mặc định của kiểu đó. */
    public void setFirePattern(FirePattern pattern) {
        this.firePattern = pattern;
        this.bulletCount = pattern.getDefaultBulletCount();
    }

    /** Chỉnh số viên mỗi lần bắn cho FAN / CIRCLE (gọi SAU setFirePattern). */
    public void setBulletCount(int bulletCount) {
        this.bulletCount = Math.max(1, bulletCount);
    }

    /** Đặt mục tiêu để nhắm (thường là Player). Cần cho kiểu AIMED. */
    public void setTarget(GameObject target) {
        this.target = target;
    }

    // ===== BỔ SUNG: getter / setter =====
    public String getName() { return name; }
    public long getFireRate() { return fireRate; }
    public boolean isPlayerWeapon() { return isPlayerWeapon; }
    public WeaponType getType() { return type; }
    public int getPermanentLevel() { return permanentLevel; }
    public int getMatchLevel() { return matchLevel; }
    /** Tổng cấp hiện tại = nâng cấp vĩnh viễn + nâng cấp trong màn. */
    public int getLevel() { return permanentLevel + matchLevel; }
    public FirePattern getFirePattern() { return firePattern; }

    public void setProjectileSpeed(float projectileSpeed) { this.projectileSpeed = projectileSpeed; }
}
