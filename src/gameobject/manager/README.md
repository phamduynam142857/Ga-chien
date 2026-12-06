# manager — Điều phối một ván chơi: thế giới, va chạm, sinh quái, rơi đồ, thưởng

## 1. Mục đích

Thư mục này là "bộ não" của một ván chơi. Nó giữ **thế giới của ván** (người chơi, quái, đạn, vật phẩm, hazard, hiệu ứng) trong `GameSession`, quyết định **khi nào sinh quái và khi nào ra boss** (các lớp `*Runner`), xử lý **va chạm** (`CollisionManager`), **rơi đồ** (`DropManager`), **thưởng và chốt kết quả** (`RewardSystem`, `StageResult`), và các dịch vụ phụ như cửa hàng (`ShopService`).
Giao diện (`userinterface/`) chỉ gọi các lớp này, không tự tính toán luật chơi.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `GameSession.java` | "Thế giới" của một ván; cài đặt `BossContext`; chạy `update()` mỗi frame và `renderWorld()` | `update()`, `spawnEnemy`, `onEnemyKilled`, `onBossDefeated`, `buildResult` |
| `SessionConfig.java` | Cấu hình một ván: chế độ, màn hoặc boss, độ khó, hồ sơ người chơi | `SessionConfig` |
| `StageRunner.java` | Lớp cha điều phối một ván theo máy trạng thái `RunnerState` | `update()` (final), `onUpdate()`, `updateBossDefeated()` |
| `StoryRunner.java` | Chế độ Cốt truyện: tên màn, 3 wave, cảnh báo boss, boss, thưởng, thắng | `start()`, `startNextWave()`, `updateWave()` |
| `BossRunner.java` | Chế độ Đấu Boss: chỉ đánh một boss bản đầy đủ | `BossRunner(session, bossType)` |
| `EndlessRunner.java` | Chế độ Vô Tận: 15 wave lặp theo chu kỳ, không bao giờ thắng | `EndlessRunner` |
| `RunnerState.java` | Các trạng thái của một ván | `INTRO`, `WAVE_ACTIVE`, `WAVE_BREAK`, `BOSS_WARNING`, `BOSS_FIGHT`, `BOSS_DEFEATED`, `COMPLETE`, `FAILED` |
| `WaveSpawner.java` | Đổi chuỗi thành phần quái (ví dụ `4V+4Q`) thành các lần sinh quái | `parseComposition`, `update(session, max)` |
| `FormationFactory.java` | Tạo vị trí và độ trễ xuất hiện của quái theo đội hình | `FormationFactory` |
| `BossEncounter.java` | Nhóm thành viên của một trận boss (boss chính, captain tách đôi, chuỗi quái nhỏ) | `retire`, `queueChain`, `update`, `isCleared` |
| `CollisionManager.java` | Xử lý mọi va chạm mỗi frame theo thứ tự cố định | `checkAll(GameSession)` |
| `DropManager.java` | Quyết định vật phẩm rơi khi quái chết hoặc khi hạ boss | `rollEnemyDrops`, `rollBossRewards` |
| `DropContext.java` | Tình huống lúc quái chết (chế độ, wave, máu người chơi...) cho `DropManager` | `DropContext` |
| `RewardSystem.java` | Hệ số thưởng của ván và chốt kết quả vào hồ sơ | `settle(...)` |
| `StageResult.java` | Kết quả một ván, gửi cho màn kết quả và `RewardSystem` | `StageResult` |
| `StageEffectSpawner.java` | Sinh hiệu ứng riêng của màn (làm chậm, sét, gió) trong lúc đánh quái thường | `update(session)` |
| `ShopService.java` | Thao tác cửa hàng lên hồ sơ: mua, nâng cấp, chọn vũ khí, học kỹ năng | `ShopService` |
| `EventBus.java` | Kênh phát sự kiện của ván (Observer) | `publish`, `subscribe` |
| `GameEvent.java` | Một sự kiện: loại, nguồn, giá trị | record `GameEvent` |
| `GameEventListener.java` | Giao diện bên nhận sự kiện | `GameEventListener` |

