package gameobject;

import animation.Animator;
import animation.GameConfig;
import animation.SpriteCatalog;
import animation.SpriteDef;
import gameobject.data.GameData;
import gameobject.data.WeaponDef;
import gameobject.type.FirePattern;
import gameobject.type.ProjectileBehavior;
import gameobject.type.WeaponType;
import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lớp VŨ KHÍ. Mỗi màn người chơi cầm đúng 1 vũ khí (chọn trước ở kho/cửa hàng), luôn hiển thị bên cạnh
 * nhân vật và TỰ BẮN liên tục. Đạn bay ra từ ĐẦU NÒNG (mép trên với người chơi, mép dưới với quái).
 *
 * THỜI GIAN TÍNH BẰNG FRAME (80 FPS), không dùng mili-giây: nhờ vậy khi Pause (không gọi update) thì
 * thời gian hồi đứng yên, tiếp tục không bị bắn dồn một loạt.
 *
 * Vũ khí người chơi: luôn bắn thẳng lên, chịu ảnh hưởng của kỹ năng (PlayerStats): chí mạng, xuyên, nổ, tốc bắn.
 * Vũ khí quái/boss: tạo bằng createEnemyWeapon, đổi kiểu bắn bằng setFirePattern (thẳng, nhắm người chơi, quạt, vòng tròn).
 */
public class Weapon extends GameObject {

    private static final int OWNER_GAP = 2;
    private static final double FAN_STEP = Math.toRadians(20);
    private static final double DOWN = Math.PI / 2;
    private static final double UP = -Math.PI / 2;
    private static final float MIN_FIRE_RATE_FRAMES = 2f;
    private static final String ENEMY_BULLET_SPRITE = "proj_popcorn";

    private final Random random = new Random();

    // ===== THUỘC TÍNH =====
    private final WeaponType type;            // null với vũ khí quái
    private final String name;
    private final boolean isPlayerWeapon;
    private int damage;
    private float fireRateFrames;             // số frame giữa hai lần bắn
    private float fireRateMultiplier = 1f;    // Sâu Đỏ: 0.6 = bắn nhanh hơn
    private float cooldownTimer = 0f;
    private final float projectileSpeed;
    private final ProjectileBehavior behavior;
    private final int blastRadius;
    private final float homingTurnDeg;
    private final int upgradeDamage;
    private final float upgradeRateFactor;
    private final String projectileSprite;
    private int permanentLevel = 0;           // nâng cấp vĩnh viễn mua ở cửa hàng
    private int matchLevel = 0;               // nâng cấp trong màn (nhặt Sao), mất khi hết màn

    private FirePattern firePattern = FirePattern.STRAIGHT;
    private int bulletCount = 1;
    private GameObject target;
    private PlayerStats modifiers;
    private final List<Projectile> firedProjectiles = new ArrayList<>();

    // ===== KHỞI TẠO =====

    /** Vũ khí theo định nghĩa trong weapons.csv, đã áp permanentLevel cấp nâng cấp vĩnh viễn. */
    public Weapon(WeaponDef def, int permanentLevel, boolean isPlayerWeapon) {
        super(0, 0, spriteW(def.gunSprite()), spriteH(def.gunSprite()), 0);
        if (def.playerOnly() && !isPlayerWeapon) {
            throw new IllegalArgumentException(def.nameVi() + " chỉ dành cho người chơi");
        }
        this.type = def.type();
        this.name = def.nameVi();
        this.isPlayerWeapon = isPlayerWeapon;
        this.damage = def.damage();
        this.fireRateFrames = def.fireRateFrames();
        this.projectileSpeed = def.projectileSpeed();
        this.behavior = def.behavior();
        this.blastRadius = def.blastRadius();
        this.homingTurnDeg = def.homingTurnDeg();
        this.upgradeDamage = def.upgradeDamage();
        this.upgradeRateFactor = def.upgradeRateFactor();
        this.projectileSprite = def.projectileSprite();
        this.animator = Animator.forSprite(def.gunSprite());
        for (int i = 0; i < permanentLevel; i++) applyUpgradeStep();
        this.permanentLevel = Math.max(0, permanentLevel);
    }

