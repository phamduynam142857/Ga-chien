# hazard — Vùng nguy hiểm trên sân: lá sen, làm chậm, gió, sét, vùng sát thương, vạch báo trước

## 1. Mục đích

"Hazard" là các **vùng trên sân chơi tác động lên người chơi** mà không phải quái hay đạn: lá sen chặn đạn, vùng nước làm chậm, dải gió đẩy, cột sét, vùng sát thương, và vạch đỏ báo trước pha lướt của boss.
Mỗi hazard đều có **vòng đời cố định** (báo trước, tác dụng, mờ dần, xong) để người chơi luôn có thời gian nhận biết và né.
Hazard do **boss** (qua `AttackPattern`) và **hiệu ứng riêng của màn** (qua `StageEffectSpawner`) sinh ra.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Hazard.java` | Lớp cha trừu tượng; định nghĩa vòng đời và các điểm mở rộng | `update()` (final), `render()` (final), `applyTo(Player)`, `blocksBullets()`, `isOverlay()` |
| `LotusLeaf.java` | Lá sen: chặn đạn người chơi lúc ACTIVE, đạn quái bay xuyên; có bản lớn và nhỏ | `BIG_W`, `SMALL_W`, `blocksBullets()` |
| `SlowZone.java` | Vùng làm chậm tốc độ người chơi (màn 2, Ao Sen) | `applyTo(Player)` |
| `WindZone.java` | Dải gió ngang hoặc dọc đẩy người chơi (Tướng Ưng Sấm, màn 4) | `BAND = 140`, `applyTo(Player)` |
| `LightningStrike.java` | Cột sét dọc từ trên xuống, gây sát thương một lần | `WIDTH = 40`, `applyTo(Player)` |
| `DamageZone.java` | Vùng sát thương của Thiên Ưng, trừ máu đều khi đứng trong vùng | `SIZE = 110`, `TICK_FRAMES = 20`, `applyTo(Player)` |
| `WarningLine.java` | Vạch đỏ báo trước pha lướt của boss; không gây hại | chỉ vẽ |

Các enum liên quan nằm ở `gameobject/type/`: `HazardState` (4 trạng thái) và `HazardEffect` (`NONE`, `BLOCK_BULLETS`, `SLOW`, `PUSH`, `DAMAGE`).

## 3. Quan hệ giữa các lớp

```
GameObject -> Hazard -> LotusLeaf / SlowZone / WindZone / LightningStrike / DamageZone / WarningLine

Sinh ra:   boss/*Pattern (LotusPattern, WindZonePattern, LightningColumnPattern, DashPattern, DamageZonesPattern)
           manager/StageEffectSpawner (SlowZone, LightningStrike, WindZone theo stage_effects.csv)
              --> GameSession.spawnHazard(h)  (danh sách hazards)
Cập nhật:  GameSession.update() gọi h.update() mỗi frame
Tác động:  CollisionManager (bulletsVsBlockers, hazardsVsPlayer)
Vẽ:        GameSession.renderWorld()
```

## 4. Luồng hoạt động chính

**Vòng đời của một hazard** (`Hazard.update()`, mỗi frame, Template Method):
1. `TELEGRAPH` (báo trước, chưa gây hại): chạy `onTelegraphTick()`, hết `telegraphFrames` thì sang `ACTIVE`. Nếu `telegraphFrames = 0` thì vào thẳng `ACTIVE`.
2. `ACTIVE` (đang tác dụng): chạy `onActiveTick()`, hết `activeFrames` thì sang `FADING`. Vừa vào `ACTIVE` thì gọi `onActivated()`.
3. `FADING` (mờ dần `FADE_FRAMES = 15` frame): đã hết tác dụng.
4. `DONE`: `destroy()`; `GameSession` xóa khỏi danh sách.

**Tác động lên người chơi** (mỗi frame, trong `CollisionManager`):
1. `bulletsVsBlockers`: mọi hazard có `blocksBullets()` đúng (lá sen đang `ACTIVE`) hủy đạn người chơi chạm vào nó.
2. `hazardsVsPlayer`: đặt lại hệ số tốc độ người chơi về 1; với mỗi hazard đang `ACTIVE` và chạm hitbox người chơi, gọi `h.applyTo(player)`. Làm chậm và đẩy tự áp lên `Player` bên trong `applyTo`; nếu hàm trả sát thương lớn hơn 0 thì `damagePlayer`.

**Vẽ:** `render()` chọn hàm vẽ theo trạng thái: `drawTelegraph(g, progress)` khi báo trước, `drawActive(g, alpha)` khi tác dụng hoặc mờ dần. Hazard `isOverlay()` đúng (sét, vạch báo trước) vẽ sau người chơi và quái, còn lại vẽ ở dưới.

## 5. Cách dùng / mở rộng

- **Thêm hazard mới:**
  1. Viết `XxxZone extends Hazard`, gọi `super(x, y, w, h, HazardEffect.XXX, telegraphFrames, activeFrames)`.
  2. Cài `drawTelegraph` và `drawActive` (bắt buộc).
  3. Ghi đè `applyTo(Player)` nếu gây tác dụng (trả sát thương, hoặc tự đẩy, làm chậm người chơi), `blocksBullets()` nếu chặn đạn, `isOverlay()` nếu cần vẽ trên cùng.
  4. Sinh nó bằng `ctx.spawnHazard(...)` trong một `AttackPattern` (hazard của boss) hoặc trong `StageEffectSpawner` (hazard của màn, thêm dòng vào `stage_effects.csv`).
- Chỉnh thời gian báo trước, thời gian tồn tại, độ mạnh: sửa `stage_effects.csv` (hazard của màn) hoặc `boss_phases.csv` (hazard của boss).

## 6. Lưu ý

- **Thứ tự quan trọng:** hazard chỉ tác dụng ở trạng thái `ACTIVE`; lúc `TELEGRAPH` và `FADING` hoàn toàn vô hại.
- **Hệ số tốc độ người chơi được đặt lại về 1 mỗi frame** ở đầu `hazardsVsPlayer`; `SlowZone.applyTo` đặt lại hệ số làm chậm mỗi frame người chơi còn đứng trong vùng, nên rời vùng là hết chậm ngay.
- **Giới hạn số lượng:** các pattern tự kiểm tra số hazard cùng loại còn sống (ví dụ lá sen tối đa theo `lotus_max`, vùng sát thương theo mật độ, gió chỉ một dải cùng lúc); `StageEffectSpawner` tôn trọng cột `max_concurrent`.
- **Hazard của màn chỉ sinh khi đánh quái thường**: `StoryRunner` chỉ bật hiệu ứng màn ở trạng thái `WAVE_ACTIVE` (`setStageEffectsActive`); `BossRunner` và `EndlessRunner` tắt hẳn.
- `WarningLine` có `HazardEffect.NONE`: chỉ để báo hiệu.
