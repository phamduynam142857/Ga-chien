# widget — Thành phần giao diện dùng lại: nút, thanh trượt, HUD, thanh máu boss, cây kỹ năng

## 1. Mục đích

Các thành phần vẽ và xử lý thao tác nhỏ mà **nhiều màn hình cùng dùng**. Toàn bộ giao diện vẽ bằng code (không dùng ảnh nút), với màu và phông chữ gom ở `Theme` để mọi màn hình trông đồng nhất.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Theme.java` | Màu, phông chữ và các hàm vẽ cơ bản dùng chung | hằng màu/phông, hàm vẽ bảng, chữ |
| `Button.java` | Nút hình chữ nhật: sáng lên khi rê chuột hoặc được chọn bằng phím, bấm thì chạy `onClick`; nút khóa thì mờ | `Button` |
| `ButtonList.java` | Nhóm nút chọn bằng bàn phím (mũi tên, Enter/Space) và bằng chuột; bỏ qua nút khóa | `ButtonList` |
| `ConfirmDialog.java` | Hộp xác nhận Có/Không, chặn mọi thao tác khác khi đang mở (Y/Enter = Có, N/Esc = Không) | `ConfirmDialog` |
| `Slider.java` | Thanh trượt giá trị 0 đến 100: kéo, nhấp, hoặc phím ←→ (mỗi lần 5) | `Slider` |
| `HudRenderer.java` | HUD trong ván: bảng trái (cấp, máu, EXP, vũ khí), bảng phải (điểm, xu), nhãn wave, hiệu ứng đang chạy | `HudRenderer` |
| `BossHpBar.java` | Thanh máu boss dài ở giữa phía trên màn hình, kèm tên boss | `BossHpBar` |
| `BossWarningBanner.java` | Dải cảnh báo boss: băng đỏ nhấp nháy, chữ WARNING và tên boss | `BossWarningBanner` |
| `WaveTitleEffect.java` | Tên wave phóng to giữa màn hình khoảng 1,5 giây rồi thu về nhãn nhỏ ở HUD | `WaveTitleEffect` |
| `SkillTreePanel.java` | Cây kỹ năng lưới 3 x 3 (3 nhánh, mỗi nhánh 3 kỹ năng), dùng cho màn Cây kỹ năng và tab của Cửa hàng | `SkillTreePanel` |

## 3. Quan hệ giữa các lớp

```
Theme  <--- dùng bởi mọi widget và mọi Screen (màu, phông, hàm vẽ)
Button --- được ButtonList quản lý ---> MenuScreen, ResultScreen, GameOverScreen, StorySelectScreen...
ConfirmDialog ---> MenuScreen (chơi lại từ đầu), PauseScreen (thoát về Menu)
Slider ---> OptionsScreen
HudRenderer, BossHpBar, BossWarningBanner, WaveTitleEffect ---> PlayScreen
SkillTreePanel ---> SkillTreeScreen (overlay) và ShopScreen (tab thứ ba)
```

Các widget không giữ luật chơi; chúng chỉ đọc dữ liệu từ `Player`, `GameSession`, `StageRunner`, hồ sơ rồi vẽ.

## 4. Luồng hoạt động chính

**Chọn và bấm nút** (`ButtonList`):
1. Mỗi frame màn hình gọi `update(in)` của `ButtonList` với `InputManager`.
2. Phím mũi tên đổi nút được chọn (bỏ qua nút bị khóa); rê chuột cũng chọn nút dưới con trỏ.
3. `Enter`/`Space` hoặc nhấp chuột thì chạy `onClick` của nút đang chọn.

**Vẽ HUD** (`HudRenderer`): vẽ **đè lên thế giới, không rung theo màn hình**, gồm bảng trái (cấp, máu, EXP, gợi ý điểm kỹ năng, vũ khí), bảng phải (điểm, xu), nhãn wave ở giữa (đỏ kèm "- BOSS" khi tới boss) và các hiệu ứng đang chạy (khiên, Sâu Đỏ, hồi chiêu lướt).

**Cây kỹ năng** (`SkillTreePanel`): chọn bằng chuột hoặc phím mũi tên, học bằng nhấp chuột hoặc Enter; gọi `SkillTree.learn` của hồ sơ; chỉ tiêu thụ cú nhấp rơi đúng vào một thẻ kỹ năng, cú nhấp chỗ khác được trả lại cho màn chứa bảng.

## 5. Cách dùng / mở rộng

- **Thêm nút vào một màn:** tạo `Button`, đưa vào `ButtonList`, gọi `update` và `render` của danh sách trong màn đó.
- **Đổi màu hoặc phông của cả game:** sửa `Theme`.
- **Thêm thành phần mới:** viết lớp trong thư mục này nhận `InputManager` ở `update` và `Graphics2D` ở `render`; để các màn gọi lại.

## 6. Lưu ý

- Điểm kỹ năng: 1 điểm mỗi 3 cấp người chơi; học kỹ năng dùng điểm chứ không tốn xu.
- Hộp `ConfirmDialog` **chặn** mọi thao tác khác trong lúc mở.
- `LoadingScreen` không dùng widget nào ngoài `Theme`, vì lúc đó chưa nạp dữ liệu.
