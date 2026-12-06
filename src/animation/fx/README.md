# fx — Hiệu ứng hình ảnh ngắn: nổ, tia lửa, chữ bay, rung màn, chớp sáng, chuyển cảnh

## 1. Mục đích

Các hiệu ứng ở đây **chỉ để hiển thị**, không ảnh hưởng luật chơi: vụ nổ, tia lửa khi đạn trúng, chữ bay lên (số sát thương, "LÊN CẤP"), rung màn hình, chớp sáng khi boss đổi giai đoạn, mờ dần khi chuyển giao diện.
Mỗi hiệu ứng sống một thời gian ngắn (đếm bằng frame) rồi tự biến mất; `EffectManager` giữ danh sách hiệu ứng của một ván.

<table>
  <tr>
    <td align="center" width="50%"><img src="../../../docs/images/level-up.png" alt="Lên cấp" /><br><b>LevelUpBurst, FloatingText</b><br>Vòng sáng vàng và chữ "LÊN CẤP"</td>
    <td align="center" width="50%"><img src="../../../docs/images/boss-burst.png" alt="Hạ boss" /><br><b>BurstEffect, ExplosionEffect</b><br>Chuỗi nổ khi hạ boss, chữ bay nhận EXP</td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="../../../docs/images/qua-sam.png" alt="Quạ Sấm" /><br><b>Vòng sấm</b><br>Chiêu cuối Quạ Sấm nở rộng</td>
    <td align="center" width="50%"><img src="../../../docs/images/boss-warning.png" alt="Cảnh báo" /><br><b>ScreenShake, ScreenFlash</b><br>Rung và chớp sáng khi boss xuất hiện hoặc đổi giai đoạn</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Effect.java` | Lớp cha trừu tượng: đếm frame, biết khi nào xong (`isFinished()`) |
| `EffectManager.java` | Danh sách hiệu ứng của một ván; xóa hiệu ứng đã xong; tính độ lệch rung màn |
| `ExplosionEffect.java`, `BurstEffect.java` | Vòng tròn cam nở ra rồi mờ (đạn nổ, trứng nổ); chuỗi nổ liên tiếp (boss bị hạ, người chơi chết) |
| `HitSpark.java`, `FloatingText.java`, `LevelUpBurst.java` | Tia lửa khi đạn trúng; chữ bay lên rồi mờ; vòng sáng vàng khi lên cấp |
| `ScreenShake.java`, `ScreenFlash.java` | Rung màn hình (không vẽ gì, chỉ cung cấp độ lệch); chớp sáng trắng toàn màn hình |
| `FadeTransition.java` | Mờ dần khi đổi giao diện (không nằm trong `EffectManager` của ván) |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction TB

class Effect {
    <<abstract>>
    #int timer
    #int duration
    +update() void
    +render(Graphics2D g) void
    +isFinished() boolean
}
class EffectManager {
    +add(Effect e) void
    +update() void
    +render(Graphics2D g) void
    +getShakeOffsetX() int
    +getShakeOffsetY() int
}

Effect <|-- ExplosionEffect
Effect <|-- BurstEffect
Effect <|-- HitSpark
Effect <|-- FloatingText
Effect <|-- LevelUpBurst
Effect <|-- ScreenFlash
Effect <|-- ScreenShake
Effect <|-- FadeTransition
EffectManager o-- Effect
GameSession *-- EffectManager
CollisionManager ..> EffectManager : tia lửa, chữ sát thương
Boss ..> EffectManager : flash, shake qua BossContext
```

Mẫu **Template Method nhẹ**: `Effect` giữ `timer` và `duration`; lớp con chỉ viết `render` (và `update` nếu cần). Hiệu ứng được sinh ở `CollisionManager` (tia lửa, chữ sát thương), `GameSession` (lên cấp, người chơi chết, rung màn) và `Boss` (qua `BossContext.flash/shake`).

## 4. Luồng hoạt động chính

```mermaid
flowchart LR
    A["Sự kiện xảy ra<br/>đạn trúng, lên cấp,<br/>boss đổi giai đoạn"] --> B["session.getEffects()<br/>.add(new XxxEffect)"]
    B --> C["Mỗi frame<br/>effects.update<br/>tăng timer"]
    C --> D{"isFinished?"}
    D -->|"Có"| E["EffectManager xóa"]
    D -->|"Không"| F["renderWorld<br/>effects.render"]
```

**Rung màn hình:** `ScreenShake` không vẽ gì; `EffectManager.getShakeOffsetX/Y` đọc độ lệch của các `ScreenShake` đang chạy và nơi vẽ thế giới dịch cả khung theo độ lệch đó.

## 5. Cách dùng / mở rộng
* **Hiệu ứng mới:** viết `XxxEffect extends Effect`, gọi `super(duration)`, cài `render(Graphics2D g)` (dùng `timer / duration` để mờ dần hoặc nở ra), rồi `session.getEffects().add(new XxxEffect(...))`.
* **Chỉnh thời lượng, cường độ:** sửa tham số khi tạo, ví dụ `ScreenShake(frames, magnitude)`.

## 6. Lưu ý
* Hiệu ứng **không bao giờ** đổi trạng thái trò chơi (không trừ máu, không sinh quái); đó là việc của `CollisionManager` và `GameSession`.
* Khi người chơi chết, `GameSession` đóng băng thế giới nhưng **vẫn cho hiệu ứng chạy tiếp** để vụ nổ cuối còn hiển thị.
* `ExplosionEffect` hiện vẽ bằng hình tròn tạm, chưa dùng sprite (theo chú thích trong code).
