package userinterface.screen;

import gameobject.manager.GameSession;
import gameobject.type.SkillType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.ConfirmDialog;
import userinterface.widget.SkillTreePanel;
import userinterface.widget.Theme;

/**
 * CÂY KỸ NĂNG (overlay trên Tạm dừng, mở bằng Esc → Cây kỹ năng). Học kỹ năng xong thì lưu hồ sơ và tính lại chỉ số
 * của người chơi đang trong ván (Player.refreshStats), nên kỹ năng có tác dụng ngay.
 * Điều hướng: nút QUAY LẠI (hoặc Esc) về Tạm dừng; nút VỀ MENU (hoặc M, có xác nhận) thoát ván về Menu, vẫn giữ xu và EXP đã nhặt.
 */
public class SkillTreeScreen extends Screen {

    private final Rectangle area = new Rectangle(40, 78, 920, 446);
    private final SkillTreePanel panel = new SkillTreePanel(this::onLearned);
    private final ConfirmDialog confirm = new ConfirmDialog();
    private Button backButton, menuButton;

    @Override
    public void onEnter(Object params) {
        backButton = new Button(40, 536, 200, 42, "QUAY LẠI", manager::popOverlay).accent(Theme.BORDER_GOLD);
        menuButton = new Button(252, 536, 200, 42, "VỀ MENU",
                () -> confirm.open("Thoát về menu? Xu và EXP đã nhặt vẫn được giữ.", manager::quitSessionToMenu)).accent(Theme.BORDER_RED);
    }

    private void onLearned(SkillType t) {
        manager.saveNow();
        GameSession s = manager.getSession();
        if (manager.getCurrentId() == ScreenId.PLAY && s != null) s.getPlayer().refreshStats();
    }

    @Override
    public void update(InputManager in) {
        if (confirm.update(in)) return;
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.popOverlay(); return; }
        if (in.consumePressed(KeyEvent.VK_M)) { menuButton.click(); return; }
        panel.update(in, manager.getProfile(), area);          // chỉ lấy cú nhấp rơi trúng thẻ kỹ năng
        if (in.consumeClick()) {
            int mx = in.getMouseX(), my = in.getMouseY();
            if (backButton.contains(mx, my)) backButton.click();
            else if (menuButton.contains(mx, my)) menuButton.click();
        }
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        Theme.dim(g, 225);
        Theme.outlined(g, "CÂY KỸ NĂNG", 500, 62, new Color(255, 150, 40), 48);
        panel.render(g, manager.getProfile(), area);
        backButton.render(g, false);
        menuButton.render(g, false);
        Theme.text(g, "Esc quay lại   M về menu", 480, 563, Theme.MUTED, 13, false);
        confirm.render(g);
    }
}
