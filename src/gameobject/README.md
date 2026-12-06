# gameobject — Lõi đối tượng game: lớp cha chung, người chơi, vũ khí, đạn, chiêu cuối

## 1. Mục đích
Thư mục này chứa các lớp nền tảng của mọi thứ xuất hiện trong ván chơi: lớp cha `GameObject`, nhân vật có máu (`Character`), người chơi (`Player`), vũ khí (`Weapon`), đạn (`Projectile`), chỉ số kỹ năng (`PlayerStats`) và chiêu cuối (`SpecialSkill`, `ThunderCrow`).
Tách riêng để quái, boss, vật phẩm, vùng nguy hiểm (các thư mục con) cùng kế thừa một khung chung (`update()`, `render()`, `getBounds()`), còn dữ liệu bền vững (level, vàng, kỹ năng đã học) nằm ở `profile/`. Tài liệu này chỉ mô tả các file nằm trực tiếp trong `src/gameobject/`.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `GameObject.java` | Lớp trừu tượng cha của mọi đối tượng: vị trí `x, y`, kích thước, `speed`, cờ `isAlive`, `animator` | `update()`, `render(Graphics)` (trừu tượng); `getBounds()`, `intersects()`, `destroy()`, `isOutOfScreen()`, `drawSprite()` |
| `Character.java` | Đối tượng có máu, cha chung của `Player` và `Enemy` | `takeDamage(int)`, `heal(int)`, `fullHeal()`, `setMaxHp()`, `onDeath()`, `getHpRatio()` |
| `Player.java` | Người chơi trong MỘT ván: di chuyển, lướt, khiên, né, EXP/lên cấp, giữ vũ khí và chiêu cuối | `loadFrom(PlayerProfile)`, `saveTo(PlayerProfile)`, `update()`, `takeDamage()`, `requestDash()`, `gainExp()`, `learnSkill()`, `refreshStats()`, `useSpecialSkill()`, `pollProjectiles()`, `createAtStart()` |
| `PlayerStats.java` | Gói các chỉ số thưởng từ cây kỹ năng (chí mạng, xuyên, nổ, tốc bắn, né, lướt, hồi máu, khiên, nam châm) | `PlayerStats.from(SkillTree)` |
| `Projectile.java` | Viên đạn: bay thẳng theo hướng chuẩn hóa, tự hủy khi ra khỏi màn, hỗ trợ xuyên, nổ, đuổi | `update()`, `render()`, `getBounds()`, `steerToward()`, `consumePierce()`, `registerHit()`, `hasHit()` |
| `Weapon.java` | Vũ khí của người chơi hoặc của quái/boss; tự bắn theo chu kỳ tính bằng frame | `createPlayerWeapon()`, `createEnemyWeapon()`, `update()`, `shoot()`, `upgrade()`, `followOwner()`, `mountOnEnemy()`, `pollProjectiles()`, `applyModifiers()`, `setFirePattern()` |
| `SpecialSkill.java` | Lớp trừu tượng cho chiêu cuối (phím R) có thời gian hồi | `tryActivate(Player)`, `update()`, `isReady()`, `getReadyRatio()`; trừu tượng: `getName()`, `isActive()`, `onActivate()`, `render()` |
| `ThunderCrow.java` | Chiêu cuối duy nhất: vòng sấm lan rộng, đẩy lùi và gây sát thương quái, xóa đạn quái | hằng `COOLDOWN`, `DURATION`, `MAX_RADIUS`, `DAMAGE`, `BOSS_DAMAGE_RATIO`, `KNOCKBACK`; `getRadius()`, `contains()`, `affects(Enemy)`, `markHit()`, `damageFor(Enemy)` |

## 3. Quan hệ giữa các lớp

```text
GameObject (abstract)
 ├─ Character (abstract, có hp)
 │   ├─ Player
 │   └─ Enemy              (thư mục enemy/, cha của Boss)
 ├─ Projectile
 ├─ Weapon
 ├─ Item                   (thư mục item/)
 └─ Hazard                 (thư mục hazard/)

SpecialSkill (abstract, KHÔNG kế thừa GameObject)
 └─ ThunderCrow
```

