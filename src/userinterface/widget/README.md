# widget — Thành phần giao diện dùng lại: nút, thanh trượt, HUD, thanh máu boss, cây kỹ năng

## 1. Mục đích

Các thành phần vẽ và xử lý thao tác nhỏ mà **nhiều màn hình cùng dùng**. Toàn bộ giao diện vẽ bằng code (không dùng ảnh nút), với màu và phông chữ gom ở `Theme` để mọi màn hình đồng nhất.

<table>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/hud-boss-bar.png" alt="HUD" /><br><b>HudRenderer, BossHpBar</b><br>Bảng trái và phải, nhãn wave, thanh máu boss</td>
    <td align="center" width="33%"><img src="../../../docs/images/boss-warning.png" alt="Cảnh báo boss" /><br><b>BossWarningBanner</b><br>Dải WARNING đỏ nhấp nháy</td>
    <td align="center" width="33%"><img src="../../../docs/images/shop-skills.png" alt="Cây kỹ năng" /><br><b>SkillTreePanel</b><br>Lưới 3 × 3 thẻ kỹ năng</td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/menu.png" alt="Nút" /><br><b>Button, ButtonList</b><br>Chọn bằng phím hoặc chuột</td>
    <td align="center" width="33%"><img src="../../../docs/images/options.png" alt="Thanh trượt" /><br><b>Slider</b><br>Âm lượng nhạc và hiệu ứng</td>
    <td align="center" width="33%"><img src="../../../docs/images/confirm-dialog.png" alt="Hộp xác nhận" /><br><b>ConfirmDialog</b><br>Chặn mọi thao tác khác khi mở</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Theme.java` | Màu, phông chữ và hàm vẽ cơ bản dùng chung |
| `Button.java`, `ButtonList.java` | Nút chữ nhật (sáng khi rê chuột hoặc chọn bằng phím; nút khóa thì mờ); nhóm nút chọn bằng mũi tên, Enter/Space hoặc chuột |
| `ConfirmDialog.java` | Hộp xác nhận Có/Không (Y/Enter = Có, N/Esc = Không) |
| `Slider.java` | Thanh trượt 0 đến 100: kéo, nhấp, hoặc phím ←→ (mỗi lần 5) |
| `HudRenderer.java` | HUD trong ván: bảng trái (cấp, máu, EXP, vũ khí), bảng phải (điểm, xu), nhãn wave, hiệu ứng đang chạy |
| `BossHpBar.java`, `BossWarningBanner.java`, `WaveTitleEffect.java` | Thanh máu boss ở giữa phía trên; dải cảnh báo boss; tên wave phóng to khoảng 1,5 giây rồi thu về HUD |
| `SkillTreePanel.java` | Cây kỹ năng lưới 3 × 3, dùng cho `SkillTreeScreen` và tab của Cửa hàng |

## 3. Quan hệ giữa các lớp

```mermaid
flowchart LR
    T["Theme<br/>màu, phông, hàm vẽ"] --> W
    subgraph W["widget"]
        B["Button, ButtonList"]
        C["ConfirmDialog"]
        S["Slider"]
        H["HudRenderer, BossHpBar,<br/>BossWarningBanner, WaveTitleEffect"]
        K["SkillTreePanel"]
    end
    B --> M["MenuScreen, ResultScreen,<br/>GameOverScreen, StorySelectScreen"]
    C --> M2["MenuScreen (chơi lại từ đầu)<br/>PauseScreen (thoát về Menu)"]
    S --> O["OptionsScreen"]
    H --> P["PlayScreen"]
    K --> K2["SkillTreeScreen (overlay)<br/>ShopScreen (tab thứ ba)"]
```

Widget không giữ luật chơi; chúng chỉ đọc dữ liệu từ `Player`, `GameSession`, `StageRunner`, hồ sơ rồi vẽ.

## 4. Luồng hoạt động chính
* **Chọn và bấm nút** (`ButtonList`): mỗi frame màn gọi `update(in)`; mũi tên đổi nút được chọn (bỏ qua nút khóa), rê chuột cũng chọn nút dưới con trỏ; `Enter`/`Space` hoặc nhấp chuột thì chạy `onClick`.
* **HUD:** vẽ **đè lên thế giới, không rung theo màn hình**; nhãn wave ở giữa chuyển đỏ kèm "- BOSS" khi tới boss.
* **Cây kỹ năng:** chọn bằng chuột hoặc mũi tên, học bằng nhấp chuột hoặc Enter (gọi `SkillTree.learn`); chỉ tiêu thụ cú nhấp rơi đúng vào một thẻ, cú nhấp chỗ khác được trả lại cho màn chứa bảng.

## 5. Cách dùng / mở rộng
* **Thêm nút vào một màn:** tạo `Button`, đưa vào `ButtonList`, gọi `update` và `render` của danh sách trong màn đó.
* **Đổi màu hoặc phông cả game:** sửa `Theme`. **Thành phần mới:** viết lớp nhận `InputManager` ở `update` và `Graphics2D` ở `render`.

## 6. Lưu ý
* Điểm kỹ năng: 1 điểm mỗi 3 cấp; học kỹ năng dùng điểm chứ không tốn xu.
* `ConfirmDialog` **chặn** mọi thao tác khác trong lúc mở. `LoadingScreen` chỉ dùng `Theme`, vì lúc đó chưa nạp dữ liệu.
