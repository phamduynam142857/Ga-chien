# type — Các enum dùng chung toàn dự án

## 1. Mục đích
Thư mục chứa 17 kiểu liệt kê (`enum`) mô tả các loại, chế độ, trạng thái cố định của game: loại quái, boss, vật phẩm, vũ khí, kỹ năng, độ khó, chế độ chơi, sự kiện...
Tách riêng để mọi thư mục (`data`, `manager`, `profile`, `userinterface`...) cùng dùng một bộ tên mà không phụ thuộc lẫn nhau, và để tên trong file CSV và file lưu khớp với tên enum.

## 2. Danh sách file

| File | Vai trò | Các giá trị chính |
|---|---|---|
| `BossMode.java` | Boss chạy bản nhẹ hay đầy đủ | `STORY`, `BOSS_MODE` |
| `BossType.java` | Năm boss | `BOSS_TURKEY`, `BOSS_DUCK_CAPTAIN`, `BOSS_MIMI`, `BOSS_THUNDER_EAGLE`, `BOSS_SKY_EAGLE` |
| `Difficulty.java` | Ba độ khó | `EASY`, `NORMAL`, `HARD` |
| `EndingType.java` | Ba kết thúc truyện | `FORGIVE`, `LEAVE`, `REVENGE` |
| `EnemyType.java` | Năm loại quái thường | `BRAINWASHED_CHICKEN`, `SOLDIER_DUCK`, `CROW`, `ROBOT_CHICKEN`, `EAGLE` |
| `EscortTiming.java` | Lúc boss Vô tận gọi quái hộ tống | `NONE`, `START`, `HALF`, `START_HALF`; hàm `atStart()`, `atHalf()` |
| `EventType.java` | Loại sự kiện trong ván (cho `EventBus`) | `ENEMY_KILLED`, `BOSS_PHASE_CHANGED`, `BOSS_DEFEATED`, `ITEM_COLLECTED`, `PLAYER_DAMAGED`, `PLAYER_LEVEL_UP`, `WAVE_STARTED`, `WAVE_CLEARED`, `SKILL_LEARNED`, `PLAYER_SHOT` |
| `FirePattern.java` | Kiểu bắn của vũ khí quái/boss | `STRAIGHT`, `AIMED`, `FAN`, `CIRCLE`, `NONE` |
| `FormationType.java` | Đội hình sinh quái | `ROW`, `V_SHAPE`, `V_INVERTED`, `STAGGERED`, `PINCER`, `TWO_WINGS`, `MULTI_ROW`, `SHIELD` |
| `GameMode.java` | Ba chế độ chơi | `STORY`, `BOSS`, `ENDLESS` |
| `HazardEffect.java` | Tác dụng của vùng nguy hiểm | `NONE`, `BLOCK_BULLETS`, `SLOW`, `PUSH`, `DAMAGE` |
| `HazardState.java` | Vòng đời của vùng nguy hiểm | `TELEGRAPH`, `ACTIVE`, `FADING`, `DONE` |
| `ItemType.java` | Năm loại vật phẩm | `COIN`, `PADDY`, `RED_WORM`, `STRAW_SHIELD`, `STAR` |
| `ProjectileBehavior.java` | Hành vi của đạn | `NORMAL`, `EXPLOSIVE`, `HOMING` |
| `SkillBranch.java` | Ba nhánh cây kỹ năng | `IRON_SPUR`, `WIND_WING`, `GOLDEN_EGG` |
| `SkillType.java` | Chín kỹ năng | `POWER_PIERCE`, `POWER_EXPLODE`, `POWER_CRIT`, `WIND_DASH`, `WIND_FIRERATE`, `WIND_DODGE`, `GOLD_REGEN`, `GOLD_SHIELD`, `GOLD_MAGNET` |
| `WeaponType.java` | Các vũ khí của người chơi | `POPCORN`, `BOMB_EGG`, `ROCKET_FEATHER`, `LEMON_LEAF` |

