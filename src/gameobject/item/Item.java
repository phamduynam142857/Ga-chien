package gameobject.item;

import gameobject.GameObject;
import gameobject.Player;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

/**
 * VẬT PHẨM rơi ra từ quái. Rơi thẳng xuống, Player chạm vào thì nhặt và nhận hiệu ứng.
 * Mỗi loại tự viết applyEffect() riêng (đa hình).
 */
public abstract class Item extends GameObject {

    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 12);

    protected final ItemType type;
    protected int value;                   // giá trị (máu hồi, vàng cộng, số frame buff, EXP...)
    protected boolean isCollected = false;
    protected Color color = Color.WHITE;   // hình dự phòng khi chưa có sprite
    protected String label = "";           // ký tự in giữa item để dễ phân biệt

    protected Item(ItemType type, float x, float y, int width, int height, float speed, int value) {
        super(x, y, width, height, speed);
        this.type = type;
        this.value = value;
    }

    /** Rơi thẳng xuống, ra khỏi màn hình thì hủy. */
    @Override
    public void update() {
        if (!isAlive) return;
        y += speed;
        updateAnimation();
        if (isOutOfScreen()) destroy();
    }

    @Override
    public void render(Graphics g) {
        if (!isAlive || drawSprite(g)) return;

        g.setColor(color);
        g.fillOval((int) x, (int) y, width, height);
        g.setColor(Color.BLACK);
        g.drawOval((int) x, (int) y, width, height);

        if (!label.isEmpty()) {
            g.setFont(LABEL_FONT);
            FontMetrics fm = g.getFontMetrics();
            int tx = (int) x + (width - fm.stringWidth(label)) / 2;
            int ty = (int) y + (height + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(label, tx, ty);
        }
    }

    /** Hiệu ứng lên người chơi khi nhặt. */
    public abstract void applyEffect(Player player);

    public boolean checkPlayerCollision(Player player) {
        return isAlive && !isCollected && intersects(player);
    }

    /** Nhặt item: áp hiệu ứng một lần rồi hủy. */
    public void collect(Player player) {
        if (isCollected) return;
        isCollected = true;
        applyEffect(player);
        destroy();
    }

    public ItemType getType() { return type; }
    public int getValue() { return value; }
    public boolean isCollected() { return isCollected; }
}
