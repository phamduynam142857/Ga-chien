package userinterface.widget;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Nút bấm hình chữ nhật: rê chuột/chọn bằng phím thì sáng lên, bấm thì chạy onClick. Nút bị khóa thì mờ và không bấm được. */
public class Button {

    private final Rectangle bounds;
    private String label;
    private String subtitle = "";
    private boolean enabled = true;
    private Runnable onClick;
    private Color accent = Theme.BORDER_BLUE;

    public Button(int x, int y, int w, int h, String label, Runnable onClick) {
        this.bounds = new Rectangle(x, y, w, h);
        this.label = label;
        this.onClick = onClick;
    }

    public Button disabled(String why) {
        this.enabled = false;
        this.subtitle = why;
        return this;
    }

    public Button accent(Color c) { this.accent = c; return this; }

    public boolean contains(int mx, int my) { return bounds.contains(mx, my); }

    public void click() { if (enabled && onClick != null) onClick.run(); }

    public void render(Graphics2D g, boolean selected) {
        Color fill = !enabled ? new Color(30, 34, 50, 200)
                : selected ? new Color(50, 70, 130, 235) : new Color(18, 24, 48, 215);
        g.setColor(fill);
        g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 14, 14);
        g.setColor(!enabled ? new Color(90, 95, 115) : selected ? Color.WHITE : accent);
        g.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 14, 14);
        if (selected && enabled) g.drawRoundRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2, 12, 12);

        Color text = enabled ? Theme.TEXT : new Color(130, 135, 155);
        boolean hasSub = !subtitle.isEmpty();
        int cy = bounds.y + bounds.height / 2;
        Theme.centered(g, label, bounds.x + bounds.width / 2, hasSub ? cy - 2 : cy + 6, text, 17, true);
        if (hasSub) Theme.centered(g, subtitle, bounds.x + bounds.width / 2, cy + 14, new Color(150, 155, 175), 11, false);
    }

    public Rectangle getBounds() { return bounds; }
    public boolean isEnabled() { return enabled; }
    public String getLabel() { return label; }
    public void setLabel(String s) { this.label = s; }
}
