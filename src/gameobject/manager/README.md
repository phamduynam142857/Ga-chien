# manager — Điều phối một ván chơi: thế giới, va chạm, sinh quái, rơi đồ, thưởng

## 1. Mục đích

Thư mục là "bộ não" của một ván chơi. Nó giữ **thế giới của ván** (người chơi, quái, đạn, vật phẩm, hazard, hiệu ứng) trong `GameSession`, quyết định **khi nào sinh quái và ra boss** (các `*Runner`), xử lý **va chạm** (`CollisionManager`), **rơi đồ** (`DropManager`), **thưởng và chốt kết quả** (`RewardSystem`, `StageResult`), cùng dịch vụ phụ như cửa hàng (`ShopService`).
Giao diện (`userinterface/`) chỉ gọi các lớp này, không tự tính luật chơi.

<table>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/stage2-ao-sen.png" alt="WAVE_ACTIVE" /><br><b>WAVE_ACTIVE</b><br>WaveSpawner sinh quái theo đội hình</td>
    <td align="center" width="33%"><img src="../../../docs/images/boss-warning.png" alt="BOSS_WARNING" /><br><b>BOSS_WARNING</b><br>3 giây cảnh báo trước boss</td>
    <td align="center" width="33%"><img src="../../../docs/images/result.png" alt="StageResult" /><br><b>StageResult</b><br>Kết quả ván, RewardSystem chốt vào hồ sơ</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `GameSession.java` | "Thế giới" một ván; cài đặt `BossContext`; `update()` mỗi frame, `renderWorld()` |
| `SessionConfig.java` | Cấu hình ván: chế độ, màn hoặc boss, độ khó, hồ sơ |
| `StageRunner.java` | Lớp cha điều phối ván theo máy trạng thái `RunnerState`; `update()` là `final` |
| `StoryRunner.java`, `BossRunner.java`, `EndlessRunner.java` | Ba chế độ: 5 màn Cốt truyện (3 wave rồi boss); Đấu Boss (một boss đầy đủ); Vô Tận (15 wave lặp, không thắng) |
| `RunnerState.java` | `INTRO`, `WAVE_ACTIVE`, `WAVE_BREAK`, `BOSS_WARNING`, `BOSS_FIGHT`, `BOSS_DEFEATED`, `COMPLETE`, `FAILED` |
| `WaveSpawner.java`, `FormationFactory.java` | Đổi chuỗi như `4V+4Q` thành các lần sinh quái; vị trí và độ trễ theo đội hình |
| `BossEncounter.java` | Nhóm thành viên một trận boss (boss chính, captain tách đôi, chuỗi quái nhỏ) |
| `CollisionManager.java` | Mọi va chạm mỗi frame theo thứ tự cố định: `checkAll(session)` |
| `DropManager.java`, `DropContext.java` | Quyết định vật phẩm rơi khi quái chết hoặc hạ boss |
| `RewardSystem.java`, `StageResult.java` | Hệ số thưởng, chốt kết quả vào hồ sơ; kết quả một ván |
| `StageEffectSpawner.java` | Hiệu ứng riêng của màn (làm chậm, sét, gió) khi đánh quái thường |
| `ShopService.java` | Mua, nâng cấp, chọn vũ khí, học kỹ năng lên hồ sơ |
| `EventBus.java`, `GameEvent.java`, `GameEventListener.java` | Kênh sự kiện của ván (Observer) |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction TB

class SessionConfig {
    +GameMode mode
    +int stageId
    +BossType bossType
    +Difficulty difficulty
}
class GameSession {
    -Player player
    -List~Enemy~ enemies
    -List~Item~ items
    -List~Hazard~ hazards
    -StageRunner runner
    +update() void
    +renderWorld(Graphics2D g) void
    +buildResult() StageResult
}
class StageRunner {
    <<abstract>>
    #RunnerState state
    +update() void
    #onUpdate() void
    +isWon() boolean
}
class WaveSpawner
class BossEncounter
class CollisionManager {
    +checkAll(GameSession s) void
}
class DropManager
class EventBus
class RewardSystem {
    +settle(StageResult r, PlayerProfile p) void
}

