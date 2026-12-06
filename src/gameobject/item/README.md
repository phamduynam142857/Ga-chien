# item — Vật phẩm rơi từ quái: xu, thóc, sâu đỏ, khiên rơm, ngôi sao

## 1. Mục đích

Thư mục chứa các **vật phẩm** rơi xuống khi quái chết hoặc khi hạ boss để người chơi nhặt: xu vàng, hạt thóc, sâu đỏ, khiên rơm, ngôi sao.
Mỗi loại chỉ cần viết **hiệu ứng riêng** (`applyEffect`); việc rơi, hút về người chơi và nhặt đã có sẵn ở lớp cha `Item`. Kích thước, tốc độ rơi, giá trị lấy từ `res/data/items.csv`.

<table>
  <tr>
    <th align="center">Xu Vàng</th><th align="center">Hạt Thóc</th><th align="center">Sâu Đỏ</th><th align="center">Khiên Rơm</th><th align="center">Ngôi Sao</th>
  </tr>
  <tr>
    <td align="center"><img src="https://github.com/user-attachments/assets/e003ced7-3cd4-4b44-ab83-3856c3499427" width="56" alt="Xu" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/b0ec1327-6e53-4400-a306-c36d62496375" width="56" alt="Hạt thóc" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/fb6014a0-0d39-4038-aacb-08361cbde2ca" width="56" alt="Sâu đỏ" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/20ba80cc-36a1-4d39-9042-55af92ac8f77" width="56" alt="Khiên rơm" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/2a252025-231e-42f9-980d-85611ea3e118" width="56" alt="Ngôi sao" /></td>
  </tr>
  <tr>
    <td align="center">+10 xu</td><td align="center">Hồi 20 máu</td><td align="center">Tốc bắn ×0,6<br>400 frame</td><td align="center">Chặn sát thương<br>300 frame</td><td align="center">+1 cấp vũ khí<br>trong màn</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Item.java` | Lớp cha trừu tượng: rơi, hút về người chơi, nhặt; lớp con chỉ viết `applyEffect()` |
| `Coin.java` | Cộng vàng = giá trị × hệ số thưởng, ít nhất 1 |
| `Paddy.java` | Hồi máu (`player.heal`) |
| `RedWorm.java` | Tăng tốc bắn trong `value` frame (`boostFireRate`) |
| `StrawShield.java` | Chặn mọi sát thương trong `value` frame (`activateShield`) |
| `Star.java` | +1 cấp vũ khí trong màn (tối đa 5); khi đã tối đa thì quy đổi thành EXP hoặc xu |
| `ItemFactory.java` | Tạo vật phẩm theo `ItemType`: `create`, `createMany` |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction LR

class GameObject {
    <<abstract>>
}
class Item {
    <<abstract>>
    #ItemType type
    #int value
    +update() void
    +collect(Player p) void
    +attractTo(GameObject target) void
    +applyEffect(Player p) void
}
class ItemFactory {
    +create(ItemType t, float x, float y) Item
    +createMany(ItemType t, float cx, float cy, int n, float spread) List
}
class DropManager

GameObject <|-- Item
Item <|-- Coin
Item <|-- Paddy
Item <|-- RedWorm
Item <|-- StrawShield
Item <|-- Star
ItemFactory ..> Item : tạo
DropManager ..> ItemFactory : quyết định rơi gì
Item ..> ItemDef : đọc chỉ số từ items.csv
```

Việc **quyết định rơi gì, bao nhiêu, khi nào** nằm ở `manager/DropManager`, không nằm ở đây. Bảng xác suất ở `enemy_drops.csv` (Cốt truyện, Đấu Boss) và `endless_drops.csv` (Vô Tận).

## 4. Luồng hoạt động chính

```mermaid
flowchart LR
    A["Quái chết hoặc hạ boss<br/>DropManager.rollEnemyDrops<br/>rollBossRewards"] --> B["ItemFactory tạo Item<br/>GameSession thêm vào items"]
    B --> C["Item.update<br/>rơi thẳng xuống"]
    C -->|"trong bán kính Hút Xu<br/>hoặc sau khi hạ boss"| D["attractTo<br/>bay về người chơi"]
    C --> E["Chạm người chơi<br/>collect"]
    D --> E
    E --> F["applyEffect đúng một lần<br/>destroy, phát ITEM_COLLECTED"]
```

Rơi quá đáy hoặc xa hai bên thì `destroy()`. Vật phẩm nhặt bằng toàn bộ khung hình người chơi nên dễ nhặt hơn vùng trúng đạn.

## 5. Cách dùng / mở rộng
* **Chỉnh giá trị, kích thước, tốc độ rơi:** sửa `items.csv`; **xác suất rơi:** `enemy_drops.csv`, `endless_drops.csv`.
* **Thêm vật phẩm mới:** thêm `ItemType` và dòng `items.csv` (và sprite trong `animations.csv`), viết `XxxItem extends Item` với `applyEffect`, thêm `case` trong `ItemFactory.create`, rồi thêm dòng trong `enemy_drops.csv` để nó rơi.

## 6. Lưu ý
* `value` mang nghĩa khác nhau theo loại: số xu (Coin), lượng máu (Paddy), **số frame** (RedWorm, StrawShield; khiên 300 frame khoảng 3,75 giây ở 80 FPS).
* `Coin` và `Star` nhân với `player.getRewardMultiplier()` (độ khó, chơi lại, chu kỳ Vô Tận).
* Nhặt thêm Sâu Đỏ khi đang có hiệu ứng chỉ làm mới thời gian; `DropManager` giới hạn Khiên Rơm theo `max_shield_per_wave`.
