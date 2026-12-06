# item — Vật phẩm rơi từ quái: xu, thóc, sâu đỏ, khiên rơm, ngôi sao

## 1. Mục đích

Thư mục này chứa các **vật phẩm** rơi xuống khi quái chết hoặc khi hạ boss, và người chơi nhặt để nhận lợi ích. Có 5 loại: xu vàng, hạt thóc, sâu đỏ, khiên rơm, ngôi sao.
Mỗi loại chỉ cần viết **hiệu ứng riêng** (`applyEffect`); việc rơi, di chuyển, hút về người chơi và nhặt đã nằm sẵn ở lớp cha `Item`.
Kích thước, tốc độ rơi, giá trị lấy từ `res/data/items.csv`.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Item.java` | Lớp cha trừu tượng: rơi, hút về người chơi, nhặt | `update()`, `checkPlayerCollision()`, `collect()`, `attractTo()`, `applyEffect()` (lớp con viết) |
| `Coin.java` | Xu vàng: cộng vàng = giá trị x hệ số thưởng, ít nhất 1 | `applyEffect` gọi `player.addGold` |
| `Paddy.java` | Hạt thóc: hồi máu | `applyEffect` gọi `player.heal(value)` |
| `RedWorm.java` | Sâu đỏ: tăng tốc bắn trong `value` frame | `applyEffect` gọi `player.boostFireRate(value)` |
| `StrawShield.java` | Khiên rơm: chặn mọi sát thương trong `value` frame | `applyEffect` gọi `player.activateShield(value)` |
| `Star.java` | Ngôi sao: +1 cấp vũ khí trong màn (tối đa 5); khi đã tối đa thì quy đổi thành EXP hoặc xu | `applyEffect` gọi `player.upgradeWeapon()` |
| `ItemFactory.java` | Nhà máy tạo vật phẩm theo `ItemType` | `create`, `createMany` |

`ItemType` (5 giá trị: `COIN`, `PADDY`, `RED_WORM`, `STRAW_SHIELD`, `STAR`) nằm ở `gameobject/type/`.

## 3. Quan hệ giữa các lớp

```
GameObject -> Item -> Coin / Paddy / RedWorm / StrawShield / Star

ItemFactory.create(type, x, y) --> new Xxx(x, y)
Item  ---đọc chỉ số--->  GameData.get().item(type)  (ItemDef, từ items.csv)

Quyết định rơi:   manager/DropManager (rollEnemyDrops, rollBossRewards) --> ItemFactory
Nhặt và hút:      manager/CollisionManager.itemsVsPlayer
```

Việc **quyết định rơi gì, bao nhiêu, khi nào** nằm ở `manager/DropManager`, không nằm ở thư mục này. Bảng xác suất ở `res/data/enemy_drops.csv` (cốt truyện, đấu boss) và `endless_drops.csv` (Vô tận).

## 4. Luồng hoạt động chính

1. **Rơi:** quái chết thì `GameSession.onEnemyKilled` gọi `DropManager.rollEnemyDrops(...)`; hàm này dùng `ItemFactory` tạo vật phẩm rồi `GameSession` thêm vào danh sách `items`. Hạ boss thì `rollBossRewards`.
2. **Mỗi frame** `Item.update()`: nếu đang bị hút thì bay về người chơi với tốc độ `MAGNET_SPEED = 9`, nếu không thì rơi thẳng xuống theo `speed`. Rơi quá đáy hoặc xa hai bên thì `destroy()`.
3. **Hút:** `CollisionManager.itemsVsPlayer` hút vật phẩm vào trong bán kính nam châm của người chơi (`getMagnetRadius`, kỹ năng Hút Xu) bằng `attractTo`; sau khi hạ boss ở Cốt truyện và Đấu Boss, `StageRunner` hút toàn bộ xu.
4. **Nhặt:** khi hitbox vật phẩm chạm thân người chơi (`checkPlayerCollision`, dùng toàn bộ khung hình của người chơi nên dễ nhặt hơn vùng trúng đạn), `collect(player)` đánh dấu đã nhặt, gọi `applyEffect(player)` đúng một lần rồi `destroy()`. `CollisionManager` phát `ITEM_COLLECTED` và hiện chữ bay.

## 5. Cách dùng / mở rộng

- **Chỉnh giá trị, kích thước, tốc độ rơi:** sửa `res/data/items.csv`. Chỉnh xác suất rơi: sửa `enemy_drops.csv` hoặc `endless_drops.csv`.
- **Thêm loại vật phẩm mới:**
  1. Thêm hằng số vào `type/ItemType`.
  2. Thêm dòng trong `items.csv` (và sprite trong `animations.csv`).
  3. Viết `XxxItem extends Item` với `applyEffect(Player)`.
  4. Thêm `case` trong `ItemFactory.create`.
  5. Cho nó rơi bằng cách thêm dòng trong `enemy_drops.csv`.

## 6. Lưu ý

- Hiệu ứng được cài bằng **đa hình**: `collect` gọi `applyEffect` của lớp con, nên `Item` không cần biết loại cụ thể.
- `value` có ý nghĩa khác nhau theo loại: số xu (Coin), lượng máu hồi (Paddy), **số frame** hiệu ứng (RedWorm, StrawShield). Ví dụ khiên rơm 300 frame, khoảng 3,75 giây ở 80 FPS.
- `Coin` và `Star` nhân với `player.getRewardMultiplier()` (độ khó, chơi lại, chu kỳ Vô tận).
- Nhặt thêm sâu đỏ khi đang có hiệu ứng chỉ làm mới thời gian (theo ghi chú trong `items.csv`).
- Khiên rơm bị `DropManager` giới hạn số lượng mỗi wave (`max_shield_per_wave`).