GameSession --> SessionConfig
GameSession *-- StageRunner
GameSession *-- CollisionManager
GameSession *-- DropManager
GameSession *-- BossEncounter
GameSession *-- EventBus
GameSession ..|> BossContext
StageRunner <|-- StoryRunner
StageRunner <|-- BossRunner
StageRunner <|-- EndlessRunner
StageRunner *-- WaveSpawner
RewardSystem ..> PlayerProfile : ghi kết quả
```

* Mỗi chế độ là một lớp con của `StageRunner` (**Strategy**); `StageRunner.update()` là **Template Method**: kiểm tra người chơi chết, tăng bộ đếm, gọi `onUpdate()` của lớp con.
* `GameSession` cài đặt `BossContext` (khai báo ở `boss/`): boss và pattern chỉ làm việc với thế giới qua giao diện này.
* Sự kiện qua `EventBus` (**Observer**): `CollisionManager` chỉ phát `ENEMY_KILLED`; `GameSession.onEnemyKilled` mới cộng EXP, điểm và gọi `DropManager`.

## 4. Luồng hoạt động chính

**Vòng đời một ván** (`RunnerState`): Cốt truyện và Đấu Boss kết thúc ở `COMPLETE`; Vô Tận lặp wave và chỉ kết thúc khi người chơi chết.

```mermaid
stateDiagram-v2
    [*] --> INTRO
    INTRO --> WAVE_ACTIVE : tên wave 1,5 giây
    WAVE_ACTIVE --> WAVE_BREAK : hết quái của wave
    WAVE_BREAK --> WAVE_ACTIVE : còn wave thường
    WAVE_BREAK --> BOSS_WARNING : đến wave boss
    BOSS_WARNING --> BOSS_FIGHT : sau 3 giây
    BOSS_FIGHT --> BOSS_DEFEATED : BossEncounter.isCleared
    BOSS_DEFEATED --> COMPLETE : Cốt truyện, Đấu Boss
    BOSS_DEFEATED --> WAVE_BREAK : Vô Tận
    WAVE_ACTIVE --> FAILED : người chơi chết
    BOSS_FIGHT --> FAILED : người chơi chết
```

**Một frame của `GameSession.update()`:** người chơi chết thì đóng băng thế giới (chỉ hiệu ứng chạy); không thì `player.update()` và gom đạn, `runner.update()` và `effectSpawner`, cập nhật quái (dùng chỉ số vì boss có thể sinh quái giữa vòng lặp), đạn, vật phẩm, hazard, rồi `collision.checkAll`, `encounter.update`, xử lý lên cấp, hiệu ứng, `cleanup()`.

**`CollisionManager.checkAll` chạy 7 bước theo thứ tự cố định:**

```mermaid
flowchart LR
    A["1. bulletsVsBlockers<br/>lá sen hủy đạn"] --> B["2. playerProjectilesVsEnemies<br/>trúng, nổ, xuyên"]
    B --> C["3. enemyProjectilesVsPlayer"]
    C --> D["4. enemiesVsPlayer<br/>có hồi va chạm"]
    D --> E["5. itemsVsPlayer<br/>hút và nhặt"]
    E --> F["6. hazardsVsPlayer"]
    F --> G["7. thunderCrow<br/>Quạ Sấm"]
```

`hitEnemy` gọi `takeDamage`; quái vừa chết thì `claimReward()` trả `true` một lần và phát `ENEMY_KILLED`. **Lớp này không cộng thưởng**; việc đó do `GameSession.onEnemyKilled` làm.

**Một màn Cốt truyện (`StoryRunner`):** `INTRO`, 3 lần `WAVE_ACTIVE` xen `WAVE_BREAK` (thành phần từ `stages.csv`), `BOSS_WARNING`, `BOSS_FIGHT` (boss tạo bằng `BossFactory` ở chế độ `STORY`); khi `BossEncounter.isCleared()` thì `onBossDefeated` trả thưởng, `BOSS_DEFEATED` hút xu rồi `COMPLETE`; cuối cùng `buildResult(won)` và `RewardSystem.settle` chốt vào hồ sơ.

## 5. Cách dùng / mở rộng
* **Chế độ mới:** viết `XxxRunner extends StageRunner` (`start`, `onUpdate`, `getWaveLabel`, `getWavesCleared`, `getBossType`), thêm giá trị vào `GameMode`, chọn runner trong `GameSession`.
* **Va chạm mới:** thêm một hàm trong `CollisionManager` và gọi trong `checkAll` đúng thứ tự. **Sự kiện mới:** thêm `EventType`, `events.publish(...)`, đăng ký `GameEventListener`.
* **Chỉnh tốc độ sinh quái, giới hạn quái, tỉ lệ rơi đồ:** sửa `rules.properties`, `stages.csv`, `enemy_drops.csv`, `endless_*.csv`, không sửa code.

## 6. Lưu ý
* **Thứ tự trong `checkAll` có chủ đích:** lá sen chặn đạn trước khi đạn kịp trúng quái.
* `WaveSpawner` không sinh thêm khi quái còn sống chạm `max_enemies_on_screen` (20); phần còn lại chờ trong hàng đợi nên Vô Tận không làm số quái tăng vô hạn.
* Đối tượng chết chỉ bị xóa ở `cleanup()` cuối frame.
* **Thưởng boss** tính một lần cho cả trận ở `onBossDefeated` (thành viên `BossEncounter` không có thưởng riêng); khi hạ boss, đạn quái và quái còn sống bị xóa không thưởng. Boss bất tử (bay vào, lướt...) thì đạn và chiêu cuối bỏ qua (`isInvulnerable()`).
* **Hệ số thưởng** (`RewardSystem`) = độ khó × 0,5 nếu màn hoặc boss đã thắng × hệ số chu kỳ Vô Tận; áp cho EXP và giá trị xu, **không áp cho điểm**.
