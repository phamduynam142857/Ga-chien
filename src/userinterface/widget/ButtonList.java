package userinterface.widget;

import animation.AudioManager;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import userinterface.InputManager;

/**
 * Nhóm nút có chọn bằng bàn phím (mũi tên, Enter/Space) và bằng chuột (rê để chọn, nhấp để bấm).
 * Nút bị khóa bị bỏ qua khi chọn bằng phím.
 */
public class ButtonList {

    private final List<Button> buttons = new ArrayList<>();
    private int selected = 0;
    private int lastMouseX = -1, lastMouseY = -1;

    public Button add(Button b) {
        buttons.add(b);
        if (!buttons.get(selected).isEnabled() && b.isEnabled()) selected = buttons.size() - 1;
        return b;
    }

    public void clear() { buttons.clear(); selected = 0; }

    /** @return chỉ số nút vừa được bấm (đã chạy onClick), hoặc -1 */
    public int update(InputManager in) {
        int mx = in.getMouseX(), my = in.getMouseY();
        if (mx != lastMouseX || my != lastMouseY) {               // chỉ khi chuột thật sự di chuyển mới đổi lựa chọn
            lastMouseX = mx; lastMouseY = my;
            for (int i = 0; i < buttons.size(); i++) {
                if (buttons.get(i).isEnabled() && buttons.get(i).contains(mx, my) && selected != i) {
                    selected = i;
                    AudioManager.get().play("ui_move");
                }
            }
        }
        if (in.consumePressed(KeyEvent.VK_UP) || in.consumePressed(KeyEvent.VK_LEFT)) move(-1);
        if (in.consumePressed(KeyEvent.VK_DOWN) || in.consumePressed(KeyEvent.VK_RIGHT)) move(1);

        if (in.consumePressed(KeyEvent.VK_ENTER) || in.consumePressed(KeyEvent.VK_SPACE)) return activate(selected);
        if (in.consumeClick()) {
            for (int i = 0; i < buttons.size(); i++) {
                if (buttons.get(i).isEnabled() && buttons.get(i).contains(mx, my)) return activate(i);
            }
        }
        return -1;
    }

    private int activate(int i) {
        if (i < 0 || i >= buttons.size() || !buttons.get(i).isEnabled()) return -1;
        AudioManager.get().play("ui_click");
        buttons.get(i).click();
        return i;
    }

    private void move(int dir) {
        int n = buttons.size();
        for (int step = 1; step <= n; step++) {
            int i = Math.floorMod(selected + dir * step, n);
            if (buttons.get(i).isEnabled()) { selected = i; AudioManager.get().play("ui_move"); return; }
        }
    }

    public void render(Graphics2D g) {
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).render(g, i == selected);
    }

    public void select(int i) { if (i >= 0 && i < buttons.size() && buttons.get(i).isEnabled()) selected = i; }

    public int getSelected() { return selected; }
    public int size() { return buttons.size(); }
    public Button get(int i) { return buttons.get(i); }
}
