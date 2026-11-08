package gameobject.enemy;

import gameobject.Character;
import gameobject.GameObject;
import gameobject.Projectile;
import gameobject.Weapon;
import gameobject.item.Item;
import gameobject.item.ItemFactory;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Collections;
import java.util.List;

/**
 * LỚP QUÁI CHUNG (abstract). Kế thừa Character (có hp, takeDamage, heal).
 *
 * update() và render() là KHUÔN MẪU (template method), lớp con KHÔNG ghi đè mà chỉ viết:
 *   - move():            quỹ đạo di chuyển riêng (Strategy theo kịch bản)
 *   - drawPlaceholder(): hình dự phòng khi chưa có sprite (tùy chọn)
 *   - setWeapon(...):    vũ khí quái (nếu quái biết bắn); hồi chiêu nằm trong Weapon
 *   - dropTable:         bảng tỉ lệ rơi đồ riêng (tùy chọn)
 *
 * Phần thưởng (EXP, vàng, điểm, vật phẩm) do CollisionManager cộng cho Player khi quái chết (claimReward()).
 */
public abstract class Enemy extends Character {

    /** Sau mỗi lần va chạm Player, quái phải chờ chừng này frame mới va chạm tiếp (tránh trừ máu mỗi frame). */
    public static final int CONTACT_COOLDOWN_FRAMES = 40;

    private final int damage;       // sát thương gây ra khi va chạm Player
    private final int rewardExp;
    private final int rewardGold;

    private Weapon weapon;          // null = quái không bắn
    private GameObject target;      // mục tiêu để nhắm (thường là Player)
    private int contactTimer = 0;
    private boolean rewardClaimed = false;

    protected boolean showHealthBar = false;                       // boss / quái trâu đặt true
    protected ItemFactory.DropTable dropTable = ItemFactory.DEFAULT_TABLE;

    protected Enemy(float x, float y, int width, int height, float speed,
                    int hp, int damage, int rewardExp, int rewardGold) {
        super(x, y, width, height, speed, hp);
        this.damage = damage;
        this.rewardExp = rewardExp;
        this.rewardGold = rewardGold;
    }

    // ===== KHUÔN MẪU =====

    /** Lớp con viết quỹ đạo di chuyển ở đây. */
    protected abstract void move();

    @Override
    public final void update() {
        if (!isAlive) return;
        move();
        if (contactTimer > 0) contactTimer--;
        updateAnimation();
        attack();
        checkOffScreen();
    }

    @Override
    public final void render(Graphics g) {
        if (!isAlive) return;
        if (!drawSprite(g)) drawPlaceholder(g);
        drawHealthBar(g);
    }

    /** Hình dự phòng khi chưa có sprite. Lớp con ghi đè để đổi màu/hình. */
    protected void drawPlaceholder(Graphics g) {
        g.setColor(Color.RED);
        g.fillRect((int) x, (int) y, width, height);
    }

    // ===== TẤN CÔNG =====

    /**
     * Tấn công: gắn vũ khí vào quái và để vũ khí tự bắn theo hồi chiêu của nó.
     * Chỉ bắn khi đã vào màn hình. Lớp con có thể ghi đè cho kiểu tấn công đặc biệt.
     */
    public void attack() {
        if (weapon == null || y + height <= 0) return;
        weapon.mountOnEnemy(this);
        weapon.update();
    }

    /** Lấy đạn quái vừa bắn (GamePanel gọi mỗi frame). */
    public List<Projectile> pollProjectiles() {
        if (weapon == null) return Collections.emptyList();
        return weapon.pollProjectiles();
    }

    // ===== VẬT PHẨM VÀ PHẦN THƯỞNG =====

    /** Rơi vật phẩm khi chết theo dropTable. @return Item mới hoặc null nếu không rơi. */
    public Item dropItem() {
        return ItemFactory.createRandom(getCenterX(), getCenterY(), dropTable);
    }

    /**
     * Nhận thưởng đúng MỘT lần khi quái chết do hết máu (không tính quái bay ra khỏi màn hình).
     * @return true nếu lần này mới được nhận thưởng
     */
    public boolean claimReward() {
        if (!isDead() || rewardClaimed) return false;
        rewardClaimed = true;
        return true;
    }

    // ===== VA CHẠM VỚI PLAYER =====

    public boolean isContactReady() { return contactTimer <= 0; }

    public void startContactCooldown() { contactTimer = CONTACT_COOLDOWN_FRAMES; }

    // ===== KỸ NĂNG ĐẶC BIỆT CỦA PLAYER =====

    /** Boss ghi đè trả true: chịu sát thương giảm và không bị đẩy lùi. */
    public boolean isBoss() { return false; }

    /**
     * Đẩy lùi lên phía trên (khi trúng Tiếng Gáy Thần Sấm).
     * Quái có quỹ đạo tính theo vị trí tuyệt đối (Eagle) hoặc có điểm chốt (RobotChicken) ghi đè hàm này.
     */
    public void knockback(float pixels) {
        y = Math.max(y - pixels, -height / 2f);
    }

    // ===== HÀM HỖ TRỢ =====

    protected void checkOffScreen() {
        if (isOutOfScreen()) destroy();
    }

    protected void drawHealthBar(Graphics g) {
        if (!showHealthBar) return;
        int barHeight = 4;
        int barY = (int) y - 6;
        g.setColor(Color.DARK_GRAY);
        g.fillRect((int) x, barY, width, barHeight);
        g.setColor(Color.GREEN);
        g.fillRect((int) x, barY, (int) (width * getHpRatio()), barHeight);
    }

    /** Trang bị vũ khí cho quái (gọi trong constructor lớp con). */
    protected void setWeapon(Weapon weapon) {
        this.weapon = weapon;
        if (weapon != null) {
            weapon.setTarget(target);
            weapon.resetCooldown();
        }
    }

    /** Đặt mục tiêu để nhắm bắn / lao tới (EnemyFactory gọi khi tạo quái). */
    public void setTarget(GameObject target) {
        this.target = target;
        if (weapon != null) weapon.setTarget(target);
    }

    protected GameObject getTarget() { return target; }

    public Weapon getWeapon() { return weapon; }
    public int getDamage() { return damage; }
    public int getRewardExp() { return rewardExp; }
    public int getRewardGold() { return rewardGold; }
    /** Điểm thưởng = EXP x 10. */
    public int getRewardScore() { return rewardExp * 10; }
}
