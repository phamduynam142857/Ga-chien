package userinterface;

import java.awt.event.KeyEvent;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Trạng thái bàn phím và chuột. Sự kiện đến từ luồng giao diện (EDT), game đọc ở luồng vòng lặp
 * nên dùng tập hợp an toàn đa luồng.
 *  - phím GIỮ (di chuyển): isHeld, getMoveX/Y
 *  - phím VỪA NHẤN một lần (Shift lướt, R, P/Esc, Enter): consumePressed; giữ phím không tính lặp
 *  - chuột: vị trí, đang giữ, vừa nhấp (tính khi NHẢ chuột); consumeClick
 * Cuối mỗi frame gọi endFrame() để xóa các cờ "vừa nhấn". Khi đổi màn hoặc mất focus gọi clear().
 */
public class InputManager {

    private final Set<Integer> heldKeys = ConcurrentHashMap.newKeySet();
    private final Set<Integer> pressedKeys = ConcurrentHashMap.newKeySet();
    private volatile int mouseX = -1;
    private volatile int mouseY = -1;
    private volatile boolean mouseDown = false;
    private volatile boolean mouseClicked = false;

    // ===== SỰ KIỆN TỪ GamePanel =====

    public void processKeyPressed(int code) {
        if (heldKeys.add(code)) pressedKeys.add(code);   // bỏ qua lặp phím của hệ điều hành
    }

    public void processKeyReleased(int code) { heldKeys.remove(code); }

    public void processMouseMoved(int x, int y) { mouseX = x; mouseY = y; }

    public void processMousePressed(int x, int y) { mouseX = x; mouseY = y; mouseDown = true; }

    public void processMouseReleased(int x, int y) {
        mouseX = x; mouseY = y;
        if (mouseDown) mouseClicked = true;
        mouseDown = false;
    }

    // ===== ĐỌC TRẠNG THÁI =====

    public boolean isHeld(int code) { return heldKeys.contains(code); }

    /** Trả true đúng một lần cho mỗi lần nhấn phím. */
    public boolean consumePressed(int code) { return pressedKeys.remove(code); }

    /** -1 (A / trái), +1 (D / phải), 0. */
    public int getMoveX() {
        int dx = 0;
        if (isHeld(KeyEvent.VK_A) || isHeld(KeyEvent.VK_LEFT)) dx--;
        if (isHeld(KeyEvent.VK_D) || isHeld(KeyEvent.VK_RIGHT)) dx++;
        return dx;
    }

    /** -1 (W / lên), +1 (S / xuống), 0. */
    public int getMoveY() {
        int dy = 0;
        if (isHeld(KeyEvent.VK_W) || isHeld(KeyEvent.VK_UP)) dy--;
        if (isHeld(KeyEvent.VK_S) || isHeld(KeyEvent.VK_DOWN)) dy++;
        return dy;
    }

    public int getMouseX() { return mouseX; }
    public int getMouseY() { return mouseY; }
    public boolean isMouseDown() { return mouseDown; }

    /** Có phím nào vừa được nhấn trong frame này không (không tiêu thụ). */
    public boolean anyKeyPressed() { return !pressedKeys.isEmpty(); }

    /** Có cú nhấp chuột chưa xử lý không (không tiêu thụ). Dùng khi chưa biết cú nhấp có thuộc về mình không. */
    public boolean peekClick() { return mouseClicked; }

    /** Trả true đúng một lần cho mỗi cú nhấp chuột (đã nhả). */
    public boolean consumeClick() {
        boolean c = mouseClicked;
        mouseClicked = false;
        return c;
    }

    // ===== VÒNG ĐỜI =====

    public void endFrame() {
        pressedKeys.clear();
        mouseClicked = false;
    }

    /** Xóa mọi trạng thái: gọi khi đổi màn, đóng overlay, mất focus, để cú bấm cũ không rơi trúng chỗ khác. */
    public void clear() {
        heldKeys.clear();
        pressedKeys.clear();
        mouseDown = false;
        mouseClicked = false;
    }
}
