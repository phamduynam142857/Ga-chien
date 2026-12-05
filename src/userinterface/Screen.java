package userinterface;

import java.awt.Graphics2D;

/**
 * Một giao diện của game (mô hình State). GameManager giữ giao diện hiện tại và các overlay xếp chồng.
 * Overlay (Pause, Cây kỹ năng, hộp xác nhận): màn bên dưới vẫn được VẼ nhưng không được CẬP NHẬT.
 */
public abstract class Screen {

    protected final GameManager manager = GameManager.getInstance();

    /** Vào giao diện; params do nơi yêu cầu chuyển truyền vào (SessionConfig, StageResult...). */
    public abstract void onEnter(Object params);

    public void onExit() { }

    public abstract void update(InputManager in);

    public abstract void render(Graphics2D g);
}
