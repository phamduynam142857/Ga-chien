# type — Các enum dùng chung toàn dự án

## 1. Mục đích
Thư mục chứa 17 kiểu liệt kê (`enum`) mô tả các loại, chế độ, trạng thái cố định của game: loại quái, boss, vật phẩm, vũ khí, kỹ năng, độ khó, chế độ chơi, sự kiện...
Tách riêng để mọi thư mục (`data`, `manager`, `profile`, `userinterface`...) dùng chung một bộ tên mà không phụ thuộc lẫn nhau, và để tên trong CSV, file lưu khớp với tên enum.

<table>
  <tr>
    <td align="center" width="50%"><img src="../../../docs/images/menu.png" alt="Chế độ chơi" /><br><b>GameMode</b><br>Cốt truyện, Đấu Boss, Vô Tận</td>
    <td align="center" width="50%"><img src="../../../docs/images/options.png" alt="Độ khó" /><br><b>Difficulty</b><br>Dễ, Thường, Khó chọn ở Tùy chọn</td>
  </tr>
</table>

## 2. Danh sách file

| Nhóm | Enum | Giá trị |
|---|---|---|
| Đối tượng | `EnemyType`, `BossType`, `ItemType` | 5 quái, 5 boss, 5 vật phẩm |
| Vũ khí và đạn | `WeaponType`, `FirePattern`, `ProjectileBehavior` | 4 vũ khí; `STRAIGHT`, `AIMED`, `FAN`, `CIRCLE`, `NONE`; `NORMAL`, `EXPLOSIVE`, `HOMING` |
| Kỹ năng | `SkillType`, `SkillBranch` | 9 kỹ năng, 3 nhánh (`IRON_SPUR`, `WIND_WING`, `GOLDEN_EGG`) |
| Chế độ chơi | `GameMode`, `BossMode`, `Difficulty`, `EndingType` | `STORY`/`BOSS`/`ENDLESS`; `STORY`/`BOSS_MODE`; `EASY`/`NORMAL`/`HARD`; `FORGIVE`/`LEAVE`/`REVENGE` |
| Ván chơi | `FormationType`, `EscortTiming`, `EventType` | 8 đội hình; hộ tống boss Vô Tận (`NONE`, `START`, `HALF`, `START_HALF`); 10 loại sự kiện cho `EventBus` |
| Vùng nguy hiểm | `HazardEffect`, `HazardState` | `NONE`, `BLOCK_BULLETS`, `SLOW`, `PUSH`, `DAMAGE`; `TELEGRAPH`, `ACTIVE`, `FADING`, `DONE` |

## 3. Quan hệ giữa các lớp
Các enum không kế thừa nhau; chúng là "từ vựng" mà các package khác dùng:

```mermaid
flowchart LR
    T["gameobject.type<br/>17 enum"]
    T --> D["data<br/>CSV đổi thành enum:<br/>EnemyType, BossType, WeaponType,<br/>SkillBranch, EscortTiming"]
    T --> C["gameobject lõi<br/>WeaponType, FirePattern,<br/>ProjectileBehavior, SkillType"]
    T --> H["hazard<br/>HazardState, HazardEffect"]
    T --> M["manager, boss<br/>GameMode, EventType,<br/>FormationType, BossMode"]
    T --> P["profile<br/>Difficulty, EndingType,<br/>BossType, SkillType"]
```

## 4. Luồng hoạt động chính
Một giá trị enum đi từ file dữ liệu tới game: tên viết trong CSV hoặc file lưu (`POPCORN`, `NORMAL`), `GameDataLoader` (hoặc `Util.enumOf` ở `profile/`) đổi chữ thành enum, logic dùng `switch` hoặc so sánh trên enum, khi lưu ghi lại bằng `enum.name()`. Tên sai thì loader báo lỗi; `Util` dùng giá trị mặc định.

## 5. Cách dùng / mở rộng
* Thêm giá trị vào enum, thêm dòng trong CSV tương ứng (`validate` báo lỗi nếu quên), rồi tìm các `switch` trên enum đó để bổ sung nhánh.
* Quái, vật phẩm mới: cần thêm lớp con và `case` trong `EnemyFactory` / `ItemFactory`. Kỹ năng mới: xử lý trong `PlayerStats.from()`. Kiểu bắn, đội hình mới: thêm `case` trong `Weapon.shoot()` / `FormationFactory`.

## 6. Lưu ý
* **`Difficulty` không được đổi thứ tự:** `ordinal()` dùng làm chỉ số cột (dễ, thường, khó) trong CSV.
* **`BossType` không được đổi thứ tự:** `ordinal() + 1` là số màn phải thắng để mở boss và là `stageId` của Đấu Boss.
* `GameMode` và `BossMode` là hai enum khác nhau, dễ nhầm; `BossMode.BOSS_MODE` dùng cho cả Đấu Boss và Vô Tận.
* Xuyên **không** phải giá trị của `ProjectileBehavior` mà là thuộc tính của đạn (`pierceLeft`, từ kỹ năng Đạn Xuyên).
* `HazardEffect.NONE` chỉ để báo hiệu; `FirePattern.NONE` là không bắn; vũ khí "Tia Gáy" đã bị bỏ.
* Tên enum được ghi vào `save.properties`: đổi tên một giá trị làm hồ sơ cũ không đọc được giá trị đó.
