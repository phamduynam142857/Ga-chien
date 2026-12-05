package gameobject.enemy;

import animation.GameConfig;
import gameobject.data.StatScale;
import gameobject.type.EnemyType;
import java.awt.Color;
import java.awt.Graphics;

/** GÀ ROBOT: quái bọc thép (tanker). Bay xuống chốt ở độ cao targetY rồi tuần tra ngang qua lại. Bắn quạt 2 viên. Có thanh máu. */
public class RobotChicken extends Enemy {

    private float targetY;
    private boolean reachedTargetY = false;
    private int patrolDirection = 1;

    public RobotChicken(float x, StatScale scale) {
        this(x, -spriteHeight(EnemyType.ROBOT_CHICKEN), scale);
    }

    public RobotChicken(float x, float y, StatScale scale) {
        super(EnemyType.ROBOT_CHICKEN, x, y, scale);
        this.targetY = 80f;
    }

    @Override
    protected void move() {
        if (!reachedTargetY) {
            y += speed;
            if (y >= targetY) {
                y = targetY;
                reachedTargetY = true;
            }
            return;
        }
        if (y < targetY) y = Math.min(targetY, y + speed);   // bị đẩy lùi thì từ từ trở về chốt
        x += patrolDirection * speed;
        if (x <= 20) {
            x = 20;
            patrolDirection = 1;
        } else if (x + width >= GameConfig.SCREEN_WIDTH - 20) {
            x = GameConfig.SCREEN_WIDTH - 20 - width;
            patrolDirection = -1;
        }
    }

    @Override
    public void knockback(float pixels) { if (reachedTargetY) y -= pixels * 0.5f; else y -= pixels; }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(110, 115, 125));
        g.fillRoundRect(Math.round(x), Math.round(y), width, height, 10, 10);
    }

    public float getTargetY() { return targetY; }
    public boolean isReachedTargetY() { return reachedTargetY; }
    public int getPatrolDirection() { return patrolDirection; }
}
