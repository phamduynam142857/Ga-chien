# screen — Các màn hình của game (Menu, Chơi, Kết quả, Cửa hàng, hội thoại...)

## 1. Mục đích

Mỗi file ở đây là **một màn hình** (hoặc một lớp phủ `overlay`) kế thừa `userinterface/Screen`. `GameManager` giữ màn hiện tại và chạy `update`/`render` của nó mỗi frame.
Các màn hình chỉ lo hiển thị và nhận thao tác; **luật chơi thật nằm ở `gameobject/`**: ví dụ `PlayScreen` chạy một `GameSession`, `ShopScreen` gọi `ShopService`.

## 2. Danh sách file

| File | Vai trò | Ghi chú |
|---|---|---|
| `LoadingScreen.java` | Màn Loading lúc mở game: chạy `LoadingTask`, thanh tiến độ, mẹo của Pi | hiển thị tối thiểu `MIN_FRAMES` (1,5 giây); lỗi dữ liệu thì dừng và báo |
| `MenuScreen.java` | Menu chính: Cốt truyện, Đấu Boss, Vô Tận, Cửa hàng, Tùy chọn, Hướng dẫn, Chơi lại từ đầu, Thoát | dùng `ButtonList` |
| `StorySelectScreen.java` | Chọn 1 trong 5 màn Cốt truyện | màn mở khi đã thắng màn trước |
| `BossSelectScreen.java` | Chọn boss (chế độ Đấu Boss) | boss n mở khi đã thắng màn Cốt truyện n |
| `EndlessLobbyScreen.java` | Sảnh Vô Tận: kỷ lục, đường đi 15 wave, nút Bắt đầu | boss ở wave 3, 6, 9, 12, 15 |
| `DialogueScreen.java` | Hội thoại: chữ hiện dần, chân dung, lựa chọn cộng điểm Lòng Dũng Cảm | tham số: `DialogueRequest`; đoạn `PRE`, `MID`, `POST` |
| `DialogueRequest.java` | Gói tham số để mở `DialogueScreen` | record |
| `PlayScreen.java` | **Màn chơi**: chạy một `GameSession` theo `StageRunner`, vẽ thế giới, HUD, dải cảnh báo boss | tham số: `SessionConfig` |
| `PauseScreen.java` | Tạm dừng (overlay trên `PlayScreen`) | màn bên dưới được vẽ nhưng không cập nhật |
| `SkillTreeScreen.java` | Cây kỹ năng (overlay trên Tạm dừng) | học xong gọi `Player.refreshStats` nên có tác dụng ngay |
| `ResultScreen.java` | Kết quả khi thắng: điểm, EXP, xu, quái hạ, lên cấp, màn mới mở | tham số: `StageResult` |
| `GameOverScreen.java` | Kết thúc ván khi hết máu: điểm, wave đã qua, vàng | thua vẫn giữ xu và EXP đã nhặt |
| `ShopScreen.java` | Tiệm của Pi: 3 tab Vũ khí, Nâng cấp, Cây kỹ năng | gọi `ShopService`; giá nâng cấp = giá gốc x (cấp hiện tại + 1) |
| `OptionsScreen.java` | Tùy chọn: độ khó, âm lượng nhạc và hiệu ứng | từ Tạm dừng chỉ chỉnh được âm lượng |
| `HowToPlayScreen.java` | Hướng dẫn 4 trang, số liệu đọc thẳng từ dữ liệu game | |
| `EndingScreen.java` | Màn kết thúc: các trang lời kết rồi tấm biển tên kết thúc | tham số: `EndingRequest` |
| `EndingRequest.java` | Gói tham số để mở `EndingScreen` | record |

## 3. Quan hệ giữa các lớp

```
Screen (abstract, ở userinterface/)
  |-- LoadingScreen, MenuScreen, OptionsScreen, HowToPlayScreen
  |-- StorySelectScreen, BossSelectScreen, EndlessLobbyScreen
  |-- DialogueScreen, EndingScreen
  |-- PlayScreen, ResultScreen, GameOverScreen
  |-- ShopScreen
  '-- overlay: PauseScreen, SkillTreeScreen (và hộp xác nhận ConfirmDialog)
```

