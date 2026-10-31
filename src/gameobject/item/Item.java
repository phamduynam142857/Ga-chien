package gameobject.item;

import gameobject.GameObject;
import gameobject.Player;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

public abstract class Item extends GameObject {

    protected int value;                   // giá trị (máu hồi, vàng cộng, số frame buff...)
    protected boolean isCollected = false;
    protected Color color = Color.WHITE;   // tạm dùng màu, sau thay bằng sprite
    protected String label = "";           // ký tự in giữa item để dễ phân biệt

    public Item(float x, float y, int width, int height, float speed, int value) {
        super(x, y, width, height, speed);
        this.value = value;
    }

    /** Item rơi thẳng xuống, ra khỏi màn hình thì hủy. */
    @Override
    public void update() {
        y += speed;
        if (isOutOfScreen()) destroy();
    }

    @Override
    public void render(Graphics g) {
        g.setColor(color);
        g.fillOval((int) x, (int) y, width, height);
        g.setColor(Color.BLACK);
        g.drawOval((int) x, (int) y, width, height);

        if (!label.isEmpty()) {
            g.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g.getFontMetrics();
            int tx = (int) x + (width - fm.stringWidth(label)) / 2;
            int ty = (int) y + (height + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(label, tx, ty);
        }
    }

    /** Mỗi loại item tự viết hiệu ứng riêng (đa hình). */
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

    public int getValue() { return value; }
    public boolean isCollected() { return isCollected; }
}