    private Weapon(int damage, float projectileSpeed, int cooldownFrames, FirePattern pattern, int bulletCount) {
        super(0, 0, 8, 8, 0);
        this.type = null;
        this.name = "Vũ khí quái";
        this.isPlayerWeapon = false;
        this.damage = damage;
        this.fireRateFrames = Math.max(1, cooldownFrames);
        this.projectileSpeed = projectileSpeed;
        this.behavior = ProjectileBehavior.NORMAL;
        this.blastRadius = 0;
        this.homingTurnDeg = 0;
        this.upgradeDamage = 0;
        this.upgradeRateFactor = 1f;
        this.projectileSprite = ENEMY_BULLET_SPRITE;
        this.firePattern = pattern;
        this.bulletCount = Math.max(1, bulletCount);
        this.cooldownTimer = this.fireRateFrames; // quái không bắn ngay lúc vừa xuất hiện
    }

    /** Tạo vũ khí cho màn sắp vào: loại đã chọn + nâng cấp vĩnh viễn đã mua. Mỗi màn tạo mới nên nâng cấp trong màn tự mất. */
    public static Weapon createPlayerWeapon(WeaponType type, int permanentLevel) {
        return new Weapon(GameData.get().weapon(type), permanentLevel, true);
    }

    /** Vũ khí cho quái/boss: không có hình, chỉ có sát thương, tốc độ đạn, thời gian hồi và kiểu bắn. */
    public static Weapon createEnemyWeapon(int damage, float projectileSpeed, int cooldownFrames,
                                           FirePattern pattern, int bulletCount) {
        return new Weapon(damage, projectileSpeed, cooldownFrames, pattern, bulletCount);
    }

    private static int spriteW(String id) { SpriteDef d = SpriteCatalog.get(id); return d.targetW(); }
    private static int spriteH(String id) { SpriteDef d = SpriteCatalog.get(id); return d.targetH(); }

    // ===== MỖI FRAME =====

    /** Giảm thời gian hồi 1 frame và bắn nếu đã đủ. Vũ khí luôn bắn liên tục, người chơi không cần bấm nút. */
    @Override
    public void update() {
        updateAnimation();
        cooldownTimer -= 1f;
        shoot(getMuzzleX(), getMuzzleY());
    }

    @Override
    public void render(Graphics g) {
        if (!drawSprite(g) && isPlayerWeapon) {
            g.setColor(Color.ORANGE);
            g.fillRect(Math.round(x), Math.round(y), width, height);
        }
    }

