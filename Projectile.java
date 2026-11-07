package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Lớp ĐẠN (bản tối giản để Weapon dùng được). Kế thừa GameObject.
 * Bay theo hướng (dirX, dirY) với tốc độ speed; ra khỏi màn hình thì tự hủy.
 * (dirX, dirY) là vector hướng ĐÃ CHUẨN HÓA (độ dài 1), ví dụ lên trên: (0, -1), xiên: (0.7, 0.7).
 */
public class Projectile extends GameObject {

    private static final int BULLET_WIDTH = 8;
    private static final int BULLET_HEIGHT = 16;

    private int damage;                 // sát thương gây ra khi trúng
    private float dirX, dirY;           // hướng bay (đã chuẩn hóa)
    private boolean isPlayerProjectile; // true = đạn của người chơi, false = của quái

    public Projectile(float x, float y, int damage, float speed,
                      float dirX, float dirY, boolean isPlayerProjectile) {
        // (x, y) là ĐẦU NÒNG vũ khí. Đuôi đạn chạm đúng đầu nòng, thân đạn bay ra phía trước theo hướng bắn:
        // tâm đạn = điểm spawn + hướng * (nửa chiều dài đạn)
        super(x + dirX * (BULLET_HEIGHT / 2f) - BULLET_WIDTH / 2f,
              y + dirY * (BULLET_HEIGHT / 2f) - BULLET_HEIGHT / 2f,
              BULLET_WIDTH, BULLET_HEIGHT, speed);
        this.damage = damage;
        this.dirX = dirX;
        this.dirY = dirY;
        this.isPlayerProjectile = isPlayerProjectile;
    }

    @Override
    public void update() {
        x += dirX * speed;
        y += dirY * speed;
        if (isOutOfScreen()) {
            destroy();
        }
    }

    /** Vẽ viên đạn xoay theo hướng bay (đạn xiên thì nghiêng theo). */
    @Override
    public void render(Graphics g) {
        // TODO: thay hình chữ nhật bằng sprite khi có ảnh
        Graphics2D g2 = (Graphics2D) g.create();
        // Hình gốc là chữ nhật đứng (hướng lên = góc -90°), nên xoay thêm 90° cho khớp hướng bay
        g2.rotate(Math.atan2(dirY, dirX) + Math.PI / 2, getCenterX(), getCenterY());
        g2.setColor(isPlayerProjectile ? Color.YELLOW : Color.RED);
        g2.fillRect((int) x, (int) y, width, height);
        g2.dispose();
    }

    public int getDamage() { return damage; }
    public boolean isPlayerProjectile() { return isPlayerProjectile; }
}
