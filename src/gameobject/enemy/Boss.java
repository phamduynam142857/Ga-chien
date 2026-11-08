package gameobject.enemy;

import animation.GameConfig;
import gameobject.FirePattern;
import gameobject.GameObject;
import gameobject.Projectile;
import gameobject.Weapon;
import gameobject.WeaponType;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * LỚP BOSS CHUNG (abstract). Kế thừa Enemy.
 *
 * Khác quái thường:
 *  - Xuất hiện ở mép trên, BAY VÀO tới độ cao arenaY rồi ở lại trong màn hình (không bao giờ ra ngoài).
 *    Trong lúc bay vào, boss chưa bắn.
 *  - Luôn hiện thanh máu (to hơn thanh của quái thường).
 *  - Có thể có NHIỀU vũ khí: 1 vũ khí chính (setWeapon của Enemy) + các vũ khí phụ (addWeapon).
 *  - Khi máu còn một nửa thì "nổi điên" (onEnrage): đi nhanh hơn và bắn dày hơn.
 *  - isBoss() = true và không bị đẩy lùi (knockback không làm gì).
 *
 * Lớp boss cụ thể chỉ cần: gọi super(...), trang bị vũ khí trong constructor và viết moveInArena().
 * (Enemy.update() là final: boss KHÔNG ghi đè update(), chỉ ghi đè moveInArena().)
 */
public abstract class Boss extends Enemy {

    // ===== HẰNG SỐ CHUNG (giá trị tạm, chỉnh khi cân bằng game) =====
    private static final float ENTER_SPEED = 1.5f;             // tốc độ bay vào (pixel/frame)
    private static final float ENRAGE_HP_RATIO = 0.5f;         // máu còn <= 50% thì nổi điên
    private static final float ENRAGE_SPEED_MULTIPLIER = 1.4f; // nổi điên: đi nhanh hơn 40%
    private static final float ENRAGE_FIRE_MULTIPLIER = 0.7f;  // nổi điên: hồi chiêu còn 70% (bắn nhanh hơn)

    private final float arenaY;                                // độ cao boss dừng lại sau khi bay vào
    private final List<Weapon> extraWeapons = new ArrayList<>();
    private final List<Float> extraOffsets = new ArrayList<>(); // độ lệch ngang của từng vũ khí phụ so với tâm đáy boss
    private boolean entered = false;                           // đã bay vào xong chưa
    private boolean enraged = false;                           // đã nổi điên chưa

    protected int tick = 0;        // đếm frame từ lúc bay vào xong (dùng cho chuyển động sin)
    protected int moveDir = 1;     // hướng đi ngang: 1 = phải, -1 = trái
    protected Color bodyColor = Color.DARK_GRAY;   // màu hình dự phòng (lớp con đặt trong constructor)

    /**
     * @param x      tọa độ x của góc trái (tự kẹp lại để boss nằm trọn trong màn hình)
     * @param arenaY độ cao boss dừng lại. Boss sinh ra ngay phía trên màn hình (y = -height).
     */
    protected Boss(float x, int width, int height, float speed,
                   int hp, int damage, int rewardExp, int rewardGold, float arenaY) {
        super(clampX(x, width), -height, width, height, speed, hp, damage, rewardExp, rewardGold);
        this.arenaY = arenaY;
        this.showHealthBar = true;   // boss luôn hiện thanh máu
        // TODO: đặt dropTable riêng cho boss (rơi nhiều hơn) khi nhóm chốt bảng tỉ lệ.
    }

    // ===== LỚP CON VIẾT =====

    /** Quỹ đạo di chuyển SAU KHI đã bay vào. Mỗi boss tự viết (dùng patrolX / bobY bên dưới). */
    protected abstract void moveInArena();

    // ===== KHUÔN MẪU DI CHUYỂN (Enemy.update() gọi move() mỗi frame) =====

    @Override
    protected final void move() {
        if (!entered) {
            y = Math.min(y + ENTER_SPEED, arenaY);
            if (y >= arenaY) {
                entered = true;
                tick = 0;
            }
            return;
        }
        tick++;
        if (!enraged && getHpRatio() <= ENRAGE_HP_RATIO) {
            enraged = true;
            onEnrage();
        }
        moveInArena();
    }

    /** Nổi điên: đi nhanh hơn, mọi vũ khí bắn nhanh hơn. Lớp con có thể ghi đè (nhớ gọi super.onEnrage()). */
    protected void onEnrage() {
        speed *= ENRAGE_SPEED_MULTIPLIER;
        Weapon main = getWeapon();
        if (main != null) main.setFireRateMultiplier(ENRAGE_FIRE_MULTIPLIER);
        for (Weapon w : extraWeapons) {
            w.setFireRateMultiplier(ENRAGE_FIRE_MULTIPLIER);
        }
    }

