package gameobject.hazard;

import animation.GameConfig;
import gameobject.type.HazardEffect;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

/** VẠCH BÁO TRƯỚC LƯỚT: dải đỏ nằm ngang hết chiều ngang màn hình, mũi tên chỉ sang trái. Không gây hại, chỉ báo boss sắp lướt qua. */
public class WarningLine extends Hazard {

    public WarningLine(float y, int height, int telegraphFrames) {
        super(0, y, GameConfig.SCREEN_WIDTH, height, HazardEffect.NONE, telegraphFrames, 1);
    }

    @Override
    public boolean isOverlay() { return true; }

    @Override
    protected void drawTelegraph(Graphics2D g, float progress) {
        float blink = 0.5f + 0.5f * (float) Math.abs(Math.sin(getStateTimer() * (0.1 + 0.25 * progress)));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f + 0.22f * blink));
        g.setColor(new Color(255, 40, 40));
        g.fillRect(0, Math.round(y), width, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f + 0.4f * blink));
        g.setColor(new Color(255, 90, 80));
        g.drawLine(0, Math.round(y), width, Math.round(y));
        g.drawLine(0, Math.round(y) + height, width, Math.round(y) + height);
        int cy = Math.round(y + height / 2f);
        g.setColor(new Color(255, 230, 120));
        for (int i = 0; i < 4; i++) {                       // các mũi tên « trôi sang trái
            int ax = GameConfig.SCREEN_WIDTH - 90 - ((getStateTimer() * 6 + i * 230) % 920);
            if (ax < 20) ax += 920;
            g.fillPolygon(new int[]{ax, ax + 26, ax + 26}, new int[]{cy, cy - 15, cy + 15}, 3);
        }
    }

    @Override
    protected void drawActive(Graphics2D g, float alpha) { }
}
