package gameobject.enemy;

import gameobject.item.ItemFactory;
import gameobject.item.ItemType;

import java.awt.Color;
import java.awt.Graphics;

/**
 * GÀ BỊ TẨY NÃO: quái thường cơ bản nhất.
 * Quỹ đạo: bay từ trên xuống kết hợp lượn sóng sin quanh trục X. Không bắn đạn, chỉ gây sát thương va chạm.
 */
public class BrainwashedChicken extends Enemy {

    private final float startX;
    private float waveTimer = 0f;
    private float amplitude;
    private float frequency;

    public BrainwashedChicken(float x) {
        this(x, -40);
    }

    public BrainwashedChicken(float x, float y) {
        // width=40, height=40, speed=2, hp=25, damage=10, exp=10, gold=5
        this(x, y, 2.0f, 25, 35.0f, 0.05f);
    }

    /** Constructor tùy biến (dùng cho các màn độ khó cao). */
    public BrainwashedChicken(float x, float y, float speed, int hp, float amplitude, float frequency) {
        super(x, y, 40, 40, speed, hp, 10, 10, 5);
        this.startX = x;
        this.amplitude = amplitude;
        this.frequency = frequency;
        this.dropTable = new ItemFactory.DropTable(50)
                .add(ItemType.COIN, 50)
                .add(ItemType.PADDY, 30);
    }

    @Override
    protected void move() {
        y += speed;
        waveTimer += frequency;
        x = startX + (float) Math.sin(waveTimer) * amplitude;
    }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(160, 80, 200));
        g.fillOval((int) x, (int) y, width, height);
    }

    public float getAmplitude() { return amplitude; }
    public void setAmplitude(float amplitude) { this.amplitude = amplitude; }
    public float getFrequency() { return frequency; }
    public void setFrequency(float frequency) { this.frequency = frequency; }
}
