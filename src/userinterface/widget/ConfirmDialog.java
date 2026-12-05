package userinterface.widget;

import animation.GameConfig;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import userinterface.InputManager;

/** Hộp xác nhận Có/Không chặn mọi thao tác khác khi đang mở. Y/Enter = Có, N/Esc = Không. */
public class ConfirmDialog {

    private static final int W = 560, H = 170;

    private boolean open = false;
    private String message = "";
    private String detail = "";
    private Runnable onYes;
    private final ButtonList buttons = new ButtonList();

    public void open(String message, Runnable onYes) { open(message, "", onYes); }

    /** Có thêm một dòng chi tiết nhỏ dưới câu hỏi (ví dụ cảnh báo không thể hoàn tác). */
    public void open(String message, String detail, Runnable onYes) {
        this.message = message;
        this.detail = detail == null ? "" : detail;
        this.onYes = onYes;
        this.open = true;
        int x = (GameConfig.SCREEN_WIDTH - W) / 2, y = (GameConfig.SCREEN_HEIGHT - H) / 2;
        buttons.clear();
        buttons.add(new Button(x + 90, y + H - 64, 140, 40, "CÓ", () -> { open = false; if (this.onYes != null) this.onYes.run(); }));
        buttons.add(new Button(x + W - 230, y + H - 64, 140, 40, "KHÔNG", () -> open = false));
        buttons.get(1).accent(Theme.BORDER_RED);
        // mặc định chọn KHÔNG cho an toàn
        buttons.select(1);
    }

    public boolean isOpen() { return open; }

    /** Trả true khi hộp đang mở (đã nhận input, màn bên dưới không được xử lý input). */
    public boolean update(InputManager in) {
        if (!open) return false;
        if (in.consumePressed(KeyEvent.VK_Y)) { open = false; if (onYes != null) onYes.run(); return true; }
        if (in.consumePressed(KeyEvent.VK_N) || in.consumePressed(KeyEvent.VK_ESCAPE)) { open = false; return true; }
        buttons.update(in);
        return true;
    }

    public void render(Graphics2D g) {
        if (!open) return;
        Theme.dim(g, 140);
        int x = (GameConfig.SCREEN_WIDTH - W) / 2, y = (GameConfig.SCREEN_HEIGHT - H) / 2;
        Theme.panel(g, x, y, W, H, Theme.BORDER_GOLD);
        Theme.centered(g, message, GameConfig.SCREEN_WIDTH / 2, detail.isEmpty() ? y + 62 : y + 52, Theme.TEXT, 17, true);
        if (!detail.isEmpty()) Theme.centered(g, detail, GameConfig.SCREEN_WIDTH / 2, y + 82, Theme.MUTED, 13, false);
        buttons.render(g);
    }
}
