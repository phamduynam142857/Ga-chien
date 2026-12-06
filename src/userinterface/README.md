# userinterface — Cửa sổ game, vòng lặp 80 FPS, điều phối màn hình và nhập phím chuột

## 1. Mục đích

Đây là lớp **giao diện**: mở cửa sổ, chạy vòng lặp cố định 80 FPS, nhận phím và chuột, và quyết định **đang ở màn hình nào** (Menu, Chơi, Kết quả, Cửa hàng...).
Thư mục này chỉ chứa phần khung điều phối; từng màn hình nằm ở [`screen/`](screen/README.md), thành phần dùng lại (nút, thanh trượt, HUD) ở [`widget/`](widget/README.md). Luật chơi **không** nằm ở đây mà ở `gameobject/` (đặc biệt `manager/GameSession`).

<table>
  <tr>
    <td align="center" width="50%"><img src="../../docs/images/menu.png" alt="Menu" /><br><b>MenuScreen</b><br>Màn hình đầu tiên sau Loading</td>
    <td align="center" width="50%"><img src="../../docs/images/pause.png" alt="Tạm dừng" /><br><b>Overlay</b><br>Tạm dừng nằm đè lên màn chơi</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `GameFrame.java` | Cửa sổ 1000×600 không đổi kích thước; có `main`; lưu hồ sơ khi đóng cửa sổ |
| `GamePanel.java` | Chạy vòng lặp 80 FPS, chuyển phím/chuột vào `InputManager`, vẽ bằng bộ đệm kép |
| `InputManager.java` | Phím giữ, phím vừa nhấn một lần, chuột (cú nhấp tính khi nhả chuột) |
| `Scene.java` | Giao diện mà `GamePanel` chạy mỗi frame: `update`, `render`, `setFps` |
| `Screen.java`, `ScreenId.java` | Lớp cha một màn hình (mẫu State) và mã 15 màn hình |
| `GameManager.java` | Bộ điều phối (Singleton + State): màn hiện tại, overlay, đổi màn, luồng cốt truyện, lưu game |
| `screen/`, `widget/` | Các màn hình cụ thể; thành phần giao diện dùng chung |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction LR

class GameFrame {
    +main(String[] args) void
}
class GamePanel {
    +run() void
}
class InputManager {
    +isHeld(int code) boolean
    +consumePressed(int code) boolean
    +consumeClick() boolean
    +endFrame() void
}
class Scene {
    <<interface>>
    +update(InputManager in) void
    +render(Graphics2D g) void
}
class GameManager {
    -Screen current
    -Deque~Screen~ overlays
    -PlayerProfile profile
    +requestChange(ScreenId id, Object params) void
    +pushOverlay(ScreenId id) void
    +startStory(int stageId) void
    +saveNow() void
}
class Screen {
    <<abstract>>
    +onEnter(Object params) void
    +update(InputManager in) void
    +render(Graphics2D g) void
}

GameFrame *-- GamePanel
GamePanel *-- InputManager
GamePanel --> Scene
Scene <|.. GameManager
GameManager --> Screen
Screen <|-- MenuScreen
Screen <|-- PlayScreen
Screen <|-- ShopScreen
```

* `GamePanel` **không biết** đang ở màn hình nào: nó chỉ gọi `Scene.update/render`; `GameManager` cài `Scene` và chuyển việc cho màn hiện tại.
* **Overlay** (Tạm dừng, Cây kỹ năng, hộp xác nhận) xếp chồng lên màn bên dưới; chỉ overlay trên cùng được cập nhật, màn dưới vẫn được vẽ.
* Mẫu thiết kế: **State** (`Screen`, `GameManager`) và **Singleton** (`GameManager.getInstance()`).

## 4. Luồng hoạt động chính

```mermaid
sequenceDiagram
    participant GP as GamePanel
    participant IM as InputManager
    participant GM as GameManager
    participant S as Screen
    loop mỗi frame 12,5 ms
        GP->>GM: update(input)
        GM->>S: update (overlay trên cùng nếu có)
        GM->>GM: áp dụng yêu cầu đổi màn ở cuối frame
        GP->>IM: endFrame, xóa cờ nhấn một lần
        GP->>GM: render(g) trên bộ đệm
        GP->>GP: hoán đổi bộ đệm, repaint, ngủ phần còn lại
    end
```

* **Khởi động:** `GameFrame.main` gọi `GameManager.startLoading()` rồi tạo `GamePanel`. `LoadingTask` chạy mỗi frame một bước (dữ liệu, sprite, kiểm tra, hình ảnh 4 phần, nền, âm thanh, hồ sơ); xong thì `finishLoading()` vào `MENU`.
* **Đổi màn:** màn hình gọi `requestChange(id, params)`; việc đổi **thực hiện ở cuối frame**: `onExit` màn cũ, `onEnter` màn mới, xóa phím và chuột, mờ dần. Nhờ vậy một cú bấm cũ không rơi trúng nút ở màn mới.
* **Luồng cốt truyện:** `startStory(stageId)` chiếu thoại đầu màn (`PRE`) nếu chưa xem rồi `startSession`; thắng thì `showVictory` chiếu thoại cuối (`POST`) rồi `RESULT`, màn cuối còn qua `showEnding`; thua thì `PlayScreen` chuyển sang `GAME_OVER`.

## 5. Cách dùng / mở rộng
* **Màn hình mới:** thêm giá trị vào `ScreenId`, viết `XxxScreen extends Screen` ở `screen/` (`onEnter`, `update`, `render`), thêm `case` trong `GameManager.screenFor`, rồi chuyển tới bằng `requestChange` hoặc `pushOverlay`.
* **Phím mới:** xử lý trong `update(InputManager)` của màn bằng `in.isHeld(...)` (giữ) hoặc `in.consumePressed(...)` (nhấn một lần).

## 6. Lưu ý
* Sự kiện phím, chuột đến từ luồng giao diện (EDT), game đọc ở luồng vòng lặp, nên `InputManager` dùng tập hợp an toàn đa luồng.
* `GamePanel` xóa phím khi cửa sổ mất focus (`input.clear()`, `scene.onFocusLost()`); cửa sổ có `windowClosing` gọi `saveNow()`.
* `GameManager` giữ hồ sơ người chơi; mọi màn hình lấy hồ sơ từ đây. Thoát ván về Menu vẫn giữ xu và EXP đã nhặt (`quitSessionToMenu` gọi `Player.saveTo`).
