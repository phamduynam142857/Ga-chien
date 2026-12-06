# hazard — Vùng nguy hiểm trên sân: lá sen, làm chậm, gió, sét, vùng sát thương, vạch báo trước

## 1. Mục đích

"Hazard" là các **vùng trên sân tác động lên người chơi** mà không phải quái hay đạn: lá sen chặn đạn, vùng nước làm chậm, dải gió đẩy, cột sét, vùng sát thương, và vạch đỏ báo trước pha lướt của boss.
Mỗi hazard có **vòng đời cố định** (báo trước, tác dụng, mờ dần, xong) để người chơi luôn có thời gian nhận biết và né. Hazard do **boss** (qua `AttackPattern`) và **hiệu ứng riêng của màn** (qua `StageEffectSpawner`) sinh ra.

<table>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/boss2-vit-dau-dan.png" alt="Lá sen" /><br><b>LotusLeaf</b><br>Lá sen chặn đạn (boss màn 2)</td>
    <td align="center" width="33%"><img src="../../../docs/images/stage2-ao-sen.png" alt="Vùng làm chậm" /><br><b>SlowZone</b><br>Vòng nước làm chậm (màn 2)</td>
    <td align="center" width="33%"><img src="../../../docs/images/stage4-bao-sam.png" alt="Sét" /><br><b>LightningStrike</b><br>Vệt báo trước rồi sét (màn 4)</td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/boss4-tuong-ung-sam.png" alt="Gió và sét" /><br><b>WindZone, WarningLine</b><br>Cột báo trước của Tướng Ưng Sấm</td>
    <td align="center" width="33%"><img src="../../../docs/images/boss5-thien-ung.png" alt="Vùng sát thương" /><br><b>DamageZone</b><br>Ô sát thương của Thiên Ưng</td>
    <td></td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Hazard.java` | Lớp cha trừu tượng; định nghĩa vòng đời; `update()`, `render()` là `final` |
| `LotusLeaf.java` | Lá sen chặn đạn người chơi lúc `ACTIVE` (đạn quái bay xuyên); bản lớn và nhỏ |
| `SlowZone.java` | Vùng làm chậm tốc độ người chơi (màn 2, Ao Sen) |
| `WindZone.java` | Dải gió ngang hoặc dọc đẩy người chơi (Tướng Ưng Sấm, màn 4) |
| `LightningStrike.java` | Cột sét dọc từ trên xuống, gây sát thương một lần |
| `DamageZone.java` | Vùng sát thương của Thiên Ưng, trừ máu đều (mỗi 20 frame) khi đứng trong vùng |
| `WarningLine.java` | Vạch đỏ báo trước pha lướt của boss; không gây hại |

Enum liên quan ở `type/`: `HazardState` (4 trạng thái) và `HazardEffect` (`NONE`, `BLOCK_BULLETS`, `SLOW`, `PUSH`, `DAMAGE`).

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction TB

class GameObject {
    <<abstract>>
}
class Hazard {
    <<abstract>>
    -HazardState state
    -HazardEffect effect
    +update() void
    #drawTelegraph(Graphics2D g, float progress) void
    #drawActive(Graphics2D g, float alpha) void
    +applyTo(Player p) int
    +blocksBullets() boolean
    +isOverlay() boolean
}

GameObject <|-- Hazard
Hazard <|-- LotusLeaf
Hazard <|-- SlowZone
Hazard <|-- WindZone
Hazard <|-- LightningStrike
Hazard <|-- DamageZone
Hazard <|-- WarningLine
AttackPattern ..> Hazard : boss sinh ra
StageEffectSpawner ..> Hazard : hiệu ứng của màn
CollisionManager ..> Hazard : bulletsVsBlockers, hazardsVsPlayer
```

Hazard được sinh bằng `GameSession.spawnHazard(h)`, cập nhật mỗi frame trong `GameSession.update()`, tác động qua `CollisionManager`, và vẽ trong `GameSession.renderWorld()`.

## 4. Luồng hoạt động chính

Vòng đời (Template Method trong `Hazard.update()`):

```mermaid
stateDiagram-v2
    [*] --> TELEGRAPH
    TELEGRAPH --> ACTIVE : hết telegraphFrames
    ACTIVE --> FADING : hết activeFrames
    FADING --> DONE : 15 frame
    DONE --> [*] : GameSession xóa khỏi ván
```

* **Chỉ `ACTIVE` mới có tác dụng;** `TELEGRAPH` (báo trước) và `FADING` hoàn toàn vô hại. Nếu `telegraphFrames = 0` thì vào thẳng `ACTIVE`.
* **Va chạm mỗi frame:** `bulletsVsBlockers` (hazard có `blocksBullets()` hủy đạn người chơi) rồi `hazardsVsPlayer` (đặt lại hệ số tốc độ về 1, với hazard `ACTIVE` chạm người chơi thì gọi `applyTo(player)`; trả sát thương lớn hơn 0 thì `damagePlayer`).
* **Vẽ:** theo trạng thái (`drawTelegraph` hoặc `drawActive`). Hazard `isOverlay()` (sét, vạch báo trước) vẽ sau người chơi và quái, còn lại vẽ ở dưới.

## 5. Cách dùng / mở rộng
* **Thêm hazard mới:** viết `XxxZone extends Hazard` gọi `super(x, y, w, h, HazardEffect.XXX, telegraphFrames, activeFrames)`, cài `drawTelegraph` và `drawActive`, ghi đè `applyTo` / `blocksBullets` / `isOverlay` nếu cần, rồi sinh bằng `ctx.spawnHazard(...)` trong một `AttackPattern` (hazard của boss) hoặc trong `StageEffectSpawner` (thêm dòng vào `stage_effects.csv`).
* **Chỉnh thời gian, độ mạnh:** sửa `stage_effects.csv` (hazard của màn) hoặc `boss_phases.csv` (hazard của boss).

## 6. Lưu ý
* Hệ số tốc độ người chơi được đặt lại về 1 **mỗi frame**; `SlowZone` đặt lại mỗi frame người chơi còn trong vùng, nên rời vùng là hết chậm ngay.
* Giới hạn số lượng: pattern tự kiểm tra số hazard cùng loại còn sống (lá sen theo `lotus_max`, vùng sát thương theo mật độ, gió một dải cùng lúc); `StageEffectSpawner` tôn trọng `max_concurrent`.
* Hazard của màn chỉ sinh khi đánh quái thường: `StoryRunner` bật ở `WAVE_ACTIVE`, còn `BossRunner` và `EndlessRunner` tắt hẳn.
