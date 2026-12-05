package gameobject.item;

import animation.Animator;
import animation.GameConfig;
import gameobject.GameObject;
import gameobject.Player;
import gameobject.data.GameData;
import gameobject.data.ItemDef;
import gameobject.type.ItemType;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Lớp vật phẩm (abstract). Kích thước, tốc độ rơi, giá trị lấy từ items.csv (kích thước giữ nguyên như code gốc).
 * Rơi thẳng xuống; bị HÚT về người chơi khi vào bán kính Hút Xu hoặc khi boss chết (Cốt truyện, Đấu Boss).
 * Mỗi loại tự viết hiệu ứng riêng ở applyEffect() (đa hình).
 */
public abstract class Item extends GameObject {

    private static final float MAGNET_SPEED = 9f;
    private static final int OFFSCREEN_MARGIN = 30;

    protected final ItemType type;
    protected final int value;
    protected boolean isCollected = false;
    private boolean magnetized = false;
    private GameObject magnetTarget;

    /** (centerX, centerY) là tâm vật phẩm, thường là chỗ quái vừa chết. */
    protected Item(ItemType type, float centerX, float centerY) {
        super(0, 0, GameData.get().item(type).size(), GameData.get().item(type).size(),
                GameData.get().item(type).fallSpeed());
        ItemDef def = GameData.get().item(type);
        this.type = type;
        this.value = def.value();
        this.x = centerX - width / 2f;
        this.y = centerY - height / 2f;
        this.animator = Animator.forSprite(def.sprite());
    }

    @Override
    public void update() {
        if (!isAlive) return;
        updateAnimation();
        if (magnetized && magnetTarget != null && magnetTarget.isAlive()) {
            float dx = magnetTarget.getCenterX() - getCenterX();
            float dy = magnetTarget.getCenterY() - getCenterY();
            float dist = (float) Math.sqrt(dx * dx + dy * dy);
            if (dist <= MAGNET_SPEED) {
                x += dx;
                y += dy;
            } else {
                x += dx / dist * MAGNET_SPEED;
                y += dy / dist * MAGNET_SPEED;
            }
        } else {
            y += speed;
        }
        // chỉ hủy khi rơi quá đáy hoặc xa hai bên (phía trên không tính vì vật phẩm có thể sinh sát mép trên)
        if (y > GameConfig.SCREEN_HEIGHT || x + width < -OFFSCREEN_MARGIN || x > GameConfig.SCREEN_WIDTH + OFFSCREEN_MARGIN) {
            destroy();
        }
    }

    @Override
    public void render(Graphics g) {
        if (!isAlive) return;
        if (!drawSprite(g)) {
            g.setColor(Color.YELLOW);
            g.fillOval(Math.round(x), Math.round(y), width, height);
        }
    }

    /** Mỗi loại vật phẩm tự viết hiệu ứng lên người chơi. */
    public abstract void applyEffect(Player player);

    /** Nhặt khi chạm vào thân máy bay (dùng toàn bộ khung hình, rộng hơn vùng trúng đạn cho dễ nhặt). */
    public boolean checkPlayerCollision(Player player) {
        if (!isAlive || isCollected) return false;
        Rectangle body = new Rectangle(Math.round(player.getX()), Math.round(player.getY()), player.getWidth(), player.getHeight());
        return getBounds().intersects(body);
    }

    /** Nhặt vật phẩm: áp hiệu ứng đúng một lần rồi hủy. */
    public void collect(Player player) {
        if (isCollected) return;
        isCollected = true;
        applyEffect(player);
        destroy();
    }

    /** Bắt đầu bay về phía target (Hút Xu, sau khi hạ boss). */
    public void attractTo(GameObject target) {
        this.magnetized = true;
        this.magnetTarget = target;
    }

    public boolean isMagnetized() { return magnetized; }
    public ItemType getType() { return type; }
    public int getValue() { return value; }
    public boolean isCollected() { return isCollected; }
}