## 3. Quan hệ giữa các lớp

```
SessionConfig ---> GameSession (implements BossContext)
                     |-- List<Enemy>, List<Projectile>, List<Item>, List<Hazard>, EffectManager
                     |-- CollisionManager   (checkAll(session) mỗi frame)
                     |-- DropManager        (quyết định rơi đồ)
                     |-- EventBus           (phát ENEMY_KILLED, PLAYER_DAMAGED, ...)
                     |-- BossEncounter      (khi có boss)
                     '-- StageRunner        (điều phối ván)

StageRunner (abstract, Strategy)
   |-- StoryRunner   (dùng WaveSpawner + StageEffectSpawner)
   |-- BossRunner
   '-- EndlessRunner (dùng WaveSpawner)
```

- Mỗi chế độ chơi là một lớp con của `StageRunner` (mẫu **Strategy**); `StageRunner.update()` là **Template Method** (`final`): kiểm tra người chơi chết, tăng bộ đếm, rồi gọi `onUpdate()` của lớp con.
- `GameSession` cài đặt `BossContext` (giao diện khai báo ở `gameobject/boss/`): boss và pattern chỉ làm việc với thế giới qua giao diện này.
- Sự kiện đi qua `EventBus` (**Observer**): `CollisionManager` chỉ phát `ENEMY_KILLED`; `GameSession.onEnemyKilled` mới cộng EXP, điểm và gọi `DropManager`.

## 4. Luồng hoạt động chính

**Mỗi frame của `GameSession.update()`** (theo thứ tự trong code):
1. Nếu người chơi đã chết: đóng băng thế giới, chỉ cho hiệu ứng chạy rồi thoát.
2. `player.update()`, lấy đạn người chơi bằng `pollProjectiles()` rồi thêm vào danh sách đạn.
3. `runner.update()` (sinh quái theo wave hoặc boss) và `effectSpawner.update(this)` nếu hiệu ứng màn đang bật.
4. Duyệt từng quái: `e.update()` rồi lấy đạn quái thêm vào danh sách đạn (dùng chỉ số vì boss có thể sinh thêm quái ngay trong `update()`).
5. `steerHomingProjectiles()`, rồi `p.update()` cho mọi đạn, `it.update()` cho vật phẩm, `update()` cho mọi hazard.
6. `collision.checkAll(this)`, rồi `encounter.update(this)` nếu đang có trận boss.
7. Xử lý lên cấp (`consumeLevelUp`), cập nhật hiệu ứng, và `cleanup()` xóa các đối tượng đã chết khỏi các danh sách.

**`CollisionManager.checkAll(session)` chạy 7 bước theo thứ tự cố định:**
1. `bulletsVsBlockers`: đạn người chơi chạm vùng chặn đạn (lá sen) thì bị hủy.
2. `playerProjectilesVsEnemies`: đạn người chơi trúng quái. Bỏ qua quái đã chết, không nhìn thấy, bất tử (`isInvulnerable`) hoặc đạn đã trúng quái đó (`hasHit`). Trúng thì `registerHit` rồi `hitEnemy`; nếu đạn có bán kính nổ thì `explode`; đạn bị hủy trừ khi còn lượt xuyên (`consumePierce`, và không phải đạn nổ).
3. `enemyProjectilesVsPlayer`: đạn quái trúng người chơi; đạn luôn bị hủy, rồi gọi `damagePlayer` (người chơi bất tử hoặc có khiên thì `takeDamage` không trừ máu).
4. `enemiesVsPlayer`: quái chạm người chơi khi đã hết hồi va chạm (`isContactReady`); bắt đầu hồi va chạm rồi `damagePlayer`. Quái **không** bị mất máu khi đâm người chơi.
5. `itemsVsPlayer`: hút vật phẩm trong bán kính nam châm, nhặt khi chạm (`collect`) và phát `ITEM_COLLECTED`.
6. `hazardsVsPlayer`: hazard đang hoạt động tác động lên người chơi (làm chậm, gió đẩy, sét, vùng sát thương); hệ số tốc độ được đặt lại về 1 mỗi frame.
7. `thunderCrow`: chiêu cuối Quạ Sấm: quái trong vùng bị trừ máu một lần (`markHit`) và bị đẩy lùi nếu còn sống; đạn quái trong vùng bị xóa.

