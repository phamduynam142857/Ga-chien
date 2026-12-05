package gameobject;

import animation.Animator;
import animation.GameConfig;
import animation.SpriteCatalog;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SkillTree;
import gameobject.profile.WeaponInventory;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Random;

/**
 * Người chơi TRONG MỘT VÁN (máy bay của Coco). Level, EXP, vàng, vũ khí, kỹ năng là của PlayerProfile:
 * vào ván thì loadFrom(profile), kết thúc ván (thắng, thua, hoặc thoát) thì saveTo(profile).
 *
 * Phòng thủ theo thứ tự ưu tiên: bất tử (sau khi trúng / đang lướt) -> khiên (vật phẩm hoặc kỹ năng)
 * -> né đạn (xác suất) -> mất máu. Mọi nguồn sát thương đều đi qua takeDamage().
 * Chiêu cuối R (Thunder Crow) sẽ thêm ở bước sau.
 */
public class Player extends Character {

    private static final float FIRE_BOOST_MULTIPLIER = 0.6f;
    private static final float DIAGONAL = 0.70710678f;
    private static final int Y_MIN = 30;

    private final Random random = new Random();
    private final GameRules rules = GameData.get().rules();

    // ===== TIẾN TRÌNH =====
    private int level = 1;
    private int exp = 0;
    private int gold = 0;
    private int score = 0;
    private int pendingLevelUps = 0;

    // ===== TRANG BỊ, KỸ NĂNG =====
    private Weapon weapon;
    private SkillTree skillTree = new SkillTree();
    private PlayerStats stats = new PlayerStats();

    // ===== TRẠNG THÁI TRONG VÁN =====
    private int moveX, moveY;
    private float lastDirX = 0, lastDirY = -1;
    private int invincibleTimer = 0;
    private int shieldTimer = 0;             // khiên từ vật phẩm (frame)
    private int skillShieldTimer = 0;        // khiên từ kỹ năng
    private int skillShieldCooldown = 0;
    private int fireBoostTimer = 0;
    private int regenTimer = 0;
    private int dashTimer = 0;
    private int dashCooldown = 0;
    private float dashDirX, dashDirY;
    private float speedMultiplier = 1f;      // vùng làm chậm (màn 2) đặt hệ số này mỗi frame
    private float pushX, pushY;              // gió đẩy tích lũy trong frame
    private float rewardMultiplier = 1f;     // độ khó x lần chơi lại x chu kỳ Vô tận
    private SpecialSkill specialSkill;       // chiêu cuối (phím R); null nếu chưa mở khóa

    public Player(float x, float y) {
        super(x, y, SpriteCatalog.get("player").targetW(), SpriteCatalog.get("player").targetH(),
                GameData.get().rules().playerSpeed(), GameData.get().level(1).maxHp());
        this.animator = Animator.forSprite("player");
        this.stats = PlayerStats.from(skillTree);
    }

    /** Người chơi đặt ở giữa phía dưới màn hình. */
    public static Player createAtStart() {
        int w = SpriteCatalog.get("player").targetW();
        return new Player((GameConfig.SCREEN_WIDTH - w) / 2f, GameConfig.SCREEN_HEIGHT - 120);
    }

    // ===== ĐỒNG BỘ VỚI HỒ SƠ =====

    /** Vào ván: chép level, EXP, vàng, kỹ năng; tạo vũ khí mới theo loại đã chọn; máu đầy theo cấp. */
    public void loadFrom(PlayerProfile profile) {
        level = profile.getLevel();
        exp = profile.getExp();
        gold = profile.getGold();
        score = 0;
        skillTree = profile.getSkillTree();      // dùng chung với hồ sơ: học kỹ năng giữa ván cập nhật hồ sơ ngay
        setMaxHp(GameData.get().level(level).maxHp());
        fullHeal();
        isAlive = true;

        specialSkill = profile.isThunderCrowUnlocked() ? new ThunderCrow() : null;

        WeaponInventory inv = profile.getWeaponInventory();
        WeaponType selected = inv.getSelectedWeapon();
        weapon = Weapon.createPlayerWeapon(selected, inv.getUpgradeLevel(selected));
        resetTimers();
        refreshStats();
    }

