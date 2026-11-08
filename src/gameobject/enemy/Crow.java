package gameobject.enemy;

import gameobject.GameObject;
import gameobject.item.ItemFactory;
import gameobject.item.ItemType;

import java.awt.Color;
import java.awt.Graphics;

/**
 * QUẠ (KHUNG, chỉ số tạm): quái lao nhanh.
 * Quỹ đạo: lúc bắt đầu di chuyển, nhắm vào vị trí người chơi rồi lao thẳng theo hướng đó.
 * Không bắn đạn, chỉ gây sát thương va chạm.
 */
public class Crow extends Enemy {

    private float dirX = 0f;
    private float dirY = 1f;      // mặc định lao thẳng xuống nếu không có mục tiêu
    private boolean aimed = false;

    public Crow(float x) {
        this(x, -30);
    }

    public Crow(float x, float y) {
        // width=36, height=30, speed=3.5, hp=20, damage=12, exp=15, gold=8
        super(x, y, 36, 30, 3.5f, 20, 12, 15, 8);
        this.dropTable = new ItemFactory.DropTable(40)
                .add(ItemType.COIN, 50)
                .add(ItemType.PADDY, 20);
    }

    @Override
    protected void move() {
        if (!aimed) aim();
        x += dirX * speed;
        y += dirY * speed;
    }

    /** Chốt hướng lao về phía người chơi (chỉ khi mục tiêu nằm phía dưới). */
    private void aim() {
        aimed = true;
        GameObject t = getTarget();
        if (t == null) return;
        float dx = t.getCenterX() - getCenterX();
        float dy = t.getCenterY() - getCenterY();
        float len = (float) Math.hypot(dx, dy);
        if (len > 0 && dy > 0) {
            dirX = dx / len;
            dirY = dy / len;
        }
    }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(40, 40, 50));
        g.fillOval((int) x, (int) y, width, height);
    }
}
