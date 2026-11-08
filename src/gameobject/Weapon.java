package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * VŨ KHÍ. Kế thừa GameObject.
 * Mỗi màn người chơi cầm TỐI ĐA 1 vũ khí (chọn sẵn từ WeaponInventory), tự bắn liên tục theo fireRate.
 * Quái/boss cũng dùng Weapon (isPlayerWeapon = false) để bắn đạn, với kiểu bắn FirePattern.
 *
 * Thời gian tính theo FRAME (không dùng giờ hệ thống), nên tạm dừng game thì vũ khí cũng dừng hồi chiêu.
 *
 * Cách dùng (người chơi): Player tự gọi followOwner() + update(); GamePanel lấy đạn qua player.pollProjectiles().
 * Cách dùng (quái): Enemy gọi mountOnEnemy() + update() trong attack(); GamePanel lấy đạn qua enemy.pollProjectiles().
 */
public class Weapon extends GameObject {

    // ===== HẰNG SỐ =====
    public static final int MAX_MATCH_LEVEL = 5;        // số cấp nâng cấp TRONG MÀN tối đa
    public static final float MIN_FIRE_RATE = 3f;       // tốc độ bắn nhanh nhất (frame giữa 2 phát)
    private static final int WEAPON_WIDTH = 10;
    private static final int WEAPON_HEIGHT = 24;
    private static final int OWNER_GAP = 2;
    private static final double FAN_STEP = Math.toRadians(20);
    private static final double DOWN = Math.PI / 2;
    private static final double UP = -Math.PI / 2;

    // ===== FIELD =====
    private final WeaponType type;
    private final String name;
    private final boolean isPlayerWeapon;

    private int damage;                  // sát thương mỗi viên
    private float fireRate;              // số frame giữa 2 lần bắn (cơ bản, đã tính nâng cấp)
    private float fireRateMultiplier = 1f; // buff tạm thời (Sâu Đỏ: < 1 = bắn nhanh hơn)
    private float cooldownTimer = 0;     // frame còn lại tới phát bắn kế tiếp
    private float projectileSpeed;

    private int permanentLevel = 0;      // nâng cấp VĨNH VIỄN (mua ở cửa hàng)
    private int matchLevel = 0;          // nâng cấp TRONG MÀN (nhặt Ngôi sao), mất khi hết màn

    private FirePattern firePattern = FirePattern.STRAIGHT;   // chỉ cho vũ khí quái
    private int bulletCount = FirePattern.STRAIGHT.getDefaultBulletCount();
    private GameObject target;           // mục tiêu để nhắm (kiểu AIMED)

    private final List<Projectile> firedProjectiles = new ArrayList<>();

    // ===== CONSTRUCTOR =====

    public Weapon(WeaponType type, boolean isPlayerWeapon) {
        this(type, 0, isPlayerWeapon);
    }

    /**
     * Tạo vũ khí và áp luôn permanentLevel cấp nâng cấp vĩnh viễn.
     * Mỗi màn mới tạo vũ khí mới nên nâng cấp trong màn tự mất, nâng cấp vĩnh viễn luôn được áp lại.
     */
    public Weapon(WeaponType type, int permanentLevel, boolean isPlayerWeapon) {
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

        for (int i = 0; i < permanentLevel; i++) {
            applyUpgradeStep();
        }
        this.permanentLevel = Math.max(0, permanentLevel);
    }

    // ===== PHƯƠNG THỨC CHÍNH =====

    /** Mỗi frame: giảm bộ đếm hồi chiêu, đủ chu kỳ thì khai hỏa. */
    @Override
    public void update() {
        if (cooldownTimer > 0) cooldownTimer--;
        shoot(getMuzzleX(), getMuzzleY());
    }

    /** Vẽ vũ khí của người chơi (vũ khí quái không hiển thị, chỉ là nơi sinh đạn). */
    @Override
    public void render(Graphics g) {
        if (!isPlayerWeapon) return;
        if (drawSprite(g)) return;
        g.setColor(Color.ORANGE);
        g.fillRect((int) x, (int) y, width, height);
        g.setColor(Color.WHITE);
        g.fillRect((int) x, (int) y, width, 3);   // đầu nòng
    }

    /**
     * Khai hỏa tại đầu nòng (spawnX, spawnY) nếu đã hết hồi chiêu.
     *  - Vũ khí người chơi: bắn thẳng lên.
     *  - Vũ khí quái: bắn theo firePattern.
     */
    public void shoot(float spawnX, float spawnY) {
        if (!canShoot()) return;
        cooldownTimer = getEffectiveFireRate();

        if (isPlayerWeapon) {
            fireAtAngle(spawnX, spawnY, UP);
            return;
        }

        switch (firePattern) {
            case STRAIGHT -> fireAtAngle(spawnX, spawnY, DOWN);
            case AIMED -> fireAtAngle(spawnX, spawnY, angleToTarget(spawnX, spawnY));
            case FAN -> {
                for (int i = 0; i < bulletCount; i++) {
                    double offset = (i - (bulletCount - 1) / 2.0) * FAN_STEP;
                    fireAtAngle(spawnX, spawnY, DOWN + offset);
                }
            }
            case CIRCLE -> {
                for (int i = 0; i < bulletCount; i++) {
                    fireAtAngle(spawnX, spawnY, 2 * Math.PI * i / bulletCount);
                }
            }
        }
    }

