package gameobject.enemy;

import animation.Animator;
import animation.GameConfig;
import animation.SpriteCatalog;
import gameobject.Character;
import gameobject.GameObject;
import gameobject.Projectile;
import gameobject.Weapon;
import gameobject.data.EnemyDef;
import gameobject.data.GameData;
import gameobject.data.StatScale;
import gameobject.type.EnemyType;
import gameobject.type.FirePattern;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * LỚP QUÁI CHUNG (abstract). Mọi chỉ số lấy từ enemies.csv qua EnemyDef, đã nhân hệ số độ khó/chu kỳ (StatScale)
 * lúc sinh ra nên khi va chạm không phải nhân lại.
 *
 * update() là TEMPLATE: cập nhật animation, đếm hồi va chạm, gọi move() (quỹ đạo riêng của từng loại quái),
 * cho vũ khí quái tự bắn (chỉ khi quái đã lọt vào màn hình), rồi hủy nếu bay khỏi đáy màn hình.
 * Lớp con chỉ cần viết move() (và drawPlaceholder() nếu muốn hình tạm riêng).
 *
 * Rơi đồ KHÔNG nằm ở đây: quái chết thì CollisionManager phát sự kiện ENEMY_KILLED, DropManager quyết định rơi gì.
 */
public abstract class Enemy extends Character {

    /** Vùng va chạm bằng 80% kích thước hiển thị (cánh và viền ảnh không tính). */
    protected static final float HITBOX_RATIO = 0.8f;
    private static final int OFFSCREEN_MARGIN = 60;
    private static final Random RANDOM = new Random();

    private final EnemyType type;
    private final int damage;
    private final int rewardExp;
    private final int rewardScore;
    private Weapon weapon;
    private GameObject target;
    private int contactTimer = 0;
    private boolean rewardClaimed = false;
    protected boolean showHealthBar;

    protected Enemy(EnemyType type, float x, float y, StatScale scale) {
        super(x, y, spriteWidth(type), spriteHeight(type),
                GameData.get().enemy(type).speed() * scale.speedMult,
                Math.max(1, Math.round(GameData.get().enemy(type).hp() * scale.hpMult)));
        EnemyDef def = GameData.get().enemy(type);
        this.type = type;
        this.damage = Math.round(def.contactDamage() * scale.damageMult);
        this.rewardExp = def.rewardExp();
        this.rewardScore = def.rewardScore();
        this.showHealthBar = def.showHealthBar();
        this.animator = Animator.forSprite(def.sprite()).randomizePhase(RANDOM);
        if (def.firePattern() != FirePattern.NONE) {
            this.weapon = Weapon.createEnemyWeapon(Math.round(def.bulletDamage() * scale.damageMult),
                    def.bulletSpeed(), def.attackCooldownFrames(), def.firePattern(), def.bulletCount());
        }
    }

    /**
     * Constructor cho BOSS (không thuộc 5 loại quái thường): máu, sát thương va chạm, sprite do lớp Boss tự tính
     * theo bosses.csv và độ khó. type = null, không có EXP theo quái (EXP của boss tính theo cả trận).
     */
    protected Enemy(float x, float y, int width, int height, float speed, int hp, int contactDamage,
                    String spriteId, boolean showHealthBar) {
        super(x, y, width, height, speed, hp);
        this.type = null;
        this.damage = contactDamage;
        this.rewardExp = 0;
        this.rewardScore = 0;
        this.showHealthBar = showHealthBar;
        this.animator = Animator.forSprite(spriteId);
    }

    protected static int spriteWidth(EnemyType t) { return SpriteCatalog.get(GameData.get().enemy(t).sprite()).targetW(); }

    protected static int spriteHeight(EnemyType t) { return SpriteCatalog.get(GameData.get().enemy(t).sprite()).targetH(); }

    // ===== MỖI FRAME =====