    /** Kết thúc ván: ghi level, EXP, vàng về hồ sơ (thua vẫn giữ). */
    public void saveTo(PlayerProfile profile) {
        profile.setProgress(level, exp, gold);
    }

    private void resetTimers() {
        invincibleTimer = shieldTimer = skillShieldTimer = fireBoostTimer = regenTimer = dashTimer = dashCooldown = 0;
        speedMultiplier = 1f;
        pushX = pushY = 0;
        skillShieldCooldown = stats.skillShieldIntervalFrames;
    }

    // ===== MỖI FRAME =====

    @Override
    public void update() {
        if (!isAlive) return;
        updateAnimation();

        if (invincibleTimer > 0) invincibleTimer--;
        if (shieldTimer > 0) shieldTimer--;
        if (dashCooldown > 0) dashCooldown--;
        updateSkillShield();
        updateRegen();
        if (fireBoostTimer > 0) {
            fireBoostTimer--;
            if (fireBoostTimer == 0 && weapon != null) weapon.setFireRateMultiplier(1f);
        }

        if (specialSkill != null) specialSkill.update();

        move();
        clampToScreen();

        // Vũ khí đi theo nhân vật (đặt SAU khi đã chốt vị trí) rồi tự bắn khi đủ chu kỳ
        if (weapon != null) {
            weapon.followOwner(this);
            weapon.update();
        }
    }

    private void move() {
        if (dashTimer > 0) {
            dashTimer--;
            float step = stats.dashDistance / (float) Math.max(1, stats.dashInvincibleFrames);
            x += dashDirX * step;
            y += dashDirY * step;
        } else {
            float dx = moveX, dy = moveY;
            if (dx != 0 || dy != 0) {
                float len = (float) Math.sqrt(dx * dx + dy * dy);
                lastDirX = dx / len;
                lastDirY = dy / len;
                if (dx != 0 && dy != 0) { dx *= DIAGONAL; dy *= DIAGONAL; }
            }
            float spd = speed * speedMultiplier;
            x += dx * spd;
            y += dy * spd;
        }
        x += pushX;
        y += pushY;
        pushX = pushY = 0;
    }

    private void clampToScreen() {
        // bên phải chừa chỗ cho vũ khí đứng cạnh nhân vật
        int reserved = (weapon != null) ? weapon.getReservedWidth() : 0;
        x = Math.max(0, Math.min(x, GameConfig.SCREEN_WIDTH - width - reserved));
        y = Math.max(Y_MIN, Math.min(y, GameConfig.SCREEN_HEIGHT - height));
    }

    private void updateSkillShield() {
        if (stats.skillShieldIntervalFrames <= 0) return;
        if (skillShieldTimer > 0) {
            skillShieldTimer--;
        } else if (--skillShieldCooldown <= 0) {
            skillShieldTimer = stats.skillShieldFrames;
            skillShieldCooldown = stats.skillShieldIntervalFrames;
        }
    }

    private void updateRegen() {
        if (stats.regenAmount <= 0) return;
        if (++regenTimer >= stats.regenIntervalFrames) {
            regenTimer = 0;
            heal(stats.regenAmount);
        }
    }

    @Override
    public void render(Graphics g) {
        if (!isAlive) return;
        Graphics2D g2 = (Graphics2D) g.create();

        boolean blink = invincibleTimer > 0 && dashTimer == 0 && (invincibleTimer / 6) % 2 == 0;
        if (dashTimer > 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        } else if (blink) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        }
        if (!drawSprite(g2)) {
            g2.setColor(Color.YELLOW);
            g2.fillRect(Math.round(x), Math.round(y), width, height);
        }
        g2.dispose();

        if (weapon != null) weapon.render(g);
        if (specialSkill != null) specialSkill.render((Graphics2D) g);

