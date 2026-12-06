# enemy — Quái thường: khuôn mẫu chung, 5 loại quái và nhà máy tạo quái

## 1. Mục đích

Thư mục chứa lớp cha `Enemy` (máu, hitbox, bắn đạn, hoạt ảnh, hồi va chạm; boss cũng dùng chung) và 5 loại **quái thường**, mỗi loại chỉ khác nhau ở **quỹ đạo di chuyển**.
Chỉ số từng loại (máu, sát thương, tốc độ, kiểu bắn, thưởng) đọc từ `res/data/enemies.csv` qua `EnemyDef`, rồi nhân với hệ số độ khó (`StatScale`) lúc sinh quái. Boss cũng là `Enemy` nhưng nằm ở `boss/`.

<table>
  <tr>
    <td align="center" width="20%"><img src="https://github.com/user-attachments/assets/3d7a184d-7eba-4e21-b71b-2409c9de69af" width="64" alt="Gà bị tẩy não" /><br><b>BrainwashedChicken</b><br>25 máu</td>
    <td align="center" width="20%"><img src="https://github.com/user-attachments/assets/fbb9af47-e339-4343-88c8-18ac952aae98" width="64" alt="Vịt lính" /><br><b>SoldierDuck</b><br>50 máu</td>
    <td align="center" width="20%"><img src="https://github.com/user-attachments/assets/aad55245-ee01-41b9-a58c-6436141f1d5a" width="64" alt="Quạ" /><br><b>Crow</b><br>20 máu</td>
    <td align="center" width="20%"><img src="https://github.com/user-attachments/assets/3a119f60-265b-4f0f-a76e-8e5a62c214ee" width="64" alt="Gà robot" /><br><b>RobotChicken</b><br>100 máu</td>
    <td align="center" width="20%"><img src="https://github.com/user-attachments/assets/36dfdc32-e23c-4e46-a6a9-d6ba3853ba99" width="64" alt="Lính Ưng" /><br><b>Eagle</b><br>35 máu</td>
  </tr>
</table>

<p align="center"><img src="../../../docs/images/stage4-bao-sam.png" width="420" alt="Lính Ưng ở màn 4" /><br><i>Lính Ưng bay vòng cung ở màn 4 (số máu: độ Thường)</i></p>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Enemy.java` | Lớp cha trừu tượng; `update()` là `final`, lớp con chỉ viết `move()` |
| `BrainwashedChicken.java` | Rơi xuống và lượn sóng sin, không bắn |
| `SoldierDuck.java` | Đi zigzag, chạm mép thì đổi hướng và hạ thấp, bắn nhắm người chơi |
| `Crow.java` | Trượt chậm xuống, nhắm người chơi rồi lao thẳng theo hướng đã khóa |
| `RobotChicken.java` | Bay xuống độ cao 80 rồi tuần tra ngang, bắn quạt 2 viên |
| `Eagle.java` | Bay theo các cung tròn nối tiếp, bắn quạt 3 viên |
| `EnemyFactory.java` | Tạo quái theo `EnemyType`: `create(type, x, target, scale)`, `createWithHits(...)` |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction TB

class Character {
    <<abstract>>
}
class Enemy {
    <<abstract>>
    -EnemyType type
    -Weapon weapon
    #move() void
    +update() void
    +claimReward() boolean
    +knockback(float px) void
}
class EnemyFactory {
    +create(EnemyType t, float x, GameObject target, StatScale s) Enemy
    +createWithHits(EnemyType t, float x, float y, int hits, GameObject target) Enemy
}

Character <|-- Enemy
Enemy <|-- BrainwashedChicken
Enemy <|-- SoldierDuck
Enemy <|-- Crow
Enemy <|-- RobotChicken
Enemy <|-- Eagle
Enemy <|-- Boss
Enemy o-- Weapon : vũ khí quái
Enemy ..> EnemyDef : đọc chỉ số
EnemyFactory ..> Enemy : tạo
EnemyFactory ..> StatScale : nhân chỉ số
```

Mẫu **Template Method** (`Enemy.update()` final, lớp con viết `move()`) và **Factory** (`EnemyFactory` chọn lớp con bằng `switch` trên `EnemyType`).

## 4. Luồng hoạt động chính

```mermaid
flowchart LR
    A["Enemy.update"] --> B["updateAnimation"]
    B --> C["giảm contactTimer"]
    C --> D["move<br/>quỹ đạo riêng"]
    D --> E["vào màn hình?<br/>weapon.update, tạo đạn"]
    E --> F["checkOffScreen<br/>ra ngoài thì destroy"]
```

**Quái bị hạ:** `CollisionManager.hitEnemy` gọi `takeDamage`; nếu quái chết thì `claimReward()` trả `true` đúng một lần và phát `ENEMY_KILLED`. Cộng EXP và rơi đồ do `GameSession.onEnemyKilled` và `DropManager` làm, không nằm ở đây. Quái tự bay khỏi màn thì không tính là bị hạ.

## 5. Cách dùng / mở rộng
* **Chỉnh chỉ số quái:** sửa dòng trong `enemies.csv`. Kiểu bắn (`NONE`, `AIMED`, `FAN`...) cấu hình bằng cột `fire_pattern`, `bullet_count`; lớp con không cần viết code bắn.
* **Thêm loại quái:** thêm `EnemyType`, dòng `enemies.csv` và `animations.csv`, viết lớp con với `move()`, thêm `case` trong cả hai `switch` của `EnemyFactory`, và ký tự thành phần ở `WaveSpawner.parseComposition` nếu cần.

## 6. Lưu ý
* Hitbox bằng 80% kích thước hình vẽ. Quái chưa vào màn hình thì chưa bắn và chưa nhận đạn (`isVisible()`).
* Quái chạm người chơi chỉ gây sát thương mỗi `contact_cooldown_frames` frame; quái **không** mất máu khi đâm người chơi.
* Hai constructor: một cho quái thường (đọc `EnemyDef`), một cho boss (`type = null`, không có EXP riêng).
* `knockback` mặc định đẩy lên trên; `Eagle` và `RobotChicken` ghi đè để không phá quỹ đạo. `createWithHits` dùng cho chuỗi quái nhỏ của Vịt Đầu Đàn (máu = số hit × `HP_PER_HIT`).
