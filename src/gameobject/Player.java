package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.List;

import animation.GameConfig;

/**
 * NGƯỜI CHƠI (Coco). Kế thừa Character (hp, maxHp, takeDamage, heal).
 * Quản lý: cấp/EXP/vàng/điểm, MỘT vũ khí mỗi màn (tự bắn), SkillTree, kỹ năng đặc biệt Tiếng Gáy Thần Sấm,
 * và các trạng thái tạm thời (bất tử sau khi trúng đòn, Khiên Rơm, buff tốc độ bắn).
 *
 * Player KHÔNG xử lý bàn phím: InputManager (userinterface) giữ trạng thái phím, GamePanel truyền xuống qua
 * setMovement(dx, dy) và useSpecialSkill().
 * Khi hết máu: isAlive = false nghĩa là THUA (GamePanel chuyển GAME_OVER), Player không bị xóa khỏi game.
 */
public class Player extends Character {

    // ===== HẰNG SỐ =====
    public static final int BASE_MAX_HP = 100;
    public static final int MAX_LEVEL = 30;
    public static final int LEVELS_PER_SKILL_POINT = 3;
    public static final int HP_PER_LEVEL = 20;
    public static final float EXP_GROWTH = 1.2f;
    public static final int HIT_INVINCIBLE_FRAMES = 80;       // bất tử 1 giây sau khi trúng đòn
    public static final float FIRE_BOOST_MULTIPLIER = 0.6f;   // Sâu Đỏ: fireRate x0,6 (bắn nhanh hơn)
    private static final int TOP_MARGIN = 30;                 // chừa chỗ cho HUD
    private static final int HITBOX_OFFSET = 8;

    // ===== FIELD =====
    private int level = 1;
    private int exp = 0;
    private int maxExp = 100;
    private int gold = 0;
    private int score = 0;

    private Weapon weapon;                                  // vũ khí duy nhất của màn
    private final SkillTree skillTree = new SkillTree();    // composition
    private final SpecialSkill specialSkill = new ThunderCrow();

    private int moveX = 0;                                  // -1, 0, 1
    private int moveY = 0;

    private int invincibleTimer = 0;                        // frame bất tử còn lại
    private int shieldTimer = 0;                            // frame khiên còn lại
    private int fireBoostTimer = 0;                         // frame buff bắn nhanh còn lại

    // ===== CONSTRUCTOR =====

    public Player(float x, float y, int width, int height, float speed) {
        super(x, y, width, height, speed, BASE_MAX_HP);
    }

    // ===== VÒNG LẶP =====

    @Override
    public void update() {
        if (!isAlive) return;

        updateTimers();

        x += moveX * speed;
        y += moveY * speed;
        clampToScreen();

        if (weapon != null) {
            weapon.followOwner(this);
            weapon.update();
        }
        specialSkill.update();
        updateAnimation();
    }

    private void updateTimers() {
        if (invincibleTimer > 0) invincibleTimer--;
        if (shieldTimer > 0) shieldTimer--;
        if (fireBoostTimer > 0) {
            fireBoostTimer--;
            if (fireBoostTimer == 0 && weapon != null) weapon.setFireRateMultiplier(1f);
        }
    }

    /** Giữ Player trong màn hình; bên phải chừa chỗ cho vũ khí. */
    private void clampToScreen() {
        int reserved = (weapon != null) ? weapon.getReservedWidth() : 0;
        if (x < 0) x = 0;
        if (x > GameConfig.SCREEN_WIDTH - width - reserved) x = GameConfig.SCREEN_WIDTH - width - reserved;
        if (y < TOP_MARGIN) y = TOP_MARGIN;
        if (y > GameConfig.SCREEN_HEIGHT - height) y = GameConfig.SCREEN_HEIGHT - height;
    }

    @Override
    public void render(Graphics g) {
        if (!isAlive) return;

        specialSkill.render(g);

        // Nhấp nháy khi đang bất tử
        boolean hidden = invincibleTimer > 0 && (invincibleTimer / 6) % 2 == 0;
        if (!hidden && !drawSprite(g)) {
            g.setColor(Color.YELLOW);
            g.fillRect((int) x, (int) y, width, height);
        }

        if (shieldTimer > 0 && (shieldTimer > 80 || (shieldTimer / 8) % 2 == 0)) {
            g.setColor(Color.CYAN);
            g.drawOval((int) x - 6, (int) y - 6, width + 12, height + 12);
        }

        if (weapon != null) weapon.render(g);

        // Thanh máu
        g.setColor(Color.RED);
        g.fillRect((int) x, (int) y - 10, width, 5);
        g.setColor(Color.GREEN);
        g.fillRect((int) x, (int) y - 10, (int) (getHpRatio() * width), 5);
    }

