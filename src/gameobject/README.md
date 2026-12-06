# gameobject — Lõi đối tượng game: lớp cha chung, người chơi, vũ khí, đạn, chiêu cuối

## 1. Mục đích
Thư mục chứa các lớp nền tảng của mọi vật thể trong ván chơi: lớp cha `GameObject`, nhân vật có máu `Character`, người chơi `Player`, vũ khí `Weapon`, đạn `Projectile`, chỉ số kỹ năng `PlayerStats` và chiêu cuối `SpecialSkill` / `ThunderCrow`.
Quái, boss, vật phẩm, vùng nguy hiểm (các thư mục con) cùng kế thừa một khung chung (`update()`, `render()`, `getBounds()`); dữ liệu bền vững (level, vàng, kỹ năng đã học) nằm ở `profile/`. Tài liệu này chỉ nói về các file nằm trực tiếp trong `src/gameobject/`.

<table>
  <tr>
    <td align="center" width="33%"><img src="../../docs/images/shop-weapons.png" alt="Vũ khí" /><br><b>Weapon</b><br>4 vũ khí của người chơi</td>
    <td align="center" width="33%"><img src="../../docs/images/qua-sam.png" alt="Quạ Sấm" /><br><b>ThunderCrow</b><br>Chiêu cuối (phím R)</td>
    <td align="center" width="33%"><img src="../../docs/images/level-up.png" alt="Lên cấp" /><br><b>Player</b><br>Lên cấp trong ván</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `GameObject.java` | Cha của mọi đối tượng: vị trí, kích thước, `isAlive`, `animator`; `update()`, `render()` trừu tượng |
| `Character.java` | Đối tượng có máu (`takeDamage`, `heal`), cha của `Player` và `Enemy` |
| `Player.java` | Người chơi trong **một** ván: di chuyển, lướt, khiên, né, EXP và lên cấp; `loadFrom` / `saveTo` hồ sơ |
| `PlayerStats.java` | Chỉ số thưởng từ cây kỹ năng (chí mạng, xuyên, nổ, tốc bắn, né, lướt, hồi máu, khiên, hút xu) |
| `Projectile.java` | Viên đạn: bay thẳng, tự hủy khi ra khỏi màn, hỗ trợ xuyên, nổ, đuổi |
| `Weapon.java` | Vũ khí của người chơi hoặc quái/boss; tự bắn theo chu kỳ tính bằng frame |
| `SpecialSkill.java` | Lớp trừu tượng cho chiêu cuối (phím R) có thời gian hồi |
| `ThunderCrow.java` | Chiêu cuối duy nhất: vòng sấm lan rộng, đẩy lùi và gây sát thương quái, xóa đạn quái |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction TB

class GameObject {
    <<abstract>>
    +update() void
    +render(Graphics g) void
    +getBounds() Rectangle
}
class Character {
    <<abstract>>
    -int hp
    +takeDamage(int dmg) boolean
    +heal(int n) void
}
class Player {
    -Weapon weapon
    -PlayerStats stats
    -SpecialSkill specialSkill
    +setMovement(int dx, int dy) void
    +requestDash() boolean
    +useSpecialSkill() boolean
}
class Weapon {
    +shoot(float x, float y) void
    +upgrade() boolean
}
class Projectile
class PlayerStats {
    +from(SkillTree t) PlayerStats
}
class SpecialSkill {
    <<abstract>>
    +tryActivate(Player p) boolean
}
class ThunderCrow

GameObject <|-- Character
GameObject <|-- Weapon
GameObject <|-- Projectile
GameObject <|-- Item
GameObject <|-- Hazard
Character <|-- Player
Character <|-- Enemy
SpecialSkill <|-- ThunderCrow
Player *-- PlayerStats
Player *-- SpecialSkill
Player o-- Weapon
Weapon ..> Projectile : tạo ra
PlayerStats ..> SkillTree : tính từ
```

* `SpecialSkill` **không** kế thừa `GameObject`; `Item`, `Hazard`, `Enemy` nằm ở các thư mục con.
* `Weapon` tạo `Projectile` rồi để vào danh sách chờ; `GameSession` lấy ra bằng `Player.pollProjectiles()` (quái dùng `Enemy.pollProjectiles()`).
* `Weapon.applyModifiers(stats)` áp chỉ số kỹ năng vào vũ khí. `ThunderCrow` chỉ giữ trạng thái vòng sấm; trừ máu và đẩy lùi do `CollisionManager` làm.

## 4. Luồng hoạt động chính

```mermaid
flowchart LR
    A["PlayScreen<br/>setMovement, requestDash,<br/>useSpecialSkill"] --> B["Player.update<br/>đếm bất tử, khiên, hồi lướt"]
    B --> C["move + clampToScreen"]
    C --> D["weapon.followOwner<br/>weapon.update"]
    D --> E["shoot: roll chí mạng,<br/>tạo Projectile"]
    E --> F["GameSession<br/>pollProjectiles"]
