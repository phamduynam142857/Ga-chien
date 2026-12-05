package gameobject.enemy;

import gameobject.data.StatScale;
import gameobject.type.EnemyType;

/** GÀ BỊ TẨY NÃO: quái cơ bản. Rơi từ trên xuống và lượn sóng sin quanh trục X. Không bắn, chỉ gây sát thương khi va chạm. */
public class BrainwashedChicken extends Enemy {

    private final float startX;
    private float waveTimer = 0f;
    private final float amplitude = 35f;
    private final float frequency = 0.05f;

    public BrainwashedChicken(float x, StatScale scale) {
        this(x, -spriteHeight(EnemyType.BRAINWASHED_CHICKEN), scale);
    }

    public BrainwashedChicken(float x, float y, StatScale scale) {
        super(EnemyType.BRAINWASHED_CHICKEN, x, y, scale);
        this.startX = x;
    }

    @Override
    protected void move() {
        y += speed;
        waveTimer += frequency;
        x = startX + (float) Math.sin(waveTimer) * amplitude;
    }

    public float getAmplitude() { return amplitude; }
}