    /**
     * Khai hỏa tại (spawnX, spawnY) = đầu nòng, chỉ khi đã hết thời gian hồi.
     *  - Người chơi: bắn thẳng lên.
     *  - Quái/boss: theo firePattern (STRAIGHT, AIMED, FAN, CIRCLE, NONE).
     * Đạn sinh ra nằm trong danh sách chờ; GameSession lấy bằng pollProjectiles().
     */
    public void shoot(float spawnX, float spawnY) {
        if (!canShoot()) return;
        cooldownTimer += getEffectiveFireRate();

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
                for (int i = 0; i < bulletCount; i++) fireAtAngle(spawnX, spawnY, 2 * Math.PI * i / bulletCount);
            }
            case NONE -> { }
        }
    }

    public boolean canShoot() { return cooldownTimer <= 0f; }

    /** Thời gian hồi thực tế (frame) sau khi tính Sâu Đỏ và kỹ năng Tốc Bắn. */
    public float getEffectiveFireRate() {
        float bonus = (isPlayerWeapon && modifiers != null) ? modifiers.fireRateBonusPct / 100f : 0f;
        return Math.max(MIN_FIRE_RATE_FRAMES, fireRateFrames * fireRateMultiplier / (1f + bonus));
    }

    public void resetCooldown() { cooldownTimer = getEffectiveFireRate(); }

    private void fireAtAngle(float spawnX, float spawnY, double angle) {
        float dirX = (float) Math.cos(angle);
        float dirY = (float) Math.sin(angle);
        int dmg = damage;
        boolean crit = false;
        if (isPlayerWeapon && modifiers != null && modifiers.critChancePct > 0
                && random.nextInt(100) < modifiers.critChancePct) {
            dmg *= 2;
            crit = true;
        }
        Projectile p = new Projectile(spawnX, spawnY, dmg, projectileSpeed, dirX, dirY, isPlayerWeapon, projectileSprite);
        p.setBehavior(behavior);
        p.setCritical(crit);
        if (behavior == ProjectileBehavior.EXPLOSIVE) {
            p.setBlast(blastRadius, 1f);                         // nổ gây đủ sát thương trong bán kính
        }
        if (behavior == ProjectileBehavior.HOMING) {
            p.setTurnRateRad((float) Math.toRadians(homingTurnDeg));
        }
        if (isPlayerWeapon && modifiers != null && behavior != ProjectileBehavior.EXPLOSIVE) {
            // Đạn Xuyên: trúng tối đa pierceCount kẻ địch; Đạn Nổ: nổ nhỏ khi trúng
            if (modifiers.pierceCount > 1) p.setPierceLeft(modifiers.pierceCount - 1);
            if (modifiers.blastRadius > 0) p.setBlast(modifiers.blastRadius, modifiers.blastDamageRatio);
        }
        firedProjectiles.add(p);
    }

    private double angleToTarget(float fromX, float fromY) {
        if (target == null) return DOWN;
        double dx = target.getCenterX() - fromX;
        double dy = target.getCenterY() - fromY;
        if (dx == 0 && dy == 0) return DOWN;
        return Math.atan2(dy, dx);
    }

    // ===== NÂNG CẤP =====

    /**
     * Nâng cấp TRONG MÀN (nhặt Ngôi Sao). Tối đa max_match_weapon_level (5) cấp mỗi màn.
     * @return true nếu nâng được, false nếu đã tối đa
     */
    public boolean upgrade() {
        if (matchLevel >= GameData.get().rules().maxMatchWeaponLevel()) return false;
        matchLevel++;
        applyUpgradeStep();
        return true;
    }

    private void applyUpgradeStep() {
        damage += upgradeDamage;
        fireRateFrames *= upgradeRateFactor;
    }

    // ===== VỊ TRÍ =====

    /** Đặt vũ khí đứng bên cạnh chủ (cạnh phải), thẳng hàng với đỉnh nhân vật. Gọi mỗi frame trước update(). */
    public void followOwner(GameObject owner) {
        this.x = owner.getX() + owner.getWidth() + OWNER_GAP;
        this.y = owner.getY();
    }

    /** Gắn vũ khí quái vào giữa phía dưới chủ. */
    public void mountOnEnemy(GameObject owner) {
        this.x = owner.getCenterX() - width / 2f;
        this.y = owner.getY() + owner.getHeight() - height / 2f;
    }

    /** Phần chỗ trống bên phải nhân vật cần chừa để vũ khí không bị ra ngoài màn hình. */
    public int getReservedWidth() { return width + OWNER_GAP; }

    public void setPosition(float x, float y) { this.x = x; this.y = y; }

    public float getMuzzleX() { return getCenterX(); }

    public float getMuzzleY() { return isPlayerWeapon ? y : y + height; }

    // ===== ĐẠN =====

    /** Lấy toàn bộ đạn vừa bắn ra rồi xóa khỏi vũ khí. */
    public List<Projectile> pollProjectiles() {
        if (firedProjectiles.isEmpty()) return new ArrayList<>();
        List<Projectile> result = new ArrayList<>(firedProjectiles);
        firedProjectiles.clear();
        return result;
    }

    // ===== CẤU HÌNH =====

    public void setFirePattern(FirePattern pattern) {
        this.firePattern = pattern;
        this.bulletCount = (pattern == FirePattern.FAN) ? 3 : (pattern == FirePattern.CIRCLE) ? 12 : 1;
    }

    /** Chỉnh số viên mỗi lần bắn cho FAN / CIRCLE (gọi SAU setFirePattern). */
    public void setBulletCount(int n) { this.bulletCount = Math.max(1, n); }

    public void setTarget(GameObject t) { this.target = t; }

    /** Áp chỉ số kỹ năng của người chơi (chí mạng, xuyên, nổ, tốc bắn). */
    public void applyModifiers(PlayerStats s) { this.modifiers = s; }

    /** Hệ số nhân thời gian hồi (Sâu Đỏ: 0.6). Đặt về 1 khi hết hiệu ứng. */
    public void setFireRateMultiplier(float m) { this.fireRateMultiplier = m; }

    public void setProjectileSpeed(float s) { /* tốc độ đạn cố định theo loại vũ khí, giữ hàm để tương thích UML */ }

    // ===== TRUY VẤN =====

    public String getName() { return name; }
    public int getDamage() { return damage; }
    public WeaponType getType() { return type; }
    public boolean isPlayerWeapon() { return isPlayerWeapon; }
    public int getPermanentLevel() { return permanentLevel; }
    public int getMatchLevel() { return matchLevel; }
    /** Tổng cấp hiện tại = nâng cấp vĩnh viễn + nâng cấp trong màn. */
    public int getLevel() { return permanentLevel + matchLevel; }
    public FirePattern getFirePattern() { return firePattern; }
    public float getProjectileSpeed() { return projectileSpeed; }
}
