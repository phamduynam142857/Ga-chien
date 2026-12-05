package userinterface.widget;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import userinterface.InputManager;

/** Thanh trượt giá trị 0 đến 100: kéo hoặc nhấp chuột, hoặc ←→ (mỗi lần 5) khi đang được chọn. */
public class Slider {

    private final Rectangle bounds;
    private int value;

    public Slider(int x, int y, int w, int h, int value) {
        this.bounds = new Rectangle(x, y, w, h);
        this.value = value;
    }

    /** @return true nếu giá trị vừa thay đổi */
    public boolean update(InputManager in, boolean focused) {
        int old = value;
        if (focused) {
            if (in.consumePressed(KeyEvent.VK_LEFT)) value = Math.max(0, value - 5);
            if (in.consumePressed(KeyEvent.VK_RIGHT)) value = Math.min(100, value + 5);
        }
        if (in.isMouseDown() && bounds.contains(in.getMouseX(), in.getMouseY())) {
            value = Math.round((in.getMouseX() - bounds.x) * 100f / bounds.width);
            value = Math.max(0, Math.min(100, value));
        }
        return value != old;
    }

    public void render(Graphics2D g, boolean focused) {
        int cy = bounds.y + bounds.height / 2;
        g.setColor(new Color(30, 36, 64));
        g.fillRoundRect(bounds.x, cy - 6, bounds.width, 12, 12, 12);
        g.setColor(Theme.BLUE);
        g.fillRoundRect(bounds.x, cy - 6, Math.round(bounds.width * value / 100f), 12, 12, 12);
        int kx = bounds.x + Math.round(bounds.width * value / 100f);
        g.setColor(focused ? Color.WHITE : new Color(200, 210, 240));
        g.fillOval(kx - 9, cy - 9, 18, 18);
        g.setColor(Color.BLACK);
        g.drawOval(kx - 9, cy - 9, 18, 18);
        Theme.text(g, value + "%", bounds.x + bounds.width + 16, cy + 6, Theme.TEXT, 15, true);
    }

    public int getValue() { return value; }
    public void setValue(int v) { this.value = Math.max(0, Math.min(100, v)); }
    public Rectangle getBounds() { return bounds; }
}