- `Player` giữ một `Weapon`, một `PlayerStats`, một `SkillTree` (từ `profile/`) và tối đa một `SpecialSkill`.
- `Weapon` tạo ra `Projectile` rồi để vào danh sách chờ; `GameSession` (thư mục `manager/`) lấy ra bằng `Player.pollProjectiles()` (và `Enemy.pollProjectiles()` cho quái).
- `PlayerStats.from(tree)` đọc cấp kỹ năng từ `SkillTree` và số liệu từ `skills.csv` qua `GameData`; `Weapon.applyModifiers(stats)` áp chỉ số đó vào vũ khí.
- `ThunderCrow` chỉ giữ trạng thái vòng sấm; việc trừ máu, đẩy lùi quái do `CollisionManager` làm (dùng `affects`, `markHit`, `damageFor`, `Enemy.knockback`).
- Va chạm đạn: `CollisionManager` gọi `registerHit`, `consumePierce`; `GameSession` gọi `steerToward` cho đạn đuổi.

## 4. Luồng hoạt động chính (một frame của người chơi)
1. Đầu ván: `GameSession` gọi `Player.loadFrom(profile)` để chép level, EXP, vàng, cây kỹ năng, tạo vũ khí bằng `Weapon.createPlayerWeapon(loại, cấp nâng cấp)`, tạo `ThunderCrow` nếu đã mở khóa, rồi `refreshStats()`.
2. Giao diện (`PlayScreen`) đặt hướng bằng `setMovement(dx, dy)`, gọi `requestDash()` (Shift) hoặc `useSpecialSkill()` (R).
3. `Player.update()`: giảm các bộ đếm (bất tử, khiên, hồi lướt, tốc bắn), gọi `updateSkillShield()`, `updateRegen()`, `specialSkill.update()`.
4. `move()` (đi hoặc lướt, cộng gió đẩy `pushX/pushY`) rồi `clampToScreen()` (chừa chỗ bên phải cho vũ khí).
5. `weapon.followOwner(this)` đặt súng cạnh phải nhân vật, `weapon.update()` trừ thời gian hồi 1 frame và gọi `shoot()` khi hết hồi.
6. `shoot()` gọi `fireAtAngle()` (người chơi luôn bắn lên): tính chí mạng (sát thương x2), đặt hành vi nổ/đuổi/xuyên, rồi thêm `Projectile` vào danh sách chờ.
7. `GameSession` gọi `pollProjectiles()`, đưa đạn vào danh sách chung; mỗi `Projectile.update()` cộng `dir * speed` và `destroy()` khi `isOutOfScreen()`.
8. Khi nhận sát thương, mọi nguồn đi qua `Player.takeDamage()`: bất tử/lướt, khiên, né theo `dodgeChancePct`, rồi mới trừ máu và bật bất tử ngắn.
9. Cuối ván (thắng, thua, thoát): `Player.saveTo(profile)` ghi level, EXP, vàng về hồ sơ (thua vẫn giữ).

## 5. Cách dùng / mở rộng
- Thêm loại vũ khí người chơi: thêm giá trị vào `type/WeaponType.java`, thêm dòng vào `res/data/weapons.csv`, thêm sprite; nếu cần hành vi đạn mới thì thêm vào `type/ProjectileBehavior.java` và xử lý trong `Weapon.fireAtAngle()`.
- Thêm kiểu bắn cho quái/boss: thêm giá trị vào `type/FirePattern.java` và thêm nhánh `case` trong `Weapon.shoot()`.
- Thêm kỹ năng mới: thêm vào `type/SkillType.java` và `skills.csv`, thêm trường trong `PlayerStats` cùng đoạn tính trong `PlayerStats.from()`, rồi dùng chỉ số đó ở `Player` hoặc `Weapon`.
- Thêm chiêu cuối: viết lớp con của `SpecialSkill` (như `ThunderCrow`), gắn vào `Player.loadFrom()`, và thêm xử lý hiệu ứng trong `CollisionManager`.
- Thêm đối tượng mới: kế thừa `GameObject` (hoặc `Character` nếu có máu), viết `update()` và `render()`.