`hitEnemy` gọi `e.takeDamage(...)`; nếu quái vừa chết thì `claimReward()` trả true một lần và phát `ENEMY_KILLED`. **Lớp này không cộng thưởng**; phần thưởng do `GameSession.onEnemyKilled` làm.

**Vòng đời một màn Cốt truyện** (`StoryRunner`):
1. `INTRO` (hiện tên màn), rồi 3 lần `WAVE_ACTIVE` xen `WAVE_BREAK`; mỗi wave lấy chuỗi thành phần từ `stages.csv` qua `WaveSpawner`.
2. `BOSS_WARNING` (dải cảnh báo), rồi `BOSS_FIGHT`: `StageRunner` tạo boss bằng `BossFactory.create` ở chế độ `STORY`.
3. Khi `BossEncounter.isCleared()`: `GameSession.onBossDefeated` trả thưởng; trạng thái `BOSS_DEFEATED` hút xu (`updateBossDefeated`) rồi sang `COMPLETE`.
4. Người chơi chết ở bất kỳ lúc nào thì `FAILED`.
5. `GameSession.buildResult(won)` tạo `StageResult`; `RewardSystem.settle` chốt vào hồ sơ.

## 5. Cách dùng / mở rộng

- **Thêm chế độ chơi mới:** viết `XxxRunner extends StageRunner`, cài `start()`, `onUpdate()`, `getWaveLabel()`, `getWavesCleared()`, `getBossType()`; thêm giá trị vào `GameMode` (ở `type/`, hiện có `STORY`, `BOSS`, `ENDLESS`) và chọn runner trong `GameSession`.
- **Thêm kiểu va chạm mới:** thêm một hàm riêng trong `CollisionManager` và gọi nó trong `checkAll` đúng vị trí thứ tự mong muốn.
- **Thêm sự kiện mới:** thêm hằng số vào `EventType`, gọi `events.publish(...)` và đăng ký `GameEventListener` ở nơi cần nghe (HUD, âm thanh).
- **Chỉnh tốc độ sinh quái, giới hạn quái, tỉ lệ rơi đồ:** sửa `rules.properties`, `stages.csv`, `enemy_drops.csv`, `endless_*.csv`, không sửa code.

## 6. Lưu ý

- **Thứ tự trong `checkAll` có chủ đích:** lá sen chặn đạn trước khi đạn kịp trúng quái.
- **Giới hạn quái trên màn hình:** `WaveSpawner` không sinh thêm khi số quái còn sống đã chạm `max_enemies_on_screen` (mặc định 20 trong `rules.properties`); phần còn lại chờ trong hàng đợi. Vì vậy chế độ Vô Tận không làm số quái tăng vô hạn.
- **Vòng đời đối tượng:** đối tượng chết chỉ bị xóa khỏi danh sách ở `cleanup()` cuối frame.
- **Thưởng boss:** thành viên của trận boss (`BossEncounter`) không có thưởng riêng; thưởng tính một lần cho cả trận ở `onBossDefeated`. Khi hạ boss, mọi đạn quái và quái còn sống bị xóa mà không thưởng.
- **Hệ số thưởng** (`RewardSystem`): độ khó, nhân 0,5 nếu màn hoặc boss đã thắng rồi (chơi lại), và cộng thêm theo chu kỳ trong Vô Tận. Hệ số áp cho EXP và giá trị xu, **không áp cho điểm**.
- **Boss bất tử** (đang bay vào, đang lướt...): `isInvulnerable()` làm đạn và chiêu cuối bỏ qua boss.
