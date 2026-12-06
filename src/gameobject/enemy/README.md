# enemy — Quái thường: khuôn mẫu chung, 5 loại quái và nhà máy tạo quái

## 1. Mục đích

Thư mục này chứa lớp cha `Enemy` (mọi thứ quái và boss đều dùng chung: máu, hitbox, bắn đạn, hoạt ảnh, hồi va chạm) và 5 loại **quái thường**, mỗi loại chỉ khác nhau ở **quỹ đạo di chuyển**.
Chỉ số của từng loại (máu, sát thương, tốc độ, kiểu bắn, thưởng) **không viết cứng** mà đọc từ `res/data/enemies.csv` qua `EnemyDef`, rồi nhân với hệ số độ khó (`StatScale`) lúc sinh quái.
Boss cũng là `Enemy` nhưng nằm ở thư mục `boss/`.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Enemy.java` | Lớp cha trừu tượng: chỉ số, hitbox, vũ khí, hoạt ảnh, thưởng, hồi va chạm | `update()` (final), `move()` (lớp con viết), `claimReward()`, `knockback()` |
| `BrainwashedChicken.java` | Gà bị tẩy não: rơi xuống và lượn sóng sin, không bắn | `move()` |
| `SoldierDuck.java` | Vịt lính: đi zigzag, chạm mép thì đổi hướng và hạ thấp, bắn nhắm người chơi | `move()` |
| `Crow.java` | Quạ: trượt chậm xuống rồi nhắm vào người chơi và lao thẳng theo hướng đã khóa | `move()`, `aim()` |
| `RobotChicken.java` | Gà robot: bay xuống chốt ở độ cao 80 rồi tuần tra ngang, bắn quạt 2 viên | `move()` |
| `Eagle.java` | Lính Ưng: bay theo các cung tròn nối tiếp, bắn quạt 3 viên | `move()` |
| `EnemyFactory.java` | Nhà máy tạo quái theo `EnemyType` | `create(type, x, target, scale)`, `createWithHits(...)` |

## 3. Quan hệ giữa các lớp

```
GameObject -> Character -> Enemy -> BrainwashedChicken / SoldierDuck / Crow / RobotChicken / Eagle
                                \-> Boss (thư mục boss/)

EnemyFactory.create(type, ...) --> new XxxQuái(x, scale)
Enemy  ---đọc chỉ số--->  GameData.get().enemy(type)  (EnemyDef, từ enemies.csv)
Enemy  ---giữ--->  Weapon (nếu kiểu bắn khác NONE)  và  Animator (sprite)
```

- Mẫu **Template Method**: `Enemy.update()` là `final`, lớp con chỉ viết `move()` (và có thể `drawPlaceholder()`, `knockback()`).
- Mẫu **Factory**: `EnemyFactory` chọn lớp con bằng `switch` trên `EnemyType`.
- `EnemyType` (5 giá trị) nằm ở `gameobject/type/`.

## 4. Luồng hoạt động chính

**Một frame của quái** (`Enemy.update()`, được `GameSession.update()` gọi):
1. Nếu quái đã chết thì thoát.
2. `updateAnimation()`: đổi khung hình sprite.
3. Giảm bộ đếm hồi va chạm `contactTimer`.
4. `move()`: quỹ đạo riêng của từng loại quái.
5. Nếu có vũ khí và quái đã vào màn hình (`isVisible()`): gắn vũ khí vào quái (`mountOnEnemy`) rồi `weapon.update()`. Vũ khí tự đếm hồi chiêu và tạo đạn; `GameSession` lấy đạn ra qua `pollProjectiles()`.
6. `checkOffScreen()`: bay quá đáy hoặc quá xa hai bên thì `destroy()` (không tính là bị hạ, không có thưởng).

**Quái bị hạ:** `CollisionManager.hitEnemy` gọi `takeDamage`; nếu quái chết thì `claimReward()` trả `true` đúng một lần và phát sự kiện `ENEMY_KILLED`. Việc cộng EXP và rơi đồ **không nằm ở đây** mà ở `GameSession.onEnemyKilled` và `DropManager`.

**Các quỹ đạo:**
- `BrainwashedChicken`: `y += speed`, `x = startX + sin(waveTimer) * 35`.
- `SoldierDuck`: đi ngang với tốc độ riêng, `y += speed * 0,6`; chạm mép thì đổi hướng và `y += 20`.
- `Crow`: khi chưa nhắm thì `y += speed * 0,5` cho tới `AIM_Y = 40`, sau đó khóa hướng tới người chơi và đi thẳng theo hướng đó.
- `RobotChicken`: xuống tới `targetY = 80`, sau đó đi ngang qua lại giữa hai mép (cách mép 20).
- `Eagle`: cung tròn nửa elip (bán kính 140 x 100), hết một cung thì đổi chiều quét; tâm cung trôi dần xuống.

## 5. Cách dùng / mở rộng

- **Chỉnh chỉ số quái** (máu, sát thương, tốc độ, hồi chiêu bắn, thưởng): sửa dòng tương ứng trong `res/data/enemies.csv`.
- **Thêm loại quái mới:**
  1. Thêm hằng số vào `type/EnemyType`.
  2. Thêm dòng trong `enemies.csv` (và sprite trong `animations.csv`).
  3. Viết lớp `XxxQuái extends Enemy` với `move()`.
  4. Thêm `case` trong cả hai `switch` của `EnemyFactory`.
  5. Nếu cần có trong đợt quái, thêm ký tự thành phần ở `WaveSpawner.parseComposition`.
- Kiểu bắn (`NONE`, `AIMED`, `FAN`...) cấu hình bằng cột `fire_pattern` và `bullet_count`; không cần viết code bắn trong lớp con.

## 6. Lưu ý

- **Hitbox nhỏ hơn hình vẽ:** `Enemy.getBounds()` dùng 80% kích thước (`HITBOX_RATIO = 0,8`), cánh và viền ảnh không tính vào va chạm.
- **Quái chưa vào màn hình thì chưa bắn và chưa nhận đạn** (`isVisible()`); `CollisionManager` bỏ qua quái không nhìn thấy.
- **Hồi va chạm:** quái chạm người chơi chỉ gây sát thương mỗi `contact_cooldown_frames` frame (xem `rules.properties`).
- **Hai constructor:** một dành cho quái thường (đọc `EnemyDef`), một dành cho boss (chỉ số do `Boss` tự tính, `type = null`, không có EXP riêng).
- **Đẩy lùi** (`knockback`): mặc định đẩy lên trên; `Eagle` và `RobotChicken` ghi đè để không phá quỹ đạo của chúng.
- `EnemyFactory.createWithHits` dùng cho chuỗi quái nhỏ của boss Vịt Đầu Đàn: máu bằng số hit nhân `BossDef.HP_PER_HIT`.
