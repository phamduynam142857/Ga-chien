# userinterface — Cửa sổ game, vòng lặp 80 FPS, điều phối màn hình và nhập phím chuột

## 1. Mục đích

Đây là lớp **giao diện** của game: mở cửa sổ, chạy vòng lặp game cố định 80 FPS, nhận phím và chuột, và quyết định **đang ở màn hình nào** (Menu, Chơi, Kết quả, Cửa hàng...).
Thư mục này chỉ chứa phần khung điều phối; từng màn hình cụ thể nằm ở `screen/` và các thành phần dùng lại (nút, thanh trượt, HUD) nằm ở `widget/`. Luật chơi **không** nằm ở đây mà ở `gameobject/` (đặc biệt `gameobject/manager/GameSession`).

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `GameFrame.java` | Cửa sổ 1000x600, không đổi kích thước; có `main`; lưu hồ sơ khi đóng cửa sổ | `GameFrame()`, `main`, `startGame()` |
| `GamePanel.java` | Bảng vẽ: chạy vòng lặp 80 FPS, chuyển phím/chuột vào `InputManager`, vẽ bằng bộ đệm kép | `run()`, `startGame()`, `paintComponent` |
| `InputManager.java` | Trạng thái phím và chuột: phím GIỮ, phím VỪA NHẤN một lần, chuột | `isHeld`, `consumePressed`, `getMoveX/Y`, `consumeClick`, `endFrame`, `clear` |
| `Scene.java` | Giao diện mà `GamePanel` chạy mỗi frame | `update(InputManager)`, `render(Graphics2D)`, `setFps` |
| `Screen.java` | Lớp cha của một màn hình (mẫu State) | `onEnter(params)`, `onExit()`, `update(in)`, `render(g)` |
| `ScreenId.java` | Mã các màn hình | `LOADING`, `MENU`, `OPTIONS`, `STORY_SELECT`, `BOSS_SELECT`, `ENDLESS_LOBBY`, `DIALOGUE`, `PLAY`, `PAUSE`, `SKILL_TREE`, `RESULT`, `GAME_OVER`, `SHOP`, `ENDING`, `HOW_TO_PLAY` |
| `GameManager.java` | Bộ điều phối (Singleton + State): giữ màn hình hiện tại và overlay, đổi màn, luồng cốt truyện | `requestChange`, `pushOverlay`, `popOverlay`, `startLoading`, `startStory`, `showVictory`, `showEnding`, `quitSessionToMenu`, `resetGame` |
| `screen/` | Các màn hình cụ thể | xem `screen/README.md` |
| `widget/` | Thành phần giao diện dùng chung | xem `widget/README.md` |

## 3. Quan hệ giữa các lớp

```
GameFrame --tạo--> GamePanel(GameManager)
GamePanel --mỗi frame--> Scene.update(input) rồi Scene.render(g)
GameManager (implements Scene)
    |-- current: Screen        (màn hình đang chạy)
    |-- overlays: Stack<Screen> (Pause, Cây kỹ năng, hộp xác nhận: chỉ overlay trên cùng được update)
    |-- profile (PlayerProfile), saveManager (SaveManager)
    '-- tạo màn hình theo ScreenId (screenFor)
Screen (abstract)  <--  MenuScreen, PlayScreen, ShopScreen, ... (thư mục screen/)
```

- `GamePanel` **không biết** đang ở màn hình nào: nó chỉ gọi `Scene.update/render`; `GameManager` cài đặt `Scene` và chuyển việc cho màn hình hiện tại.
- Mẫu thiết kế: **State** (`Screen`, `GameManager`), **Singleton** (`GameManager.getInstance()`), **Observer nhẹ** (không dùng ở đây; sự kiện trong ván nằm ở `gameobject/manager/EventBus`).

## 4. Luồng hoạt động chính

