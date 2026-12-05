package gameobject.enemy;

import animation.GameConfig;
import gameobject.data.GameData;
import gameobject.data.StatScale;
import gameobject.type.EnemyType;

/**
 * LÍNH ƯNG: sát thủ trên không, tốc độ cao máu mỏng. Bay theo các CUNG TRÒN nối tiếp: mỗi cung bổ nhào xuống
 * rồi vút lên, tâm cung trôi dần xuống dưới. Xuất phát từ góc trên trái thì quét sang phải, từ góc trên phải thì quét sang trái.
 * Bắn quạt 3 viên.
 */
public class Eagle extends Enemy {

    private final float radiusX;
    private final float radiusY;
    private float arcCenterX;
    private float arcCenterY;
    private float angle = 0f;
    private final float angularSpeed;
    private final float verticalDrift;
    private int sweepDirection;

    public Eagle(float startX, StatScale scale) {
        this(startX, -spriteHeight(EnemyType.EAGLE), scale);
    }

    public Eagle(float startX, float startY, StatScale scale) {
        super(EnemyType.EAGLE, startX, startY, scale);
        // mọi hằng số quỹ đạo tỉ lệ với tốc độ (độ khó, chu kỳ Vô tận)
        float k = speed / GameData.get().enemy(EnemyType.EAGLE).speed();
        this.radiusX = 140f;
        this.radiusY = 100f;
        this.angularSpeed = 0.045f * k;
        this.verticalDrift = 1.8f * k;
        this.sweepDirection = startX < GameConfig.SCREEN_WIDTH / 2f ? 1 : -1;
        this.arcCenterX = sweepDirection == 1 ? startX + radiusX : startX - radiusX;
        this.arcCenterY = startY;
    }

    @Override
    protected void move() {
        angle += angularSpeed;
        x = sweepDirection == 1 ? arcCenterX - radiusX * (float) Math.cos(angle)
                                : arcCenterX + radiusX * (float) Math.cos(angle);
        y = arcCenterY + radiusY * (float) Math.sin(angle);
        arcCenterY += verticalDrift;
        if (angle >= Math.PI) {                         // hết một cung: nối tiếp cung kế, đổi chiều quét
            angle = 0f;
            sweepDirection = -sweepDirection;
            arcCenterX = sweepDirection == 1 ? x + radiusX : x - radiusX;
        }
    }

    @Override
    public void knockback(float pixels) { arcCenterY -= pixels; y -= pixels; }

    public float getAngle() { return angle; }
    public int getSweepDirection() { return sweepDirection; }
}
