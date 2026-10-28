package gameobject;

import java.awt.Color;
import java.awt.Graphics;

/**
 * Lớp ĐẠN (bản tối giản để Weapon dùng được). Kế thừa GameObject.
 * Bay theo hướng (dirX, dirY); ra khỏi màn hình thì tự hủy.
 */
public class Projectile extends GameObject {

    private int damage;                 // sát thương gây ra khi trúng
    private float dirX, dirY;           // hướng bay (ví dụ lên trên: 0, -1)
    private boolean isPlayerProjectile; // true = đạn của người chơi, false = của quái

    public Projectile(float x, float y, int damage, float speed,
                      float dirX, float dirY, boolean isPlayerProjectile) {
        // (x, y) là ĐẦU NÒNG vũ khí. Đuôi đạn chạm đúng đầu nòng, thân đạn bay ra phía trước:
        //  - bay lên (dirY < 0): đạn nằm phía TRÊN điểm spawn  -> top = y - chiều cao đạn
        //  - bay xuống (dirY >= 0): đạn nằm phía DƯỚI điểm spawn -> top = y
        super(x - 4, dirY < 0 ? y - 16 : y, 8, 16, speed);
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

    @Override
    public void render(Graphics g) {
        // TODO: thay hình chữ nhật bằng sprite khi có ảnh
        g.setColor(isPlayerProjectile ? Color.YELLOW : Color.RED);
        g.fillRect((int) x, (int) y, width, height);
    }

    public int getDamage() { return damage; }
    public boolean isPlayerProjectile() { return isPlayerProjectile; }
}
