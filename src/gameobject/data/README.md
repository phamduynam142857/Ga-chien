# data — Dữ liệu cân bằng của game: các lớp "Def" và bộ nạp từ res/data

## 1. Mục đích

Mọi con số cân bằng của game (máu quái, sát thương, tốc độ bắn, giá cửa hàng, thành phần đợt quái, phần thưởng boss...) nằm trong các file văn bản ở `res/data/` (CSV, `rules.properties`, các file hội thoại `.txt`), **không viết cứng trong code**.
Thư mục này đọc các file đó vào bộ nhớ một lần lúc game khởi động, đổi mỗi dòng thành một đối tượng bất biến (lớp có đuôi `Def`), và gom tất cả vào một kho duy nhất là `GameData`.
Nhờ vậy muốn chỉnh cân bằng chỉ cần sửa CSV, không phải biên dịch lại code.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `GameData.java` | Kho dữ liệu toàn game (Singleton); trả `Def` theo loại | `GameData.get()`, `load()`, `validate()`, `enemy(t)`, `boss(t)`, `weapon(t)`, `stage(id)`, `phasesFor(boss, mode)` |
| `GameDataLoader.java` | Đọc từng file CSV/properties/hội thoại và đổ vào `GameData`; kiểm tra tham chiếu chéo | `loadAll(d)`, `validate(d)` |
| `GameDataException.java` | Lỗi dữ liệu (file thiếu, cột sai, giá trị sai) | `GameDataException` |
| `GameRules.java` | Hằng số chung từ `rules.properties` (FPS, hồi chiêu va chạm, cấp tối đa...), có giá trị mặc định khi thiếu khóa | `GameRules` |
| `StatScale.java` | Hệ số nhân chỉ số quái (độ khó x chu kỳ Vô tận), tính một lần lúc sinh quái | `StatScale.of(...)`, `none()`, `withEnemyMultipliers` |
| `WeaponDef.java` | Một dòng `weapons.csv` | record `WeaponDef` |
| `EnemyDef.java` | Một dòng `enemies.csv` | record `EnemyDef` |
| `ItemDef.java` | Một dòng `items.csv` | record `ItemDef` |
| `DropEntry.java`, `DropTable.java` | Bảng rơi đồ của một loại quái (từ `enemy_drops.csv`); mỗi dòng tung xúc xắc độc lập | `DropEntry`, `DropTable` |
| `BossDef.java` | Một dòng `bosses.csv` (máu theo hit, số viên quạt, đạn...) | `getHp(difficulty)`, `HP_PER_HIT = 10` |
| `BossPhaseDef.java` | Một dòng `boss_phases.csv` (giai đoạn, khoảng máu, pattern, tham số) | record `BossPhaseDef` |
| `BossRewardDef.java` | Một dòng `boss_rewards.csv` (phần thưởng chắc chắn khi hạ boss) | record `BossRewardDef` |
| `StageDef.java` | Một dòng `stages.csv` (3 đợt quái, boss, nền, hệ số màn) | record `StageDef` |
| `StageEffectDef.java` | Một dòng `stage_effects.csv` (vùng chậm, sét, gió của màn) | record `StageEffectDef` |
| `LevelDef.java` | Một dòng `levels.csv` (EXP lên cấp, máu tối đa, điểm kỹ năng) | record `LevelDef` |
| `SkillDef.java` | Một dòng `skills.csv` (cây kỹ năng) | record `SkillDef` |
| `DifficultyDef.java` | Một dòng `difficulty.csv` (hệ số máu, sát thương, tốc độ, thưởng) | record `DifficultyDef` |
| `EndlessWaveDef.java` | Một dòng `endless_waves.csv` (chế độ Vô tận) | record `EndlessWaveDef` |
| `EndlessDropRule.java` | Một dòng `endless_drops.csv` (luật rơi đồ Vô tận) | record `EndlessDropRule` |
| `DialogueScript.java` | Đọc một file hội thoại `story_*.txt` thành các đoạn | `DialogueScript.parse(...)` |
| `DialogueLine.java`, `DialogueChoice.java` | Một dòng thoại và một lựa chọn trả lời | record `DialogueLine`, `DialogueChoice` |

### Bảng: file dữ liệu trong `res/data/` và lớp đọc nó

