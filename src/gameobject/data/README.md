# data — Dữ liệu cân bằng của game: các lớp "Def" và bộ nạp từ res/data

## 1. Mục đích

Mọi con số cân bằng (máu quái, sát thương, tốc độ bắn, giá cửa hàng, thành phần đợt quái, thưởng boss...) nằm trong các file văn bản ở `res/data/` (CSV, `rules.properties`, file hội thoại `.txt`), **không viết cứng trong code**.
Thư mục này đọc các file đó một lần lúc khởi động, đổi mỗi dòng thành một đối tượng bất biến (lớp đuôi `Def`) và gom vào một kho duy nhất `GameData`. Muốn chỉnh cân bằng chỉ cần sửa CSV.

<p align="center"><img src="../../../docs/images/loading.png" width="420" alt="Màn Loading nạp dữ liệu" /><br><i>Màn Loading: bước đầu tiên là nạp và kiểm tra toàn bộ dữ liệu</i></p>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `GameData.java` | Kho dữ liệu toàn game (Singleton): `GameData.get().enemy(t)`, `boss(t)`, `weapon(t)`, `stage(id)`... |
| `GameDataLoader.java` | Đọc từng file và đổ vào `GameData`; `validate()` kiểm tra tham chiếu chéo |
| `GameDataException.java` | Lỗi dữ liệu, nêu tên file, dòng, cột |
| `GameRules.java` | Hằng số chung từ `rules.properties` (FPS, hồi va chạm, cấp tối đa...), có mặc định khi thiếu khóa |
| `StatScale.java` | Hệ số nhân chỉ số quái (độ khó × chu kỳ Vô Tận), tính một lần lúc sinh quái |
| `WeaponDef`, `EnemyDef`, `ItemDef`, `BossDef`, `StageDef`, `LevelDef`, `SkillDef`, `DifficultyDef`... | Mỗi lớp là một `record` ứng với một dòng CSV |
| `DropEntry.java`, `DropTable.java` | Bảng rơi đồ của một loại quái (mỗi dòng tung xúc xắc độc lập) |
| `BossPhaseDef`, `BossRewardDef`, `StageEffectDef`, `EndlessWaveDef`, `EndlessDropRule` | Giai đoạn boss, thưởng boss, hiệu ứng màn, wave và luật rơi đồ Vô Tận |
| `DialogueScript`, `DialogueLine`, `DialogueChoice` | Đọc file hội thoại `story_*.txt` thành đoạn, dòng thoại và lựa chọn |

File dữ liệu và lớp đọc nó:

| File trong `res/data/` | Lớp nhận | Nội dung |
|---|---|---|
| `rules.properties` | `GameRules` | hằng số chung |
| `weapons.csv`, `enemies.csv`, `items.csv` | `WeaponDef`, `EnemyDef`, `ItemDef` | vũ khí, quái, vật phẩm |
| `enemy_drops.csv`, `endless_drops.csv` | `DropTable`, `EndlessDropRule` | xác suất rơi đồ |
| `levels.csv`, `skills.csv`, `difficulty.csv` | `LevelDef`, `SkillDef`, `DifficultyDef` | cấp, cây kỹ năng, độ khó |
| `stages.csv`, `stage_effects.csv`, `endless_waves.csv` | `StageDef`, `StageEffectDef`, `EndlessWaveDef` | màn, hiệu ứng màn, wave Vô Tận |
| `bosses.csv`, `boss_phases.csv`, `boss_rewards.csv` | `BossDef`, `BossPhaseDef`, `BossRewardDef` | boss |
| `story_stage1..5.txt`, `story_ending.txt` | `DialogueScript` | hội thoại và kết thúc |
| `pi_dialogue.csv` | lưu thẳng vào `GameData` | lời thoại của Pi |
| `animations.csv`, `backgrounds.csv`, `audio.csv` | do `animation/` đọc | sprite, nền, âm thanh |

`boss_fx.csv` và `shop.csv` có trong `res/data/` nhưng hiện **không có code Java nào đọc**.

## 3. Quan hệ giữa các lớp

```mermaid
flowchart LR
    F["res/data/*.csv<br/>rules.properties<br/>story_*.txt"] -->|"DataLoader (animation)"| L["GameDataLoader<br/>loadAll, validate"]
    L --> G["GameData<br/>(Singleton)"]
    G --> D1["Map: weapons, enemies,<br/>items, bosses, skills"]
    G --> D2["List: bossPhases, stages,<br/>levels, endlessWaves"]
    G --> D3["GameRules, DialogueScript"]
    D1 --> U["Phần còn lại của game<br/>GameData.get().enemy(CROW)"]
    D2 --> U
    D3 --> U
```

* Các lớp `Def` là `record` bất biến: đọc một lần, chỉ đọc không sửa.
* Cột `id` trong CSV phải trùng tên hằng enum ở `type/`.
* `StatScale` kết hợp `DifficultyDef` và `GameRules` thành bốn hệ số (máu, sát thương, tốc độ, thưởng) cho từng chu kỳ Vô Tận.

## 4. Luồng hoạt động chính
1. Màn Loading gọi `GameData.get().load()` đúng một lần; `loadAll` xóa dữ liệu cũ, đọc `rules.properties` (thiếu thì dùng mặc định), rồi từng CSV và file hội thoại.
2. `GameData.validate()` kiểm tra chéo và trả danh sách lỗi (rỗng là ổn): mỗi enum có dòng CSV, sprite id có trong `animations.csv`, đủ 5 màn, thành phần quái đúng khuôn (`6G+4V`), `levels.csv` đủ cấp, kết thúc truyện đủ ba đoạn...
3. Khi chơi, mã khác gọi `GameData.get().xxx(...)`; thiếu dữ liệu thì `require(...)` ném `GameDataException` nêu tên file.

## 5. Cách dùng / mở rộng
* **Chỉnh một con số:** sửa đúng dòng CSV, không cần sửa code.
* **Thêm loại dữ liệu mới:** tạo `record XxxDef`, thêm `Map`/`List` và hàm tra cứu trong `GameData`, thêm đoạn đọc `rows("xxx.csv")` trong `GameDataLoader.loadAll`, thêm kiểm tra vào `validate` nếu có tham chiếu.
* **Quái, vật phẩm, vũ khí mới:** thêm hằng số vào enum ở `type/` rồi thêm dòng CSV.

## 6. Lưu ý
* `GameData` là Singleton, chỉ `load()` một lần lúc Loading; `GameDataLoader` có phạm vi gói, chỉ `GameData` gọi nó.
* Máu boss = số hit × `HP_PER_HIT` (10), không phải số máu trực tiếp.
* Thời gian trong dữ liệu tính bằng **frame** (80 FPS), tốc độ bằng pixel mỗi frame.
* `max_enemies_on_screen=20` trong `rules.properties` giới hạn số quái cùng lúc.
