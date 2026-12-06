# fx — Hiệu ứng hình ảnh ngắn: nổ, tia lửa, chữ bay, rung màn, chớp sáng, chuyển cảnh

## 1. Mục đích

Các hiệu ứng ở đây **chỉ để hiển thị**, không ảnh hưởng luật chơi: vụ nổ, tia lửa khi đạn trúng, chữ bay lên (số sát thương, "LÊN CẤP"), rung màn hình, chớp sáng khi boss đổi giai đoạn, mờ dần khi chuyển giao diện.
Mỗi hiệu ứng sống một thời gian ngắn (đếm bằng frame) rồi tự biến mất; `EffectManager` giữ danh sách hiệu ứng của một ván.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Effect.java` | Lớp cha trừu tượng; đếm frame và biết khi nào xong | `update()`, `render(Graphics2D)`, `isFinished()` |
| `EffectManager.java` | Danh sách hiệu ứng của một ván; xóa hiệu ứng đã xong; tính độ lệch rung màn | `add`, `update`, `render`, `getShakeOffsetX/Y` |
| `ExplosionEffect.java` | Vòng tròn cam nở ra rồi mờ (đạn nổ, trứng nổ) | `ExplosionEffect(cx, cy, radius)` |
| `BurstEffect.java` | Chuỗi nổ liên tiếp trong một vùng (boss bị hạ, người chơi chết) | `BurstEffect(cx, cy, spread, count)` |
| `HitSpark.java` | Tia lửa nhỏ khi đạn trúng quái | `HitSpark(x, y, color)` |
| `FloatingText.java` | Chữ bay lên rồi mờ dần | `FloatingText(text, x, y, color)` |
| `LevelUpBurst.java` | Vòng sáng vàng và tia lấp lánh khi lên cấp | `LevelUpBurst(cx, cy)` |
| `ScreenFlash.java` | Chớp sáng trắng toàn màn hình rồi mờ dần | `ScreenFlash(frames)` |
| `ScreenShake.java` | Rung màn hình: không vẽ gì, chỉ cung cấp độ lệch mỗi frame | `ScreenShake(frames, magnitude)`, `getOffsetX/Y` |
| `FadeTransition.java` | Mờ dần từ đen hoặc tối dần, dùng khi đổi giao diện | `FadeTransition(fadeIn, frames)` |

## 3. Quan hệ giữa các lớp

```
Effect (abstract)
  |-- ExplosionEffect, BurstEffect, HitSpark, FloatingText, LevelUpBurst
  |-- ScreenFlash, ScreenShake
  '-- FadeTransition

GameSession --- giữ ---> EffectManager --- giữ ---> List<Effect>
CollisionManager, GameSession, Boss  ---> getEffects().add(new XxxEffect(...))
```

- Mẫu **Template Method nhẹ**: `Effect` giữ bộ đếm `timer` và `duration`; lớp con chỉ viết `render` (và `update` nếu cần thêm).
- Hiệu ứng được sinh ra ở nhiều nơi: `CollisionManager` (tia lửa, chữ sát thương), `GameSession` (lên cấp, người chơi chết, rung màn), `Boss` thông qua `BossContext.flash/shake`.

## 4. Luồng hoạt động chính

1. Một sự kiện xảy ra (đạn trúng quái, boss đổi giai đoạn, người chơi lên cấp...) và mã gọi `session.getEffects().add(new HitSpark(...))` hoặc tương tự.
2. Mỗi frame `GameSession.update()` gọi `effects.update()`: `EffectManager` gọi `update()` của từng hiệu ứng (tăng `timer`) và **xóa hiệu ứng đã xong** (`isFinished()`).
3. Khi vẽ, `GameSession.renderWorld()` gọi `effects.render(g)` để mỗi hiệu ứng tự vẽ theo tiến độ thời gian (mờ dần, nở ra...).
4. **Rung màn hình:** `ScreenShake` không vẽ gì; `EffectManager.getShakeOffsetX/Y` đọc độ lệch của các `ScreenShake` đang chạy, và nơi vẽ thế giới dịch cả khung theo độ lệch đó.

## 5. Cách dùng / mở rộng

- **Thêm hiệu ứng mới:** viết `XxxEffect extends Effect`, gọi `super(duration)` và cài `render(Graphics2D g)` (dùng tiến độ `timer / duration` để mờ dần hoặc nở ra); rồi `session.getEffects().add(new XxxEffect(...))` ở nơi cần.
- **Chỉnh thời lượng, cường độ:** sửa tham số khi tạo hiệu ứng (ví dụ `ScreenShake(frames, magnitude)`).

## 6. Lưu ý

- Hiệu ứng **không bao giờ** thay đổi trạng thái trò chơi (không trừ máu, không sinh quái); đó là việc của `CollisionManager` và `GameSession`.
- Khi người chơi chết, `GameSession` đóng băng thế giới nhưng **vẫn cho hiệu ứng chạy tiếp** (`effects.update()`), để vụ nổ cuối còn hiển thị.
- `ExplosionEffect` hiện vẽ bằng hình tròn tạm, chưa dùng sprite (theo chú thích trong code).
- `FadeTransition` thuộc nhóm `Effect` nhưng dùng cho giao diện (chuyển màn hình), không nằm trong `EffectManager` của ván.