| File | Lớp nhận | Nội dung |
|---|---|---|
| `rules.properties` | `GameRules` | hằng số chung (FPS, `max_enemies_on_screen`, `contact_cooldown_frames`...) |
| `weapons.csv` | `WeaponDef` | sát thương, tốc độ bắn, giá, nâng cấp, hành vi đạn |
| `enemies.csv` | `EnemyDef` | máu, sát thương va chạm, thưởng, kiểu bắn của quái thường |
| `items.csv` | `ItemDef` | kích thước, tốc độ rơi, giá trị, hiệu ứng vật phẩm |
| `enemy_drops.csv` | `DropTable`, `DropEntry` | xác suất rơi đồ của từng loại quái |
| `levels.csv` | `LevelDef` | EXP, máu tối đa theo cấp |
| `skills.csv` | `SkillDef` | cây kỹ năng 3 nhánh |
| `difficulty.csv` | `DifficultyDef` | hệ số theo độ khó |
| `stages.csv` | `StageDef` | 5 màn: 3 đợt quái, boss, nền, thoại |
| `stage_effects.csv` | `StageEffectDef` | hiệu ứng nền của màn (làm chậm, sét, gió) |
| `bosses.csv` | `BossDef` | số hit, đạn, thưởng EXP và điểm của boss |
| `boss_phases.csv` | `BossPhaseDef` | giai đoạn và kiểu tấn công của boss |
| `boss_rewards.csv` | `BossRewardDef` | đồ rơi chắc chắn khi hạ boss |
| `endless_waves.csv` | `EndlessWaveDef` | các wave Vô tận |
| `endless_drops.csv` | `EndlessDropRule` | luật rơi đồ Vô tận |
| `pi_dialogue.csv` | (lưu thẳng vào `GameData`, lấy bằng `piLine(key)`) | lời thoại của Pi ở cửa hàng |
| `story_stage1..5.txt`, `story_ending.txt` | `DialogueScript` | hội thoại cốt truyện và kết thúc |
| `animations.csv`, `backgrounds.csv`, `audio.csv` | không đi qua thư mục này mà do `animation/` đọc (`SpriteCatalog`, `BackgroundDef`, `AudioManager`) | sprite, nền, âm thanh |

Hai file `boss_fx.csv` và `shop.csv` có trong `res/data/` nhưng **không có đoạn code Java nào đọc chúng** (tìm trong `src/` và `tools/` không thấy), nên hiện chưa ảnh hưởng gì tới game.

## 3. Quan hệ giữa các lớp

```
res/data/*.csv, rules.properties, story_*.txt
        |  (DataLoader trong animation/ đọc dòng và cột)
        v
GameDataLoader.loadAll(GameData)  --->  GameData (Singleton)
                                          |-- Map<Loại, XxxDef>   (weapons, enemies, items, bosses, skills...)
                                          |-- List<XxxDef>        (bossPhases, stages, levels, endlessWaves...)
                                          '-- GameRules, DialogueScript...
Phần còn lại của game:  GameData.get().enemy(EnemyType.CROW) -> EnemyDef
```

- Các lớp `Def` là `record` (bất biến): đọc một lần, chỉ đọc không sửa.
- Các lớp `Def` tham chiếu tới các enum trong `gameobject/type/` (`EnemyType`, `BossType`, `ItemType`, `WeaponType`, `SkillType`, `Difficulty`...), nên tên trong cột `id` của CSV phải trùng tên hằng enum.
- `StatScale` kết hợp `DifficultyDef` và `GameRules` thành bốn hệ số (máu, sát thương, tốc độ, thưởng) cho từng chu kỳ Vô tận.

## 4. Luồng hoạt động chính

1. Màn Loading gọi `GameData.get().load()` đúng một lần.
2. `GameDataLoader.loadAll` xóa dữ liệu cũ, đọc `rules.properties` (thiếu thì dùng mặc định và in cảnh báo), rồi đọc lần lượt từng CSV bằng `rows("tên.csv")` và đổ vào các `Map`/`List` của `GameData`; cuối cùng nạp các file hội thoại.
3. `GameData.validate()` kiểm tra chéo: mỗi enum đều có dòng trong CSV, sprite id có trong `animations.csv`, `stages.csv` đủ 5 màn, thành phần quái đúng khuôn (ví dụ `6G+4V`), `levels.csv` đủ số cấp, hai kỹ năng không trùng ô, kết thúc truyện có đủ ba đoạn... Trả về danh sách lỗi, rỗng nghĩa là ổn.
4. Trong lúc chơi, mã khác gọi `GameData.get().xxx(...)` để lấy `Def` (ví dụ `boss(type)`, `phasesFor(type, mode)`, `stage(id)`, `level(lv)`). Nếu thiếu dữ liệu, `require(...)` ném `GameDataException` nêu rõ tên file.

## 5. Cách dùng / mở rộng

- **Chỉnh một con số:** sửa đúng dòng trong CSV; không cần sửa code.
- **Thêm một loại dữ liệu mới** (ví dụ một CSV mới):
  1. Tạo `record XxxDef` trong thư mục này.
  2. Thêm `Map`/`List` tương ứng trong `GameData` và hàm tra cứu.
  3. Thêm đoạn `for (Row r : rows("xxx.csv"))` trong `GameDataLoader.loadAll`.
  4. Thêm kiểm tra vào `validate` nếu có tham chiếu tới file khác.
- **Thêm một loại quái / vật phẩm / vũ khí:** thêm hằng số vào enum tương ứng ở `type/`, rồi thêm dòng trong CSV (`validate` sẽ báo lỗi nếu bạn quên).

## 6. Lưu ý

- `GameData` là **Singleton**; chỉ gọi `load()` một lần lúc Loading.
- Tên `id` trong CSV phải trùng tên hằng enum (viết hoa); sai là báo lỗi ngay khi nạp.
- Máu boss tính bằng số hit nhân `HP_PER_HIT` (10), không phải số máu trực tiếp (`BossDef.getHp`).
- Thời gian trong dữ liệu tính bằng frame (80 FPS), tốc độ bằng pixel mỗi frame (ghi ở đầu `rules.properties`).
- `rules.properties` có `max_enemies_on_screen=20`: giới hạn số quái cùng lúc trên màn hình.
- Lớp `GameDataLoader` có phạm vi gói (`final class`, không `public`): chỉ `GameData` gọi nó.
