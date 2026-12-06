# profile — Hồ sơ người chơi: lưu/đọc file, cây kỹ năng, kho vũ khí, tiến trình cốt truyện

## 1. Mục đích
Thư mục chứa dữ liệu bền vững của người chơi giữa các ván (level, EXP, vàng, kỹ năng đã học, vũ khí đã mua, màn đã thắng, lựa chọn cốt truyện, tùy chọn) cùng cơ chế ghi/đọc file lưu.
Tách khỏi `Player` vì `Player` chỉ tồn tại trong một ván, còn hồ sơ phải sống lâu dài và được lưu xuống đĩa. Các lớp ở đây không phụ thuộc giao diện.

<table>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/shop-skills.png" alt="Cây kỹ năng" /><br><b>SkillTree</b><br>9 kỹ năng, điểm kỹ năng</td>
    <td align="center" width="33%"><img src="../../../docs/images/shop-weapons.png" alt="Kho vũ khí" /><br><b>WeaponInventory</b><br>Mua, chọn, nâng cấp vũ khí</td>
    <td align="center" width="33%"><img src="../../../docs/images/ending-forgive.png" alt="Kết thúc" /><br><b>StoryProgress</b><br>Lòng Dũng Cảm, kết thúc đã mở</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Saveable.java` | Interface ghi/đọc file lưu; mỗi lớp dùng một tiền tố khóa riêng |
| `PlayerProfile.java` | Hồ sơ tổng: gom các phần con, quy tắc mở khóa màn/boss/Vô Tận/Quạ Sấm, kỷ lục Vô Tận |
| `SaveManager.java` | Nạp/lưu hồ sơ vào file `.properties`, xử lý file hỏng, sao lưu |
| `SkillTree.java` | Cấp đã học của 9 kỹ năng và điểm kỹ năng |
| `WeaponInventory.java` | Vũ khí đã mua, vũ khí đang chọn, cấp nâng cấp vĩnh viễn, giá |
| `StoryProgress.java` | Lòng Dũng Cảm, lựa chọn thoại, thoại đã xem, kết thúc đã mở; `computeEnding()` |
| `Settings.java` | Độ khó, âm lượng nhạc và hiệu ứng (0 đến 100) |
| `NotEnoughCoinException.java` | Ngoại lệ (checked) khi không đủ vàng |
| `Util.java` | Hàm phụ đọc `Properties` không ném lỗi (`final`, chỉ dùng trong package) |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction LR

class Saveable {
    <<interface>>
    +toProperties(Properties p, String prefix) void
    +fromProperties(Properties p, String prefix) void
}
class PlayerProfile {
    -int level
    -int exp
    -int gold
    +isStageUnlocked(int id) boolean
    +isBossUnlocked(BossType t) boolean
    +spendGold(int amount) void
}
class SkillTree
class WeaponInventory
class StoryProgress
class Settings
class SaveManager {
    +load() PlayerProfile
    +save(PlayerProfile p) boolean
    +backupToOld() Path
}

Saveable <|.. PlayerProfile
Saveable <|.. SkillTree
Saveable <|.. WeaponInventory
Saveable <|.. StoryProgress
Saveable <|.. Settings
PlayerProfile *-- SkillTree : tiền tố skill.
PlayerProfile *-- WeaponInventory : tiền tố weapon.
PlayerProfile *-- StoryProgress : tiền tố story.
PlayerProfile *-- Settings : tiền tố settings.
SaveManager ..> PlayerProfile : lưu và nạp
```

* `SaveManager` dùng `DataLoader` (thư mục `animation`) và lấy tên thư mục, tên file lưu từ `GameRules`.
* Bên ngoài gọi vào: `Player.loadFrom/saveTo`; `ShopService` (gọi kho rồi trừ vàng); `RewardSystem` (`markStageCleared`, `markBossCleared`, `recordEndless`); `GameManager`, `DialogueScreen`.

## 4. Luồng hoạt động chính

```mermaid
sequenceDiagram
    participant GM as GameManager
    participant SM as SaveManager
    participant PF as PlayerProfile
    participant F as save.properties
    GM->>SM: saveNow, save(profile)
    SM->>PF: toProperties(p, "")
    PF-->>SM: ghi level, exp, gold, tiến trình, các phần con
    SM->>F: ghi tệp tạm rồi đổi tên
    Note over GM,F: Nạp: chưa có file thì createDefault. Có file thì fromProperties. Lỗi thì đổi file hỏng thành .bak và tạo hồ sơ mới
```

* **Lưu** (sau ván, mua đồ, đổi tùy chọn, thoát): ghi `${user.home}/.ga_chien/save.properties`. Lỗi ghi thì `save()` trả `false` và đặt `getLastWarning()`, game vẫn chạy.
* **Nạp:** đường dẫn lấy từ `-Dgachien.save=...` nếu có; giá trị sai được kẹp hoặc lấy mặc định qua `Util`.
* **Mua vũ khí:** `ShopService.buyWeapon` gọi `WeaponInventory.buyWeapon(t, gold)` (kiểm tra, trả về giá) rồi `profile.spendGold`.

## 5. Cách dùng / mở rộng
* **Trường mới cần lưu:** khai báo trong `PlayerProfile`, thêm một dòng vào `toProperties` và `fromProperties` (dùng `Util.intOf`... để có mặc định); nhóm dữ liệu riêng thì tạo lớp `implements Saveable` với tiền tố riêng.
* **Kỹ năng, vũ khí mới:** thêm vào enum ở `type/` và CSV; `SkillTree`, `WeaponInventory` tự xử lý (cột `price` = 0 nghĩa là có sẵn).
* **Đổi luật mở khóa:** sửa `isStageUnlocked`, `isBossUnlocked`, `isEndlessUnlocked`, `isThunderCrowUnlocked` hoặc `rules.properties`. **Đổi luật chọn kết thúc:** sửa `StoryProgress.computeEnding()` (ngưỡng `ending_forgive_min_courage`).

## 6. Lưu ý
* **Điểm kỹ năng** = cấp người chơi / 3 (tối đa 10) trừ số đã dùng; không có chức năng reset. **Giá nâng cấp vũ khí** = `upgradeCostBase × (cấp + 1)`, tối đa cấp 10.
* `WeaponInventory.buyWeapon/upgradeWeapon` chỉ **kiểm tra và trả về** số vàng phải trừ; nơi gọi (`ShopService`) mới trừ. Kho không tạo đối tượng `Weapon`.
* `NotEnoughCoinException` là checked exception nên giao diện phải bắt; mua vũ khí đã có hoặc nâng cấp khi đã tối đa thì ném `IllegalStateException`; `spendGold` trừ quá số đang có thì ném `IllegalArgumentException`.
* **Mở khóa:** màn n mở khi thắng màn n-1; boss n mở khi thắng màn n; Vô Tận mở từ đầu (`endless_unlocked_from_start`); Quạ Sấm mở khi thắng màn 2.
* `StoryProgress.answer()` trả lời lại cùng câu hỏi thì hoàn điểm dũng cảm cũ nên không cộng dồn. Luật kết thúc trong code còn là **đề xuất** chờ nhóm chốt.
* `WeaponInventory` luôn có `POPCORN`. Ngoài `save.properties` còn có `.bak` (file hỏng) và `.old` (`backupToOld()`). `SAVE_VERSION` hiện chỉ ghi ra file, chưa dùng để so sánh khi nạp.