**Luồng chuyển màn hình chính:**

```
LOADING --> MENU --+--> STORY_SELECT --(DIALOGUE PRE)--> PLAY --thắng--> (DIALOGUE POST) --> RESULT
                   |                                       |                                     |
                   +--> BOSS_SELECT ----------------------+                                     +--> màn kế / chơi lại / SHOP / MENU
                   +--> ENDLESS_LOBBY --------------------+--chết--> GAME_OVER --> chơi lại / MENU
                   +--> SHOP, OPTIONS, HOW_TO_PLAY
PLAY --P hoặc Esc--> PAUSE (overlay) --> SKILL_TREE (overlay), OPTIONS (âm lượng), về MENU
Màn Cốt truyện cuối: sau POST thì ENDING rồi RESULT
```

## 4. Luồng hoạt động chính

**`PlayScreen.update()` mỗi frame:**
1. Nhấn `P` hoặc `Esc`: `pushOverlay(PAUSE)` rồi thoát.
2. Nếu người chơi đã chết: vẫn gọi `session.update()` cho hiệu ứng chạy tiếp, đếm `deathTimer`; đủ `DEATH_DELAY` thì `finish(false)`.
3. Truyền phím vào người chơi: `setMovement(in.getMoveX(), in.getMoveY())`; `Shift` gọi `requestDash()` (cần học Lướt Nhanh); `R` dùng chiêu cuối Quạ Sấm.
4. `session.update()`: toàn bộ luật chơi của frame (xem `gameobject/manager/README.md`).
5. Cập nhật nền cuộn, mây, tiêu đề wave, dải cảnh báo, và theo dõi trạng thái của `StageRunner` (`trackRunnerState`).
6. Nếu `runner.isWon()` thì `finish(true)`: ghi hồ sơ, chốt kết quả, lưu, rồi chuyển sang kết quả.

**`PlayScreen.render()`:** vẽ thế giới với độ lệch rung màn (`translate` theo `getShakeOffsetX/Y`), sau đó vẽ HUD và dải cảnh báo **không rung** theo màn hình.

**Màn có kết quả:** `finish(...)` gọi `GameManager.showVictory(result)` (thắng) hoặc chuyển tới `GAME_OVER` (thua); `ResultScreen` hiển thị `StageResult`.

## 5. Cách dùng / mở rộng

- **Thêm màn hình:** xem mục 5 của `userinterface/README.md` (thêm `ScreenId`, viết lớp `Screen`, thêm `case` trong `GameManager.screenFor`).
- **Truyền dữ liệu giữa các màn:** qua tham số `params` của `requestChange(id, params)`; mỗi màn tự ép kiểu (`SessionConfig`, `StageResult`, `DialogueRequest`, `EndingRequest`).
- **Điều khiển bằng phím và chuột:** dùng các nút `ButtonList` hoặc `Button` ở `widget/` để màn nhận cả hai kiểu điều khiển.

## 6. Lưu ý

- **Overlay chỉ cập nhật cái trên cùng:** `PauseScreen` và `SkillTreeScreen` là overlay, nên khi mở chúng `PlayScreen` bên dưới đứng yên.
- `LoadingScreen` chỉ dùng `Theme` vì lúc đó chưa có dữ liệu hay sprite nào được nạp.
- Điều khiển chính của người chơi: `WASD` hoặc mũi tên đi, `Shift` lướt, `R` chiêu cuối, `P` hoặc `Esc` tạm dừng. Chiêu cuối Quạ Sấm mở sau khi thắng màn 2.
- `PlayScreen` có cờ `DEV` và hàm `devKeys` để thử nghiệm (nhảy tới boss...); không dành cho người chơi.
- Ván Vô Tận không có thắng; kết thúc khi hết máu và kỷ lục được ghi vào hồ sơ.