        if (hasShield()) {
            Graphics2D s = (Graphics2D) g.create();
            s.setColor(new Color(80, 220, 255, 70));
            s.fillOval(Math.round(x) - 8, Math.round(y) - 8, width + 16, height + 16);
            s.setColor(new Color(160, 240, 255, 180));
            s.drawOval(Math.round(x) - 8, Math.round(y) - 8, width + 16, height + 16);
            s.dispose();
        }
    }

    /** Vùng va chạm thu nhỏ còn playerHitboxRatio (mặc định 75%) so với kích thước hiển thị, căn giữa. */
    @Override
    public Rectangle getBounds() {
        int w = Math.round(width * rules.playerHitboxRatio());
        int h = Math.round(height * rules.playerHitboxRatio());
        return new Rectangle(Math.round(getCenterX() - w / 2f), Math.round(getCenterY() - h / 2f), w, h);
    }

    // ===== DI CHUYỂN, LƯỚT =====

    /** Hướng di chuyển từ bàn phím: dx, dy mỗi trục là -1, 0 hoặc 1. */
    public void setMovement(int dx, int dy) {
        this.moveX = Integer.signum(dx);
        this.moveY = Integer.signum(dy);
    }

    /**
     * Lướt nhanh (Shift): bay theo hướng đang đi (hoặc hướng cuối cùng đã đi) và bất tử trong lúc lướt.
     * Chỉ dùng được khi đã học kỹ năng Lướt Nhanh và hết thời gian hồi.
     * @return true nếu lướt được
     */
    public boolean requestDash() {
        if (!isAlive || !stats.hasDash || dashTimer > 0 || dashCooldown > 0) return false;
        float dx = moveX, dy = moveY;
        if (dx == 0 && dy == 0) { dx = lastDirX; dy = lastDirY; }
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        dashDirX = dx / len;
        dashDirY = dy / len;
        dashTimer = stats.dashInvincibleFrames;
        dashCooldown = stats.dashCooldownFrames;
        return true;
    }

    /** Vùng làm chậm đặt hệ số này MỖI FRAME (1 = bình thường). */
    public void setSpeedMultiplier(float m) { this.speedMultiplier = m; }

    /** Gió đẩy: cộng dồn trong frame, áp dụng ở update() kế tiếp. */
    public void applyPush(float dx, float dy) { pushX += dx; pushY += dy; }

    // ===== SÁT THƯƠNG =====

    /**
     * Nhận sát thương (đạn quái, va chạm, sét...). Trả true nếu thật sự mất máu.
     * Thứ tự: bất tử / lướt -> khiên -> né đạn -> mất máu, rồi bật bất tử ngắn.
     */
    @Override
    public boolean takeDamage(int damage) {
        if (!isAlive || damage <= 0) return false;
        if (isInvincible() || hasShield()) return false;
        if (stats.dodgeChancePct > 0 && random.nextInt(100) < stats.dodgeChancePct) return false;
        boolean applied = super.takeDamage(damage);
        if (applied && isAlive) invincibleTimer = rules.playerInvincibleAfterHitFrames();
        return applied;
    }

    public boolean isInvincible() { return invincibleTimer > 0 || dashTimer > 0; }

    public boolean hasShield() { return shieldTimer > 0 || skillShieldTimer > 0; }

    // ===== CHIÊU CUỐI =====

    /** Dùng chiêu cuối (phím R). @return true nếu dùng được (đã mở khóa, đã hồi xong, người chơi còn sống) */
    public boolean useSpecialSkill() { return isAlive && specialSkill != null && specialSkill.tryActivate(this); }

    /** Mở khóa Quạ Sấm ngay trong ván (dùng khi thử). */
    public void unlockSpecialSkill() { if (specialSkill == null) specialSkill = new ThunderCrow(); }

    public SpecialSkill getSpecialSkill() { return specialSkill; }

    public boolean hasSpecialSkill() { return specialSkill != null; }

    // ===== VẬT PHẨM =====

    /** Khiên Rơm: nhặt thêm khi đang có khiên chỉ làm mới thời gian. */
    public void activateShield(int frames) { shieldTimer = Math.max(shieldTimer, frames); }

    /** Sâu Đỏ: tăng tốc bắn (thời gian hồi x0.6); nhặt thêm chỉ làm mới thời gian. */
    public void boostFireRate(int frames) {
        fireBoostTimer = Math.max(fireBoostTimer, frames);
        if (weapon != null) weapon.setFireRateMultiplier(FIRE_BOOST_MULTIPLIER);
    }

    /** Ngôi Sao: +1 cấp vũ khí trong màn. @return false nếu chưa có vũ khí hoặc đã tối đa */
    public boolean upgradeWeapon() { return weapon != null && weapon.upgrade(); }

    // ===== EXP, VÀNG, ĐIỂM =====

    /** Cộng EXP (nơi gọi đã nhân rewardMultiplier). Đủ EXP thì lên cấp, có thể lên nhiều cấp một lần. */
    public void gainExp(int amount) {
        if (amount <= 0) return;
        GameData gd = GameData.get();
        exp += amount;
        while (level < gd.maxLevel() && exp >= gd.level(level).expToNext()) {
            exp -= gd.level(level).expToNext();
            levelUp();
        }
        if (level >= gd.maxLevel()) exp = 0;
    }

    /** Lên cấp: máu tối đa theo levels.csv và hồi đầy máu. Điểm kỹ năng tăng theo cấp (mỗi 3 cấp 1 điểm). */
    private void levelUp() {
        level++;
        setMaxHp(GameData.get().level(level).maxHp());
        fullHeal();
        pendingLevelUps++;
    }

    /** HUD gọi mỗi frame để biết có vừa lên cấp không (hiện hiệu ứng); mỗi lần lên cấp trả true đúng một lần. */
    public boolean consumeLevelUp() {
        if (pendingLevelUps > 0) { pendingLevelUps--; return true; }
        return false;
    }

    /** Cộng xu (nơi gọi đã nhân rewardMultiplier). */
    public void addGold(int amount) { if (amount > 0) gold += amount; }

    public void addScore(int amount) { if (amount > 0) score += amount; }

    // ===== KỸ NĂNG =====

    /** Học thêm một cấp kỹ năng (dùng điểm kỹ năng); chỉ số được tính lại ngay. */
    public boolean learnSkill(SkillType t) {
        boolean ok = skillTree.learn(t, level);
        if (ok) refreshStats();
        return ok;
    }

    /** Tính lại chỉ số kỹ năng và áp vào vũ khí. */
    public void refreshStats() {
        stats = PlayerStats.from(skillTree);
        if (weapon != null) weapon.applyModifiers(stats);
        if (stats.skillShieldIntervalFrames > 0 && skillShieldCooldown <= 0 && skillShieldTimer <= 0) {
            skillShieldCooldown = stats.skillShieldIntervalFrames;
        }
    }

    // ===== VŨ KHÍ, ĐẠN =====

    public void setWeapon(Weapon w) {
        this.weapon = w;
        if (w != null) {
            w.applyModifiers(stats);
            if (fireBoostTimer > 0) w.setFireRateMultiplier(FIRE_BOOST_MULTIPLIER);
        }
    }

    public Weapon getWeapon() { return weapon; }

    /** Vũ khí đã đạt cấp tối đa trong màn (Ngôi Sao lúc này chỉ quy đổi ra EXP/xu). */
    public boolean isWeaponAtMatchMax() {
        return weapon != null && weapon.getMatchLevel() >= rules.maxMatchWeaponLevel();
    }

    /** Lấy đạn vừa bắn ra rồi xóa khỏi vũ khí. GameSession gọi mỗi frame sau update(). */
    public List<Projectile> pollProjectiles() {
        return weapon == null ? new java.util.ArrayList<>() : weapon.pollProjectiles();
    }

    // ===== TRUY VẤN =====

    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getGold() { return gold; }
    public int getScore() { return score; }
    public SkillTree getSkillTree() { return skillTree; }
    public PlayerStats getStats() { return stats; }
    public float getMagnetRadius() { return stats.magnetRadius; }
    public float getRewardMultiplier() { return rewardMultiplier; }
    public void setRewardMultiplier(float m) { this.rewardMultiplier = m; }
    public int getExpToNext() { return GameData.get().level(level).expToNext(); }
    public int getAvailableSkillPoints() { return skillTree.getAvailablePoints(level); }
    /** 0..1: tiến độ hồi chiêu lướt (1 = sẵn sàng). */
    public float getDashReadyRatio() {
        if (!stats.hasDash || stats.dashCooldownFrames <= 0) return 1f;
        return 1f - Math.min(1f, dashCooldown / (float) stats.dashCooldownFrames);
    }
    public int getShieldFramesLeft() { return Math.max(shieldTimer, skillShieldTimer); }
    public int getFireBoostFramesLeft() { return fireBoostTimer; }
}
