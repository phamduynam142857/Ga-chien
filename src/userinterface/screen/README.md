# screen — Các màn hình của game (Menu, Chơi, Kết quả, Cửa hàng, hội thoại...)

## 1. Mục đích

Mỗi file ở đây là **một màn hình** (hoặc một lớp phủ `overlay`) kế thừa `userinterface/Screen`; `GameManager` giữ màn hiện tại và chạy `update`/`render` mỗi frame.
Các màn hình chỉ lo hiển thị và nhận thao tác; **luật chơi nằm ở `gameobject/`** (ví dụ `PlayScreen` chạy một `GameSession`, `ShopScreen` gọi `ShopService`).

<table>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/loading.png" alt="Loading" /><br><b>LoadingScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/menu.png" alt="Menu" /><br><b>MenuScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/story-select.png" alt="Chọn màn" /><br><b>StorySelectScreen</b></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/boss-select.png" alt="Chọn boss" /><br><b>BossSelectScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/endless-lobby.png" alt="Sảnh Vô Tận" /><br><b>EndlessLobbyScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/hud-boss-bar.png" alt="Màn chơi" /><br><b>PlayScreen</b></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/pause.png" alt="Tạm dừng" /><br><b>PauseScreen</b> (overlay)</td>
    <td align="center" width="33%"><img src="../../../docs/images/skill-tree-overlay.png" alt="Cây kỹ năng" /><br><b>SkillTreeScreen</b> (overlay)</td>
    <td align="center" width="33%"><img src="../../../docs/images/shop-weapons.png" alt="Cửa hàng" /><br><b>ShopScreen</b></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/dialogue-choice.png" alt="Hội thoại" /><br><b>DialogueScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/result.png" alt="Kết quả" /><br><b>ResultScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/game-over.png" alt="Game Over" /><br><b>GameOverScreen</b></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/options.png" alt="Tùy chọn" /><br><b>OptionsScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/how-to-play.png" alt="Hướng dẫn" /><br><b>HowToPlayScreen</b></td>
    <td align="center" width="33%"><img src="../../../docs/images/ending-forgive.png" alt="Kết thúc" /><br><b>EndingScreen</b></td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `LoadingScreen.java` | Loading lúc mở game: chạy `LoadingTask`, thanh tiến độ, mẹo của Pi (tối thiểu 1,5 giây; lỗi dữ liệu thì dừng và báo) |
| `MenuScreen.java` | Menu chính: Cốt truyện, Đấu Boss, Vô Tận, Cửa hàng, Tùy chọn, Hướng dẫn, Chơi lại từ đầu, Thoát |
| `StorySelectScreen.java`, `BossSelectScreen.java`, `EndlessLobbyScreen.java` | Chọn màn (mở khi thắng màn trước), chọn boss (boss n mở khi thắng màn n), sảnh Vô Tận (kỷ lục, 15 wave) |
| `DialogueScreen.java`, `EndingScreen.java` (+ `DialogueRequest`, `EndingRequest`) | Hội thoại `PRE`/`MID`/`POST` có lựa chọn cộng Lòng Dũng Cảm; các trang lời kết rồi tấm biển kết thúc |
| `PlayScreen.java` | **Màn chơi**: chạy một `GameSession`, vẽ thế giới, HUD, dải cảnh báo boss (tham số `SessionConfig`) |
| `PauseScreen.java`, `SkillTreeScreen.java` | Overlay: tạm dừng; cây kỹ năng (học xong gọi `Player.refreshStats` nên có tác dụng ngay) |
| `ResultScreen.java`, `GameOverScreen.java` | Kết quả khi thắng (`StageResult`); khi hết máu (thua vẫn giữ xu và EXP) |
| `ShopScreen.java` | Tiệm của Pi, 3 tab Vũ khí, Nâng cấp, Cây kỹ năng; gọi `ShopService` |
| `OptionsScreen.java`, `HowToPlayScreen.java` | Tùy chọn độ khó và âm lượng (từ Tạm dừng chỉ chỉnh âm lượng); hướng dẫn 4 trang đọc số liệu từ dữ liệu game |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction LR

