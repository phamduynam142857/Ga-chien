package userinterface.widget;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;

/** Màu, phông chữ và hàm vẽ cơ bản dùng chung cho mọi giao diện (khớp phong cách ảnh thiết kế Cây kỹ năng). Toàn bộ vẽ bằng code. */
public final class Theme {

    public static final Color PANEL = new Color(10, 14, 30, 205);
    public static final Color PANEL_BORDER = new Color(120, 140, 200, 175);
    public static final Color TEXT = Color.WHITE;
    public static final Color MUTED = new Color(185, 195, 225);
    public static final Color GOLD = new Color(255, 215, 0);
    public static final Color RED = new Color(235, 80, 70);
    public static final Color GREEN = new Color(80, 205, 100);
    public static final Color BLUE = new Color(90, 150, 255);
    public static final Color BORDER_RED = new Color(235, 100, 80);
    public static final Color BORDER_BLUE = new Color(90, 200, 240);
    public static final Color BORDER_GOLD = new Color(250, 200, 60);

    private static final Map<Integer, Font> FONTS = new HashMap<>();

    private Theme() { }

    public static Font font(int size, boolean bold) {
        return FONTS.computeIfAbsent(size * 2 + (bold ? 1 : 0), k -> new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
    }

    public static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    // ===== CHỮ =====

    /** Chữ có bóng đen lệch 1 px. */
    public static void text(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(Color.BLACK);
        g.drawString(s, x + 1, y + 1);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    public static void text(Graphics2D g, String s, int x, int y, Color c, int size, boolean bold) {
        g.setFont(font(size, bold));
        text(g, s, x, y, c);
    }

    /** Chữ căn giữa theo trục X tại centerX. */
    public static void centered(Graphics2D g, String s, int centerX, int y, Color c, int size, boolean bold) {
        g.setFont(font(size, bold));
        FontMetrics fm = g.getFontMetrics();
        text(g, s, centerX - fm.stringWidth(s) / 2, y, c);
    }

    /** Chữ có viền đen dày (dùng cho tên wave, WARNING). */
    public static void outlined(Graphics2D g, String s, int centerX, int y, Color c, int size) {
        g.setFont(font(size, true));
        int x = centerX - g.getFontMetrics().stringWidth(s) / 2;
        g.setColor(Color.BLACK);
        for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) if (dx != 0 || dy != 0) g.drawString(s, x + dx, y + dy);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    public static int textWidth(Graphics2D g, String s, int size, boolean bold) {
        return g.getFontMetrics(font(size, bold)).stringWidth(s);
    }

    // ===== KHUNG, THANH =====

    public static void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(PANEL);
        g.fillRoundRect(x, y, w, h, 16, 16);
        g.setColor(PANEL_BORDER);
        g.drawRoundRect(x, y, w, h, 16, 16);
    }

    public static void panel(Graphics2D g, int x, int y, int w, int h, Color border) {
        g.setColor(PANEL);
        g.fillRoundRect(x, y, w, h, 16, 16);
        g.setColor(border);
        g.drawRoundRect(x, y, w, h, 16, 16);
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 14, 14);
    }

    public static void bar(Graphics2D g, int x, int y, int w, int h, float ratio, Color fill, Color back) {
        g.setColor(back);
        g.fillRoundRect(x, y, w, h, h, h);
        float r = Math.max(0f, Math.min(1f, ratio));
        if (r > 0) {
            g.setColor(fill);
            g.fillRoundRect(x, y, Math.max(h, Math.round(w * r)), h, h, h);
        }
        g.setColor(new Color(255, 255, 255, 120));
        g.drawRoundRect(x, y, w, h, h, h);
    }

    /** Ngắt dòng theo chiều rộng tối đa (theo từ). */
    public static java.util.List<String> wrap(Graphics2D g, String text, int size, boolean bold, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        FontMetrics fm = g.getFontMetrics(font(size, bold));
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) <= maxWidth || line.length() == 0) {
                line = new StringBuilder(candidate);
            } else {
                lines.add(line.toString());
                line = new StringBuilder(word);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    public static void dim(Graphics2D g, int alpha) {
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, animation.GameConfig.SCREEN_WIDTH, animation.GameConfig.SCREEN_HEIGHT);
    }
}
