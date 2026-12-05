package gameobject.enemy;

import animation.GameConfig;
import gameobject.data.StatScale;
import gameobject.type.EnemyType;

/** VỊT LÍNH: đánh võng zigzag, chạm mép màn hình thì đổi hướng và hạ thấp một nấc. Bắn nhắm vào người chơi (AIMED). */
public class SoldierDuck extends Enemy {

    private int directionX;
    private final float horizontalSpeed;

    public SoldierDuck(float x, StatScale scale) {
        this(x, -spriteHeight(EnemyType.SOLDIER_DUCK), scale);
    }

    public SoldierDuck(float x, float y, StatScale scale) {
        super(EnemyType.SOLDIER_DUCK, x, y, scale);
        this.directionX = x < GameConfig.SCREEN_WIDTH / 2f ? 1 : -1;   // đi vào phía giữa màn hình
        this.horizontalSpeed = 3.0f * scale.speedMult;
    }

    @Override
    protected void move() {
        x += directionX * horizontalSpeed;
        y += speed * 0.6f;
        if (x <= 10) {
            x = 10;
            directionX = 1;
            y += 20;                                   // hạ thấp một nấc khi đổi hướng
        } else if (x + width >= GameConfig.SCREEN_WIDTH - 10) {
            x = GameConfig.SCREEN_WIDTH - 10 - width;
            directionX = -1;
            y += 20;
        }
    }

    public int getDirectionX() { return directionX; }
}