    /** Vùng va chạm thu nhỏ nhẹ cho chuẩn xác. */
    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x + HITBOX_OFFSET, (int) y + HITBOX_OFFSET,
                width - HITBOX_OFFSET * 2, height - HITBOX_OFFSET * 2);
    }

    // ===== ĐIỀU KHIỂN =====

    /** Đặt hướng di chuyển (GamePanel lấy từ InputManager mỗi frame). dx, dy ∈ {-1, 0, 1}. */
    public void setMovement(int dx, int dy) {
        this.moveX = Integer.signum(dx);
        this.moveY = Integer.signum(dy);
    }

    /** Dùng kỹ năng đặc biệt (phím Space). @return true nếu kích hoạt được (đã hồi xong). */
    public boolean useSpecialSkill() {
        return isAlive && specialSkill.activate(this);
    }

    // ===== CHIẾN ĐẤU =====

    /**
     * Nhận sát thương. Bị bỏ qua khi đang bất tử hoặc có Khiên Rơm.
     * Trúng đòn thật sự thì được bất tử HIT_INVINCIBLE_FRAMES frame.
     * @return true nếu bị trừ máu
     */
    @Override
    public boolean takeDamage(int damage) {
        if (!isAlive || invincibleTimer > 0 || shieldTimer > 0) return false;
        boolean hit = super.takeDamage(damage);
        if (hit) invincibleTimer = HIT_INVINCIBLE_FRAMES;
        return hit;
    }

    /** Sát thương Player gây cho quái khi va chạm = sát thương đạn của vũ khí hiện tại. */
    public int getContactDamage() {
        return weapon != null ? weapon.getDamage() : 0;
    }

    /** Lấy toàn bộ đạn vừa bắn (GamePanel gọi mỗi frame sau update()). */
    public List<Projectile> pollProjectiles() {
        if (weapon == null) return Collections.emptyList();
        return weapon.pollProjectiles();
    }

    // ===== VŨ KHÍ =====

    /** Gán vũ khí cho màn hiện tại: player.setWeapon(inventory.createSelectedWeapon()). */
    public void setWeapon(Weapon weapon) {
        this.weapon = weapon;
        if (weapon != null) weapon.setFireRateMultiplier(fireBoostTimer > 0 ? FIRE_BOOST_MULTIPLIER : 1f);
    }

    public Weapon getWeapon() { return weapon; }

    /**
     * Nâng cấp vũ khí TRONG MÀN (nhặt Ngôi sao). Tối đa Weapon.MAX_MATCH_LEVEL cấp.
     * @return true nếu nâng được, false nếu chưa có vũ khí hoặc đã tối đa
     */
    public boolean upgradeWeapon() {
        return weapon != null && weapon.upgrade();
    }

    // ===== VẬT PHẨM / BUFF =====

    /** Khiên Rơm: chặn mọi sát thương trong frames frame. */
    public void activateShield(int frames) {
        shieldTimer = Math.max(shieldTimer, frames);
    }

    /** Sâu Đỏ: bắn nhanh hơn trong frames frame (không làm mất giá trị fireRate gốc/nâng cấp). */
    public void boostFireRate(int frames) {
        fireBoostTimer = Math.max(fireBoostTimer, frames);
        if (weapon != null) weapon.setFireRateMultiplier(FIRE_BOOST_MULTIPLIER);
    }

    // ===== EXP / CẤP / TÀI NGUYÊN =====

    /** Cộng EXP, tự lên cấp (có thể lên nhiều cấp một lần). Đạt cấp tối đa thì không nhận thêm EXP. */
    public void gainExp(int amount) {
        if (amount <= 0 || level >= MAX_LEVEL) return;
        exp += amount;
        while (exp >= maxExp && level < MAX_LEVEL) {
            levelUp();
        }
        if (level >= MAX_LEVEL) exp = 0;
    }

    private void levelUp() {
        level++;
        exp -= maxExp;
        maxExp = (int) (maxExp * EXP_GROWTH);
        raiseMaxHp(HP_PER_LEVEL);
        if (level % LEVELS_PER_SKILL_POINT == 0) skillTree.addSkillPoint();
    }

    public void addGold(int amount) {
        if (amount > 0) gold += amount;
    }

    /** Trừ vàng khi mua ở cửa hàng (việc kiểm tra đủ tiền do WeaponInventory làm trước). */
    public void spendGold(int amount) {
        if (amount < 0 || amount > gold) {
            throw new IllegalArgumentException("Không thể trừ " + amount + " xu (đang có " + gold + ")");
        }
        gold -= amount;
    }

    public void addScore(int amount) {
        if (amount > 0) score += amount;
    }

    /** Dùng điểm kỹ năng nâng một nhánh. @return true nếu nâng được. */
    public boolean upgradeSkill(SkillBranch branch) {
        return skillTree.upgrade(branch);
    }

    // ===== GETTER =====

    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getMaxExp() { return maxExp; }
    public int getGold() { return gold; }
    public int getScore() { return score; }
    public SkillTree getSkillTree() { return skillTree; }
    public SpecialSkill getSpecialSkill() { return specialSkill; }
    public boolean isInvincible() { return invincibleTimer > 0; }
    public boolean hasShield() { return shieldTimer > 0; }
}