    /**
     * Nâng cấp TRONG MÀN (nhặt Ngôi sao). Tối đa MAX_MATCH_LEVEL cấp.
     * @return true nếu nâng được, false nếu đã đạt cấp tối đa của màn
     */
    public boolean upgrade() {
        if (matchLevel >= MAX_MATCH_LEVEL) return false;
        matchLevel++;
        applyUpgradeStep();
        return true;
    }

    /** Một bước nâng cấp: cộng sát thương và nhân fireRate với hệ số riêng của loại vũ khí. */
    private void applyUpgradeStep() {
        damage += type.getUpgradeDamage();
        fireRate = Math.max(MIN_FIRE_RATE, fireRate * type.getUpgradeFireRateFactor());
    }

    // ===== HÀM HỖ TRỢ =====

    public boolean canShoot() {
        return cooldownTimer <= 0;
    }

    /** Tốc độ bắn thực tế = fireRate cơ bản x hệ số buff. */
    public float getEffectiveFireRate() {
        return Math.max(MIN_FIRE_RATE, fireRate * fireRateMultiplier);
    }

    /** Đặt lại hồi chiêu (quái mới xuất hiện không bắn ngay phát đầu). */
    public void resetCooldown() {
        cooldownTimer = getEffectiveFireRate();
    }

    /** Bắn một viên theo góc (radian): 0 = sang phải, PI/2 = xuống, -PI/2 = lên. */
    private void fireAtAngle(float spawnX, float spawnY, double angle) {
        float dirX = (float) Math.cos(angle);
        float dirY = (float) Math.sin(angle);
        firedProjectiles.add(new Projectile(spawnX, spawnY, damage, projectileSpeed,
                dirX, dirY, isPlayerWeapon, type.getBehavior()));
    }

    private double angleToTarget(float fromX, float fromY) {
        if (target == null) return DOWN;
        double dx = target.getCenterX() - fromX;
        double dy = target.getCenterY() - fromY;
        if (dx == 0 && dy == 0) return DOWN;
        return Math.atan2(dy, dx);
    }

    /** Đặt vũ khí bên cạnh chủ (cạnh phải nhân vật), thẳng hàng với đỉnh nhân vật. */
    public void followOwner(GameObject owner) {
        this.x = owner.getX() + owner.getWidth() + OWNER_GAP;
        this.y = owner.getY();
    }

    /** Gắn vũ khí quái vào chủ: đầu nòng (mép dưới) nằm đúng giữa đáy của quái. */
    public void mountOnEnemy(GameObject owner) {
        this.x = owner.getCenterX() - width / 2f;
        this.y = owner.getY() + owner.getHeight() - height;
    }

    /** Chỗ trống bên phải nhân vật cần chừa để vũ khí không ra ngoài màn hình. */
    public int getReservedWidth() {
        return width + OWNER_GAP;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getMuzzleX() { return getCenterX(); }
    public float getMuzzleY() { return isPlayerWeapon ? y : y + height; }

    /** Lấy toàn bộ đạn vừa bắn rồi xóa khỏi vũ khí. GamePanel gọi mỗi frame. */
    public List<Projectile> pollProjectiles() {
        if (firedProjectiles.isEmpty()) return new ArrayList<>();
        List<Projectile> result = new ArrayList<>(firedProjectiles);
        firedProjectiles.clear();
        return result;
    }

    // ===== KIỂU BẮN CỦA QUÁI / BOSS =====

    /** Đổi kiểu bắn; số viên được đặt về mặc định của kiểu đó. */
    public void setFirePattern(FirePattern pattern) {
        this.firePattern = pattern;
        this.bulletCount = pattern.getDefaultBulletCount();
    }

    /** Chỉnh số viên cho FAN / CIRCLE (gọi SAU setFirePattern). */
    public void setBulletCount(int bulletCount) {
        this.bulletCount = Math.max(1, bulletCount);
    }

    public void setTarget(GameObject target) { this.target = target; }

    // ===== GETTER / SETTER =====

    public String getName() { return name; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = Math.max(0, damage); }
    public float getFireRate() { return fireRate; }
    public void setFireRate(float fireRate) { this.fireRate = Math.max(MIN_FIRE_RATE, fireRate); }
    public void setFireRateMultiplier(float multiplier) { this.fireRateMultiplier = multiplier; }
    public float getFireRateMultiplier() { return fireRateMultiplier; }
    public void setProjectileSpeed(float projectileSpeed) { this.projectileSpeed = projectileSpeed; }
    public boolean isPlayerWeapon() { return isPlayerWeapon; }
    public WeaponType getType() { return type; }
    public int getPermanentLevel() { return permanentLevel; }
    public int getMatchLevel() { return matchLevel; }
    /** Tổng cấp hiện tại = vĩnh viễn + trong màn. */
    public int getLevel() { return permanentLevel + matchLevel; }
    public FirePattern getFirePattern() { return firePattern; }
}