    // ===== NHIỀU VŨ KHÍ =====

    /** Tạo vũ khí cho boss: loại POPCORN (đạn thường) với kiểu bắn và chỉ số tùy chỉnh. */
    protected static Weapon createGun(FirePattern pattern, int bulletCount, int damage,
                                      float fireRateFrames, float bulletSpeed) {
        Weapon gun = new Weapon(WeaponType.POPCORN, false);   // false = vũ khí của quái/boss
        gun.setFirePattern(pattern);
        gun.setBulletCount(bulletCount);   // gọi SAU setFirePattern
        gun.setDamage(damage);
        gun.setFireRate(fireRateFrames);
        gun.setProjectileSpeed(bulletSpeed);
        return gun;
    }

    /**
     * Thêm vũ khí PHỤ (vũ khí chính đặt bằng setWeapon của Enemy).
     * offsetX: độ lệch ngang so với giữa đáy boss (0 = giữa, âm = trái, dương = phải).
     */
    protected void addWeapon(Weapon weapon, float offsetX) {
        weapon.setTarget(getTarget());
        weapon.resetCooldown();   // mới xuất hiện không bắn ngay phát đầu
        extraWeapons.add(weapon);
        extraOffsets.add(offsetX);
    }

    /** Boss chưa bay vào xong thì chưa bắn; bắn bằng vũ khí chính và tất cả vũ khí phụ. */
    @Override
    public void attack() {
        if (!entered) return;
        super.attack();   // vũ khí chính
        for (int i = 0; i < extraWeapons.size(); i++) {
            Weapon w = extraWeapons.get(i);
            w.mountOnEnemy(this);
            w.setPosition(w.getX() + extraOffsets.get(i), w.getY());
            w.update();
        }
    }

    /** Gom đạn của vũ khí chính và các vũ khí phụ (GamePanel gọi mỗi frame). */
    @Override
    public List<Projectile> pollProjectiles() {
        List<Projectile> all = new ArrayList<>(super.pollProjectiles());
        for (Weapon w : extraWeapons) {
            all.addAll(w.pollProjectiles());
        }
        return all;
    }

    /** Mục tiêu nhắm bắn: đặt cho cả vũ khí chính và vũ khí phụ. */
    @Override
    public void setTarget(GameObject target) {
        super.setTarget(target);
        for (Weapon w : extraWeapons) {
            w.setTarget(target);
        }
    }

    // ===== HÀM DI CHUYỂN DÙNG CHUNG CHO LỚP CON =====

    /** Đi ngang qua lại giữa hai mép màn hình (chạm mép thì quay đầu). step = pixel mỗi frame. */
    protected void patrolX(float step) {
        x += moveDir * step;
        float maxX = GameConfig.SCREEN_WIDTH - width;
        if (x <= 0) {
            x = 0;
            moveDir = 1;
        } else if (x >= maxX) {
            x = maxX;
            moveDir = -1;
        }
    }

    /** Nhấp nhô lên xuống quanh độ cao baseY theo đường sin. */
    protected void bobY(float baseY, float amplitude, float frequency) {
        y = baseY + (float) Math.sin(tick * frequency) * amplitude;
    }

    private static float clampX(float x, int width) {
        return Math.max(0, Math.min(x, GameConfig.SCREEN_WIDTH - width));
    }

    // ===== ĐẶC TÍNH BOSS =====

    @Override
    public boolean isBoss() { return true; }

    /** Boss không bị đẩy lùi (Tiếng Gáy Thần Sấm). */
    @Override
    public void knockback(float pixels) { }

    public boolean isEnraged() { return enraged; }

    // ===== VẼ =====

    @Override
    protected void drawPlaceholder(Graphics g) {
        // TODO: thay bằng sprite boss khi có ảnh
        g.setColor(enraged ? Color.RED : bodyColor);
        g.fillRect((int) x, (int) y, width, height);
    }

    /** Thanh máu boss to hơn thanh của quái thường. */
    @Override
    protected void drawHealthBar(Graphics g) {
        int barHeight = 8;
        int barY = (int) y - 12;
        g.setColor(Color.DARK_GRAY);
        g.fillRect((int) x, barY, width, barHeight);
        g.setColor(enraged ? Color.ORANGE : Color.GREEN);
        g.fillRect((int) x, barY, (int) (width * getHpRatio()), barHeight);
    }
}