class Screen {
    <<abstract>>
    +onEnter(Object params) void
    +update(InputManager in) void
    +render(Graphics2D g) void
}

Screen <|-- LoadingScreen
Screen <|-- MenuScreen
Screen <|-- OptionsScreen
Screen <|-- HowToPlayScreen
Screen <|-- StorySelectScreen
Screen <|-- BossSelectScreen
Screen <|-- EndlessLobbyScreen
Screen <|-- DialogueScreen
Screen <|-- EndingScreen
Screen <|-- PlayScreen
Screen <|-- ResultScreen
Screen <|-- GameOverScreen
Screen <|-- ShopScreen
Screen <|-- PauseScreen
Screen <|-- SkillTreeScreen
PlayScreen o-- GameSession
ShopScreen ..> ShopService
```

`PauseScreen` và `SkillTreeScreen` là overlay (cùng hộp xác nhận `ConfirmDialog`).

## 4. Luồng hoạt động chính

Chuyển giữa các màn hình (bản rút gọn; đầy đủ xem `PIPELINE_GaChien.md`):

```mermaid
stateDiagram-v2
    [*] --> LOADING
    LOADING --> MENU
    MENU --> STORY_SELECT
    MENU --> BOSS_SELECT
    MENU --> ENDLESS_LOBBY
    MENU --> SHOP
    STORY_SELECT --> DIALOGUE : thoại chưa xem
    STORY_SELECT --> PLAY
    DIALOGUE --> PLAY
    BOSS_SELECT --> PLAY
    ENDLESS_LOBBY --> PLAY
    PLAY --> PAUSE : P hoặc Esc
    PAUSE --> SKILL_TREE
    PAUSE --> PLAY
    PLAY --> RESULT : thắng
    PLAY --> GAME_OVER : hết máu
    RESULT --> SHOP
    RESULT --> STORY_SELECT
    RESULT --> MENU
    GAME_OVER --> PLAY : Chơi lại
    GAME_OVER --> MENU
    SHOP --> MENU
```

**`PlayScreen.update()` mỗi frame:** nhấn `P`/`Esc` thì đẩy overlay `PAUSE`; người chơi đã chết thì vẫn `session.update()` cho hiệu ứng chạy, đếm `deathTimer` rồi `finish(false)`; truyền phím vào người chơi (`setMovement`, `Shift` lướt, `R` chiêu cuối); `session.update()`; cập nhật nền cuộn, tiêu đề wave, dải cảnh báo; `runner.isWon()` thì `finish(true)`: ghi hồ sơ, chốt kết quả, lưu, chuyển sang kết quả. `render()` vẽ thế giới có rung màn, rồi HUD và dải cảnh báo **không rung**.

## 5. Cách dùng / mở rộng
* **Thêm màn hình:** xem mục 5 của [`userinterface/README.md`](../README.md).
* **Truyền dữ liệu giữa các màn:** qua `params` của `requestChange(id, params)`; mỗi màn tự ép kiểu (`SessionConfig`, `StageResult`, `DialogueRequest`, `EndingRequest`).
* **Điều khiển phím và chuột:** dùng `ButtonList` hoặc `Button` ở `widget/` để màn nhận cả hai kiểu.

## 6. Lưu ý
* Overlay chỉ cập nhật cái trên cùng: khi mở `PauseScreen` hoặc `SkillTreeScreen`, `PlayScreen` bên dưới đứng yên.
* `LoadingScreen` chỉ dùng `Theme` vì lúc đó chưa nạp dữ liệu hay sprite nào.
* Điều khiển: `WASD`/mũi tên đi, `Shift` lướt (cần học Lướt Nhanh), `R` chiêu cuối (mở sau khi thắng màn 2), `P`/`Esc` tạm dừng.
* `PlayScreen` có cờ `DEV` và `devKeys` để thử nghiệm (nhảy tới boss...), không dành cho người chơi. Ván Vô Tận không có thắng; kỷ lục ghi vào hồ sơ khi hết máu.
