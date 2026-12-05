package userinterface.screen;

import animation.AudioManager;
import animation.GameConfig;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.ButtonList;
import userinterface.widget.ConfirmDialog;
import userinterface.widget.Theme;

/**
 * TẠM DỪNG (overlay trên PlayScreen): màn chơi bên dưới được vẽ nhưng không cập nhật, nên mọi thời gian hồi
 * (tính bằng frame) đứng yên. Tiếp tục thì xóa phím/chuột. Thoát về Menu có xác nhận và vẫn giữ xu, EXP đã nhặt.
 * Cây kỹ năng mở overlay thứ hai; Cài đặt chỉ chỉnh âm lượng (độ khó đổi ở Menu).
 */
public class PauseScreen extends Screen {

    private final ButtonList buttons = new ButtonList();
    private final ConfirmDialog confirm = new ConfirmDialog();

    @Override
    public void onEnter(Object params) {
        AudioManager.get().setDucked(true);
        buttons.clear();
        int w = 300, h = 44, x = (GameConfig.SCREEN_WIDTH - w) / 2, y = 215, gap = 12;
        buttons.add(new Button(x, y, w, h, "TIẾP TỤC", manager::popOverlay).accent(Theme.BORDER_GOLD));
        buttons.add(new Button(x, y + (h + gap), w, h, "CÂY KỸ NĂNG", () -> manager.pushOverlay(ScreenId.SKILL_TREE)));
        buttons.add(new Button(x, y + 2 * (h + gap), w, h, "CÀI ĐẶT", () -> manager.pushOverlay(ScreenId.OPTIONS)));
        buttons.add(new Button(x, y + 3 * (h + gap), w, h, "THOÁT VỀ MENU", () -> confirm.open("Thoát về menu? Xu và EXP đã nhặt vẫn được giữ.", manager::quitSessionToMenu))
                .accent(Theme.BORDER_RED));
    }

    @Override
    public void onExit() { AudioManager.get().setDucked(false); }

    @Override
    public void update(InputManager in) {
        if (confirm.update(in)) return;
        if (in.consumePressed(KeyEvent.VK_P) || in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.popOverlay(); return; }
        buttons.update(in);
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        Theme.dim(g, 150);
        int pw = 380, ph = 330, px = (GameConfig.SCREEN_WIDTH - pw) / 2, py = 135;
        Theme.panel(g, px, py, pw, ph, Theme.BORDER_GOLD);
        Theme.centered(g, "TẠM DỪNG", GameConfig.SCREEN_WIDTH / 2, py + 52, Theme.GOLD, 36, true);
        buttons.render(g);
        confirm.render(g);
    }
}