## 3. Quan hệ giữa các lớp
Các enum không kế thừa nhau; chỉ `EscortTiming` có thêm hai hàm phụ. Chúng là "từ vựng" mà các lớp khác dùng:
- `data/`: `GameDataLoader` đọc CSV rồi đổi chữ trong cột thành enum (ví dụ cột `branch` của `skills.csv` thành `SkillBranch`, cột `behavior` của `weapons.csv` thành `ProjectileBehavior`); `SkillDef` dùng `SkillBranch`; `EndlessWaveDef` dùng `EscortTiming`.
- `gameobject` (lõi): `Weapon` dùng `WeaponType`, `FirePattern`, `ProjectileBehavior`; `Projectile` dùng `ProjectileBehavior`; `PlayerStats` dùng `SkillType`.
- `hazard/Hazard.java` dùng `HazardState` (và `HazardEffect`); `manager/` dùng `GameMode`, `EventType`, `FormationType`; `boss/` dùng `BossType`, `BossMode`.
- `profile/`: `PlayerProfile` dùng `BossType`; `Settings` dùng `Difficulty`; `StoryProgress` dùng `EndingType`; `SkillTree` dùng `SkillType`; `WeaponInventory` dùng `WeaponType`.

## 4. Luồng hoạt động chính (một giá trị enum đi từ file dữ liệu tới game)
1. Tên enum được viết trong CSV hoặc file lưu (ví dụ `POPCORN` trong `weapons.csv`, `NORMAL` trong `save.properties`).
2. `GameDataLoader` (hoặc `Util.enumOf` / `Util.enumListOf` trong `profile/`) đổi chữ thành giá trị enum; tên sai thì loader báo lỗi, còn `Util` dùng giá trị mặc định hoặc bỏ qua.
3. Lớp logic dùng `switch` hoặc so sánh trên enum (ví dụ `Weapon.shoot()` rẽ nhánh theo `FirePattern`).
4. Khi lưu, ghi lại bằng `enum.name()` (ví dụ `Settings.toProperties`).

## 5. Cách dùng / mở rộng
- Thêm loại quái: thêm giá trị vào `EnemyType`, thêm dòng trong `enemies.csv`, thêm lớp trong `enemy/` và đăng ký trong `EnemyFactory`.
- Thêm vật phẩm: thêm vào `ItemType`, `items.csv`, thêm lớp trong `item/` và `ItemFactory`.
- Thêm vũ khí: thêm vào `WeaponType` và `weapons.csv` (xem README của `gameobject`).
- Thêm kỹ năng: thêm vào `SkillType` và `skills.csv`, rồi xử lý trong `PlayerStats.from()`.
- Thêm kiểu bắn hoặc đội hình: thêm vào `FirePattern` (cộng `case` trong `Weapon.shoot()`) hoặc `FormationType` (cộng xử lý trong `manager/FormationFactory`).
- Sau khi thêm giá trị, tìm các `switch` trên enum đó để bổ sung nhánh mới.

## 6. Lưu ý
- `Difficulty`: THỨ TỰ KHÔNG ĐƯỢC ĐỔI vì `ordinal()` dùng làm chỉ số cột (dễ, thường, khó) trong CSV, ví dụ `BossDef.getHp(Difficulty)`.
- `BossType`: `PlayerProfile.isBossUnlocked` dùng `ordinal() + 1` làm số màn phải thắng, và `GameSession` dùng `bossType.ordinal() + 1` làm `stageId`; đổi thứ tự sẽ sai mở khóa.
- `ProjectileBehavior`: Xuyên KHÔNG phải một giá trị mà là thuộc tính của đạn (`Projectile.pierceLeft`, từ kỹ năng Đạn Xuyên).
- `HazardEffect.NONE` chỉ để báo hiệu, không gây hại; `FirePattern.NONE` là không bắn.
- `GameMode` (`STORY`, `BOSS`, `ENDLESS`) và `BossMode` (`STORY`, `BOSS_MODE`) là hai enum khác nhau, dễ nhầm; `BossMode.BOSS_MODE` dùng cho cả Đấu Boss và Vô tận.
- `WeaponType` không còn vũ khí "Tia Gáy" (đã bỏ theo chú thích trong code).
- Tên enum được ghi vào file lưu (`save.properties`): đổi tên một giá trị sẽ làm hồ sơ cũ không đọc được giá trị đó (`Util` sẽ bỏ qua hoặc dùng mặc định).
