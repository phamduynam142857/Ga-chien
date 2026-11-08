package userinterface;

import java.awt.event.KeyEvent;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giữ TRẠNG THÁI PHÍM cho game (không in ra console, không xử lý logic game).
 *  - Phím giữ (di chuyển): đọc bằng getMoveX() / getMoveY() mỗi frame.
 *  - Phím bấm một lần (kỹ năng, tạm dừng, xác nhận): đọc bằng consumeXxx(); đọc xong cờ tự tắt.
 *    Giữ phím không bị lặp lại nhờ lọc sự kiện auto-repeat của hệ điều hành.
 *
 * Điều khiển: WASD / mũi tên = di chuyển, Space = Tiếng Gáy Thần Sấm, P / Esc = tạm dừng, Enter = chơi lại.
 * Các hàm được gọi từ luồng giao diện (EDT) và đọc từ luồng game, nên dùng cấu trúc an toàn luồng.
 */
public class InputManager {

    private final Set<Integer> heldKeys = ConcurrentHashMap.newKeySet();
    private volatile boolean skillPressed;
    private volatile boolean pausePressed;
    private volatile boolean confirmPressed;

    public void processKeyPressed(int keyCode) {
        if (!heldKeys.add(keyCode)) return;      // bỏ qua auto-repeat
        switch (keyCode) {
            case KeyEvent.VK_SPACE -> skillPressed = true;
            case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> pausePressed = true;
            case KeyEvent.VK_ENTER -> confirmPressed = true;
            default -> { }
        }
    }

    public void processKeyReleased(int keyCode) {
        heldKeys.remove(keyCode);
    }

    /** Quên hết phím đang giữ (khi cửa sổ mất focus). */
    public void clear() {
        heldKeys.clear();
        skillPressed = false;
        pausePressed = false;
        confirmPressed = false;
    }

    /** -1 = trái, 0 = đứng yên, 1 = phải. */
    public int getMoveX() {
        return axis(KeyEvent.VK_D, KeyEvent.VK_RIGHT) - axis(KeyEvent.VK_A, KeyEvent.VK_LEFT);
    }

    /** -1 = lên, 0 = đứng yên, 1 = xuống. */
    public int getMoveY() {
        return axis(KeyEvent.VK_S, KeyEvent.VK_DOWN) - axis(KeyEvent.VK_W, KeyEvent.VK_UP);
    }

    private int axis(int key1, int key2) {
        return (heldKeys.contains(key1) || heldKeys.contains(key2)) ? 1 : 0;
    }

    public boolean consumeSkillPressed() {
        boolean result = skillPressed;
        skillPressed = false;
        return result;
    }

    public boolean consumePausePressed() {
        boolean result = pausePressed;
        pausePressed = false;
        return result;
    }

    public boolean consumeConfirmPressed() {
        boolean result = confirmPressed;
        confirmPressed = false;
        return result;
    }
}