```

* **Đầu ván:** `Player.loadFrom(profile)` chép level, EXP, vàng, kỹ năng, tạo vũ khí bằng `Weapon.createPlayerWeapon(loại, cấp)`, tạo `ThunderCrow` nếu đã mở khóa, rồi `refreshStats()`.
* **Nhận sát thương:** mọi nguồn đi qua `Player.takeDamage()` theo thứ tự bất tử/lướt, khiên, né (`dodgeChancePct`), rồi mới trừ máu và bật bất tử ngắn.
* **Cuối ván** (thắng, thua, thoát): `Player.saveTo(profile)`; thua vẫn giữ level, EXP, vàng.

## 5. Cách dùng / mở rộng
* **Vũ khí mới:** thêm `WeaponType`, một dòng `weapons.csv`, sprite; hành vi đạn mới thì thêm `ProjectileBehavior` và xử lý trong `Weapon.fireAtAngle()`.
* **Kiểu bắn mới cho quái/boss:** thêm `FirePattern` và một `case` trong `Weapon.shoot()`.
* **Kỹ năng mới:** thêm `SkillType`, dòng `skills.csv`, trường trong `PlayerStats` và đoạn tính trong `PlayerStats.from()`.
* **Chiêu cuối mới:** viết lớp con `SpecialSkill`, gắn trong `Player.loadFrom()`, thêm xử lý trong `CollisionManager`.

## 6. Lưu ý
* Thời gian tính bằng **frame** (80 FPS), không phải mili-giây; Pause không gọi `update()` nên thời gian hồi đứng yên.
* `Player` khác `PlayerProfile`: `Player` chỉ sống trong một ván, `skillTree` dùng chung đối tượng với hồ sơ.
* Hitbox nhỏ hơn hình vẽ: `Player` theo `playerHitboxRatio`, `Projectile` thu về 0,75 và xoay theo hướng bay.
* Nâng cấp vũ khí có hai loại: `permanentLevel` (mua ở cửa hàng, lưu hồ sơ) và `matchLevel` (nhặt Ngôi Sao, mất khi hết màn, tối đa 5).
* Chỉ số `crit_chance_pct`, `fire_rate_bonus_pct`, `dodge_chance_pct` là mức **mỗi cấp**, được nhân với cấp kỹ năng.
* `ThunderCrow`: hồi 1200 frame (15 giây), boss chỉ chịu 1/4 sát thương; `Weapon.setProjectileSpeed()` là hàm rỗng, chỉ giữ để khớp UML.
* Phụ thuộc: `animation`, `data/`, `profile/`, `type/`.

## Các thư mục con

Mỗi thư mục con có `README.md` riêng.

| Thư mục | Nội dung |
|---|---|
| [`boss/`](boss/README.md) | 5 boss, các giai đoạn và kiểu tấn công cấu hình bằng CSV |
| [`data/`](data/README.md) | Các lớp `Def` và `GameData` nạp số liệu cân bằng từ `res/data/` |
| [`enemy/`](enemy/README.md) | Lớp cha `Enemy`, 5 loại quái thường, `EnemyFactory` |
| [`hazard/`](hazard/README.md) | Vùng nguy hiểm: lá sen, làm chậm, gió, sét, vùng sát thương |
| [`item/`](item/README.md) | Vật phẩm rơi: xu, thóc, sâu đỏ, khiên rơm, ngôi sao |
| [`manager/`](manager/README.md) | `GameSession`, các `*Runner`, va chạm, rơi đồ, thưởng |
| [`profile/`](profile/README.md) | Hồ sơ người chơi: lưu/đọc file, cây kỹ năng, kho vũ khí, tiến trình truyện |
| [`type/`](type/README.md) | 17 enum dùng chung |

Quan hệ tổng quát: `userinterface/` tạo `manager/GameSession`; `GameSession` giữ người chơi, quái, đạn, vật phẩm, hazard; số liệu cân bằng đến từ `data/`, dữ liệu bền vững đến từ `profile/`.
