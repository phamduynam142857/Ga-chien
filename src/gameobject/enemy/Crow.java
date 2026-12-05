package gameobject.enemy;

import gameobject.data.StatScale;
import gameobject.type.EnemyType;

/**
 * QUẠ: xuất hiện trượt chậm từ trên xuống, khi vào hẳn màn hình thì NHẮM vào vị trí người chơi lúc đó
 * rồi lao thẳng theo hướng đã khóa (không đổi hướng nữa nên né được). Không bắn. Chỉ số theo khung trong UML.
 */
public class Crow extends Enemy {

    private static final float AIM_Y = 40f;

    private float dirX = 0f;
    private float dirY = 1f;
    private boolean aimed = false;

    public Crow(float x, StatScale scale) {
        this(x, -spriteHeight(EnemyType.CROW), scale);
    }

    public Crow(float x, float y, StatScale scale) {
        super(EnemyType.CROW, x, y, scale);
    }

    @Override
    protected void move() {
        if (!aimed) {
            y += speed * 0.5f;
            if (y >= AIM_Y) aim();
            return;
        }
        x += dirX * speed;
        y += dirY * speed;
    }

    private void aim() {
        aimed = true;
        if (getTarget() == null) return;
        float dx = getTarget().getCenterX() - getCenterX();
        float dy = getTarget().getCenterY() - getCenterY();
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len > 1e-3f) {
            dirX = dx / len;
            dirY = dy / len;
        }
    }

    public boolean isAimed() { return aimed; }
}
