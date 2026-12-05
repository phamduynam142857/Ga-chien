package gameobject.hazard;

import animation.GameConfig;
import gameobject.Player;
import gameobject.type.HazardEffect;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * VÙNG GIÓ: dải rộng BAND px chạy hết chiều ngang (gió ngang) hoặc hết chiều dọc (gió dọc), đẩy người chơi theo hướng gió
 * mỗi frame trong lúc ACTIVE. Lúc báo trước chỉ có hai nét đứt ở hai mép dải.
 */
public class WindZone extends Hazard {

    public static final int BAND = 140;

    private final boolean horizontal;
    private final int dir;
    private final float strength;

    /**
     * @param horizontal true: dải nằm ngang (đẩy trái/phải), vị trí là y; false: dải đứng (đẩy lên/xuống), vị trí là x
     * @param dir        +1: sang phải hoặc xuống; -1: sang trái hoặc lên
     */
    public WindZone(boolean horizontal, float position, int dir, float strength, int telegraphFrames, int durationFrames) {
        super(horizontal ? 0 : position, horizontal ? position : 0,
                horizontal ? GameConfig.SCREEN_WIDTH : BAND, horizontal ? BAND : GameConfig.SCREEN_HEIGHT,
                HazardEffect.PUSH, telegraphFrames, durationFrames);
        this.horizontal = horizontal;
        this.dir = dir >= 0 ? 1 : -1;
        this.strength = strength;
    }

    @Override
    public int applyTo(Player p) {
        if (horizontal) p.applyPush(dir * strength, 0);
        else p.applyPush(0, dir * strength);
        return 0;
    }

    @Override
    protected void drawTelegraph(Graphics2D g, float progress) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f + 0.4f * (float) Math.abs(Math.sin(getStateTimer() * 0.2))));
        g.setColor(new Color(210, 235, 255));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{14f, 10f}, 0f));
        if (horizontal) {
            g.drawLine(0, Math.round(y), width, Math.round(y));
            g.drawLine(0, Math.round(y) + height, width, Math.round(y) + height);
        } else {
            g.drawLine(Math.round(x), 0, Math.round(x), height);
            g.drawLine(Math.round(x) + width, 0, Math.round(x) + width, height);
        }
    }

    @Override
    protected void drawActive(Graphics2D g, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.16f * a));
        g.setColor(new Color(200, 230, 255));
        g.fillRect(Math.round(x), Math.round(y), width, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f * a));
        g.setColor(new Color(235, 245, 255));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int t = getStateTimer();
        for (int i = 0; i < 9; i++) {
            float lane = (i + 0.5f) / 9f;
            float len = 46 + (i % 3) * 14;
            float travel = (t * 9f * dir + i * 137) % (horizontal ? width : height);
            if (travel < 0) travel += horizontal ? width : height;
            if (horizontal) {
                float lx = travel, ly = y + height * lane;
                g.drawLine(Math.round(lx), Math.round(ly), Math.round(lx - dir * len), Math.round(ly));
            } else {
                float lx = x + width * lane, ly = travel;
                g.drawLine(Math.round(lx), Math.round(ly), Math.round(lx), Math.round(ly - dir * len));
            }
        }
    }

    public boolean isHorizontal() { return horizontal; }
    public int getDirection() { return dir; }
    public float getStrength() { return strength; }
}