    @Override
    public final void update() {
        if (!isAlive) return;
        updateAnimation();
        if (contactTimer > 0) contactTimer--;
        move();
        if (weapon != null && isVisible()) {      // quái chưa vào màn hình thì chưa bắn
            weapon.mountOnEnemy(this);
            weapon.update();
        }
        checkOffScreen();
    }

    /** Quỹ đạo di chuyển riêng của từng loại quái. */
    protected abstract void move();

    /** Hủy (không tính là bị hạ, không có thưởng) khi quái bay quá đáy màn hình hoặc xa hai bên. Phía trên không tính vì quái sinh ra ở trên. */
    protected void checkOffScreen() {
        if (y > GameConfig.SCREEN_HEIGHT || x + width < -OFFSCREEN_MARGIN || x > GameConfig.SCREEN_WIDTH + OFFSCREEN_MARGIN) {
            destroy();
        }
    }

    @Override
    public void render(Graphics g) {
        if (!isAlive) return;
        if (!drawSprite(g)) drawPlaceholder(g);
        drawHealthBar(g);
    }

    /** Hình tạm khi chưa có sprite. */
    protected void drawPlaceholder(Graphics g) {
        g.setColor(Color.RED);
        g.fillRect(Math.round(x), Math.round(y), width, height);
    }

    protected void drawHealthBar(Graphics g) {
        if (!showHealthBar) return;
        int barHeight = 4;
        int barY = Math.round(y) - 6;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(Math.round(x), barY, width, barHeight);
        g.setColor(Color.GREEN);
        g.fillRect(Math.round(x), barY, Math.round(width * getHpRatio()), barHeight);
    }

    @Override
    public Rectangle getBounds() {
        int w = Math.round(width * HITBOX_RATIO);
        int h = Math.round(height * HITBOX_RATIO);
        return new Rectangle(Math.round(getCenterX() - w / 2f), Math.round(getCenterY() - h / 2f), w, h);
    }

    // ===== TRẠNG THÁI =====

    /** Quái có ít nhất một phần trong màn hình (chỉ khi đó mới nhận đạn và bắn). */
    public boolean isVisible() {
        return y + height > 0 && y < GameConfig.SCREEN_HEIGHT && x + width > 0 && x < GameConfig.SCREEN_WIDTH;
    }

    /** Boss đang lướt ra khỏi màn thì bất tử; quái thường luôn nhận sát thương. */
    public boolean isInvulnerable() { return false; }

    public boolean isBoss() { return false; }

    /** Đẩy lùi lên trên (chiêu cuối). Lớp con có quỹ đạo phụ thuộc vị trí thì ghi đè. */
    public void knockback(float pixels) { y -= pixels; }

    // ===== THƯỞNG, VA CHẠM =====

    /** true đúng MỘT lần sau khi quái bị hạ bằng sát thương (không tính quái tự bay khỏi màn hình). */
    public boolean claimReward() {
        if (rewardClaimed || !isDead()) return false;
        rewardClaimed = true;
        return true;
    }

    public boolean isContactReady() { return contactTimer <= 0; }

    public void startContactCooldown() { contactTimer = GameData.get().rules().contactCooldownFrames(); }

    // ===== VŨ KHÍ =====

    protected void setWeapon(Weapon w) { this.weapon = w; if (w != null) w.setTarget(target); }

    public Weapon getWeapon() { return weapon; }

    public List<Projectile> pollProjectiles() {
        return weapon == null ? new ArrayList<>() : weapon.pollProjectiles();
    }

    public void setTarget(GameObject t) {
        this.target = t;
        if (weapon != null) weapon.setTarget(t);
    }

    protected GameObject getTarget() { return target; }

    /** Đặt lại máu theo số hit (boss chia nhỏ: máu = số hit x sát thương gốc). */
    public void overrideHealth(int hp) {
        setMaxHp(hp);
        fullHeal();
    }

    // ===== GETTER =====

    public EnemyType getType() { return type; }
    public int getDamage() { return damage; }
    public int getRewardExp() { return rewardExp; }
    public int getRewardScore() { return rewardScore; }
}