## 6. Lưu ý
- Thời gian trong game tính bằng FRAME (80 FPS theo chú thích trong `Weapon`), không phải mili-giây; Pause thì không gọi `update()` nên thời gian hồi đứng yên.
- `Player` khác `PlayerProfile`: `Player` chỉ sống trong một ván; level, EXP, vàng được chép vào và ghi ngược ra bằng `loadFrom`/`saveTo`. `Player.skillTree` dùng chung đối tượng với hồ sơ.
- `Player.getBounds()` thu nhỏ theo `rules.playerHitboxRatio()`; `Projectile.getBounds()` xoay theo hướng bay và thu về `HITBOX_RATIO = 0.75`.
- Hằng số `ThunderCrow`: `COOLDOWN = 1200`, `DURATION = 50`, `MAX_RADIUS = 700f`, `DAMAGE = 80`, `BOSS_DAMAGE_RATIO = 0.25f`, `KNOCKBACK = 30f`.
- `Player`: `FIRE_BOOST_MULTIPLIER = 0.6f` (Sâu Đỏ), `Y_MIN = 30`. `Weapon`: `MIN_FIRE_RATE_FRAMES = 2f`.
- `PlayerStats`: `crit_chance_pct`, `fire_rate_bonus_pct`, `dodge_chance_pct` là mức MỖI CẤP nên được nhân với cấp kỹ năng; các chỉ số còn lại lấy trực tiếp theo cấp.
- Nâng cấp vũ khí có hai loại: `permanentLevel` (mua ở cửa hàng, lưu trong hồ sơ) và `matchLevel` (nhặt Ngôi Sao, mất khi hết màn, tối đa `maxMatchWeaponLevel()`).
- `Weapon.setProjectileSpeed()` là hàm rỗng, chỉ giữ để khớp sơ đồ UML.
- Phụ thuộc: `animation` (`Animator`, `SpriteCatalog`, `GameConfig`), `data/` (`GameData`, `WeaponDef`, `GameRules`), `profile/` (`PlayerProfile`, `SkillTree`, `WeaponInventory`), `type/`.

## Các thư mục con

Mỗi thư mục con có `README.md` riêng.

| Thư mục | Nội dung | Ghi chú |
|---|---|---|
| `boss/` | 5 boss, các giai đoạn và kiểu tấn công (pattern) cấu hình bằng CSV | kế thừa `enemy/Enemy` |
| `data/` | Các lớp `Def` và `GameData` nạp toàn bộ số liệu cân bằng từ `res/data/` | Singleton, đọc một lần lúc Loading |
| `enemy/` | Lớp cha `Enemy` và 5 loại quái thường, `EnemyFactory` | mỗi loại chỉ khác `move()` |
| `hazard/` | Vùng nguy hiểm: lá sen, làm chậm, gió, sét, vùng sát thương, vạch báo trước | vòng đời TELEGRAPH, ACTIVE, FADING, DONE |
| `item/` | Vật phẩm rơi: xu, thóc, sâu đỏ, khiên rơm, ngôi sao | quyết định rơi nằm ở `manager/DropManager` |
| `manager/` | `GameSession` (thế giới một ván), các `*Runner` theo chế độ, va chạm, rơi đồ, thưởng | bộ não của ván chơi |
| `profile/` | Hồ sơ người chơi: lưu/đọc file, cây kỹ năng, kho vũ khí, tiến trình truyện | dữ liệu sống giữa các ván |
| `type/` | 17 enum dùng chung (loại quái, boss, vật phẩm, độ khó, chế độ...) | tên enum trùng tên trong CSV |

Quan hệ tổng quát: `userinterface/` (màn hình) tạo `manager/GameSession`; `GameSession` giữ người chơi, quái, đạn, vật phẩm, hazard; số liệu cân bằng đến từ `data/` (đọc `res/data/*.csv`); dữ liệu bền vững đến từ `profile/`.