**Khởi động:**
1. `GameFrame.main` tạo `GameFrame`; constructor gọi `GameManager.startLoading()` rồi tạo `GamePanel(gm)`; sau đó `startGame()` bắt đầu vòng lặp.
2. `startLoading()` dựng một `LoadingTask` gồm các bước: nạp `GameData`, danh mục sprite, kiểm tra dữ liệu (`validate`), nạp hình ảnh (4 phần), nền, âm thanh, hồ sơ người chơi (`SaveManager.load`). `LoadingScreen` chạy mỗi frame một bước.
3. Xong thì `finishLoading()` nhận hồ sơ và chuyển sang `MENU`.

**Một frame của vòng lặp (`GamePanel.run`):**
1. `scene.update(input)`: `GameManager.update` cập nhật overlay trên cùng nếu có, không thì màn hình hiện tại; cập nhật hiệu ứng mờ dần.
2. `input.endFrame()`: xóa các cờ "vừa nhấn".
3. Tạo `Graphics2D` trên bộ đệm vẽ, `scene.render(g)`, rồi hoán đổi hai bộ đệm (bộ đệm kép) và `repaint()`.
4. Tính FPS đo được mỗi giây (`scene.setFps`).
5. Ngủ phần còn lại của 12,5 ms (`GameConfig.FRAME_NANOS`); nếu trễ quá 5 frame thì bỏ qua, không đuổi theo.

**Đổi màn hình:** màn hình gọi `manager.requestChange(ScreenId, params)`. Việc đổi **thực hiện ở cuối frame** trong `GameManager.update`: `onExit` màn cũ, `onEnter(params)` màn mới, xóa phím và chuột, và mờ dần. Nhờ vậy một cú bấm cũ không rơi trúng nút của màn mới.

**Overlay:** `pushOverlay(id)` đặt màn (ví dụ `PAUSE`) lên trên; màn bên dưới vẫn được **vẽ** nhưng **không được cập nhật**, nên mọi thời gian hồi (tính bằng frame) đứng yên khi tạm dừng.

**Luồng cốt truyện** (`GameManager`):
1. `startStory(stageId)`: nếu có đoạn hội thoại đầu màn (`PRE`) chưa xem thì chiếu `DIALOGUE` rồi mới `startSession(SessionConfig.story(...))` (vào `PLAY`).
2. Thắng ván: `showVictory(result)`: chế độ Cốt truyện chiếu đoạn cuối (`POST`) rồi `RESULT`; màn cuối còn chiếu màn kết thúc (`showEnding`: `StoryProgress.computeEnding()`, ghi kết thúc đã mở, lưu, `ENDING`).
3. Thua: `PlayScreen` chuyển sang `GAME_OVER`.

## 5. Cách dùng / mở rộng

- **Thêm một màn hình mới:**
  1. Thêm giá trị vào `ScreenId`.
  2. Viết `XxxScreen extends Screen` ở `screen/` (cài `onEnter`, `update`, `render`).
  3. Thêm `case` tương ứng trong `GameManager.screenFor`.
  4. Chuyển tới nó bằng `manager.requestChange(ScreenId.XXX, params)` hoặc `pushOverlay`.
- **Thêm phím:** xử lý trong `update(InputManager)` của màn hình bằng `in.isHeld(...)` (phím giữ) hoặc `in.consumePressed(...)` (phím nhấn một lần).

## 6. Lưu ý

- Sự kiện phím và chuột đến từ luồng giao diện (EDT), còn game đọc ở luồng vòng lặp, nên `InputManager` dùng tập hợp an toàn đa luồng.
- Chuột tính cú nhấp khi **nhả** chuột (`processMouseReleased`).
- `GamePanel` xóa phím khi cửa sổ mất focus (`input.clear()` và `scene.onFocusLost()`).
- `GameManager` giữ hồ sơ người chơi (`profile`); mọi màn hình lấy hồ sơ từ đây và gọi `saveNow()` khi cần lưu.
- Cửa sổ có `windowClosing` gọi `gm.saveNow()` để không mất dữ liệu khi đóng.
- Thoát ván về Menu vẫn giữ xu và EXP đã nhặt (`quitSessionToMenu` gọi `Player.saveTo(profile)`).
