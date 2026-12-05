package userinterface;

import java.awt.Graphics2D;

/** Thứ GamePanel chạy mỗi frame. Hiện chỉ có GameManager cài đặt. */
public interface Scene {
    void update(InputManager in);
    void render(Graphics2D g);
    void setFps(double fps);
    /** Cửa sổ mất focus (người chơi bấm sang cửa sổ khác). */
    default void onFocusLost() { }
}
