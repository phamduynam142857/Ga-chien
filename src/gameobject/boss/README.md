# boss — Boss nhiều giai đoạn, mỗi giai đoạn chạy các kiểu tấn công cấu hình bằng CSV

## 1. Mục đích

Thư mục này chứa toàn bộ logic của 5 boss trong game (Bác Gà Tây, Vịt Đầu Đàn, Vịt Mimi, Tướng Ưng Sấm, Thiên Ưng).
Một boss là một `Enemy` đặc biệt có **nhiều giai đoạn (phase)** theo % máu còn lại; mỗi giai đoạn chạy một nhóm **kiểu tấn công (pattern)**.
Danh sách giai đoạn, pattern và tham số theo độ khó **không viết cứng trong code** mà đọc từ `res/data/boss_phases.csv`, chỉ số máu/đạn từ `res/data/bosses.csv`.
Nhờ vậy chỉnh cân bằng chỉ cần sửa CSV; code chỉ viết một lần cho mỗi loại pattern.

## 2. Danh sách file

| File | Vai trò | Lớp / hàm chính |
|---|---|---|
| `Boss.java` | Lớp cha trừu tượng của mọi boss; điều phối bay vào, đổi giai đoạn, chạy pattern | `move()` (final), `updatePhase()`, `moveBoss()` (lớp con viết) |
| `TurkeyBoss.java` | Boss màn 1, đi ngang chậm | `moveBoss()` gọi `patrol` |
| `DuckCaptainBoss.java` | Boss màn 2; đứng ngoài màn chờ Gà tẩy não mở màn bị hạ; dưới 50% máu tách đôi | `createMain`, `createCaptain`, `isHeld()` |
| `MimiBoss.java` | Boss màn 3, lượn nhanh và nhấp nhô | `moveBoss()` gọi `patrol` có biên độ `BOB` |
| `ThunderEagleBoss.java` | Boss màn 4, không bắn đạn thường mà dùng gió, sét, lướt | `moveBoss()` |
| `SkyEagleBoss.java` | Boss cuối màn 5, 3 giai đoạn | `moveBoss()` |
| `BossFactory.java` | Tạo boss theo `BossType` và dựng danh sách `BossPhase` từ CSV | `create`, `phasesOf` |
| `BossPhase.java` | Một giai đoạn: khoảng máu, danh sách pattern, tham số theo độ khó | `contains(hpRatio)`, `param`, `intParam`, `floatParam` |
| `BossContext.java` | Giao diện boss/pattern dùng để tác động tới ván chơi (sinh quái, hazard, đạn, rung màn...) | `spawnMinion`, `spawnHazard`, `spawnProjectiles`, `queueChain`, `publish` |
| `AttackPattern.java` | Lớp cha của mọi kiểu tấn công (Strategy) | `start()`, `update()`, `stop()`, `onStart/onUpdate/onStop` |
| `AttackPatternFactory.java` | Đổi khóa chuỗi trong CSV thành đối tượng pattern | `create(key, phase, boss, ctx)`, `chainSteps` |
| `Shots.java` | Tạo đạn của boss (quạt, nhắm) từ đầu nòng | `fan`, `aimed`, `bullet` |
| `ChainStep.java` | `record` mô tả một bước chuỗi quái nhỏ (loại, số con, số hit) | `ChainStep(type, count, hits)` |
| `VolleyPattern.java` | Chùm đạn quạt hướng xuống | khóa `VOLLEY`, `VOLLEY_OCCASIONAL` |
| `AimedShotPattern.java` | Bắn từng viên nhắm thẳng người chơi | khóa `FAST_SHOT` |
| `SpawnMinionsPattern.java` | Gọi quái hộ tống, có giới hạn số con còn sống | khóa `SPAWN_ESCORT`, `SPAWN_G_OCCASIONAL` |
| `LotusPattern.java` | Sinh lá sen chặn đạn người chơi | khóa `LOTUS_RANDOM` |
| `SplitPattern.java` | Boss chính tách thành 2 captain nhỏ và xếp hàng chuỗi quái | khóa `SPLIT_2_CAPTAIN` |
| `WindZonePattern.java` | Dải gió ngang hoặc dọc đẩy người chơi và đạn | khóa `WIND_ZONE` |
| `LightningColumnPattern.java` | Cột sét báo trước rồi giáng xuống | khóa `LIGHTNING_COLUMN` |
| `DashPattern.java` | Boss bất tử lướt ra khỏi màn rồi lao ngang qua | khóa `OFFSCREEN_DASH`, `DASH_PHASE` |
| `DamageZonesPattern.java` | Dựng các vùng sát thương trên sân | khóa `DAMAGE_ZONES` |
| `StationaryPattern.java` | Boss đứng yên ở độ cao cố định | khóa `STATIONARY` |

## 3. Quan hệ giữa các lớp

```
GameObject -> Character -> Enemy -> Boss -> TurkeyBoss / DuckCaptainBoss / MimiBoss / ThunderEagleBoss / SkyEagleBoss

Boss  ---giữ--->  List<BossPhase>      (đọc từ boss_phases.csv qua GameData)
Boss  ---tạo--->  List<AttackPattern>  (qua AttackPatternFactory, cho giai đoạn hiện tại)
AttackPattern ---gọi--->  BossContext  (GameSession cài đặt) ---> sinh quái / hazard / đạn
```

- `Boss` **không giữ tham chiếu tới `GameSession`**. Mọi thứ boss và pattern cần làm với thế giới ván chơi đều đi qua giao diện `BossContext`. Đây là ranh giới giữa boss và lõi game, giúp thử boss mà không cần dựng cả ván.
- Mẫu thiết kế: **Template Method** (`Boss.move()` là `final`, lớp con chỉ viết `moveBoss()`), **Strategy** (mỗi `AttackPattern` là một chiến lược tấn công thay thế được), **Factory** (`BossFactory`, `AttackPatternFactory`).
- Dữ liệu cấu hình nằm ở thư mục `gameobject/data/` (`BossDef`, `BossPhaseDef`) và file CSV trong `res/data/`.

## 4. Luồng hoạt động chính

**Một frame của boss** (`Boss.move()`, được `Enemy.update()` gọi):
1. Nếu `isHeld()` là true (Vịt Đầu Đàn đang chờ Gà tẩy não mở màn bị hạ) thì không làm gì.
2. Nếu đang `entering`: boss bay xuống với `ENTER_SPEED` tới độ cao nghỉ `restY`, rồi gọi `onEntered()` và dừng ở frame này.
3. Tăng `tick`. Nếu đang đứng khựng (`pauseTimer > 0`, sau khi đổi giai đoạn) thì giảm bộ đếm và thoát.
4. `updatePhase()`: tìm giai đoạn có khoảng máu chứa `getHpRatio()`.
5. Nếu không bị tạm dừng di chuyển (`moveSuspended`) hay đứng yên (`stationary`): gọi `moveBoss()` của lớp con.
6. Gọi `update()` của từng pattern đang chạy.

**Đổi giai đoạn** (`updatePhase()`):
1. Tìm chỉ số giai đoạn mới; nếu trùng giai đoạn cũ thì thôi.
2. `stopPatterns()` dừng và xóa các pattern cũ.
3. Với mỗi khóa trong `BossPhase.getPatterns()`, `AttackPatternFactory.create(...)` tạo pattern (khóa chỉ là dữ liệu thì trả `null` và bị bỏ qua).
4. Nếu không phải giai đoạn đầu: chớp sáng (`ctx.flash`), rung màn hình (`ctx.shake`), phát sự kiện `BOSS_PHASE_CHANGED`, và đứng khựng `PHASE_PAUSE_FRAMES` (30 frame).
5. Gọi `start()` cho các pattern mới.

**Một pattern** (ví dụ `VolleyPattern`): `onUpdate()` chạy mỗi frame; chỉ đếm khi `boss.canAttack()` (boss đã vào sân, không bất tử, không đang khựng); khi hết hồi chiêu thì gọi `ctx.spawnProjectiles(Shots.fan(boss, count))`.

**Vịt Đầu Đàn tách đôi:** khi máu dưới 50%, giai đoạn 2 có pattern `SPLIT_2_CAPTAIN`. `SplitPattern.onStart()` tạo 2 captain (`DuckCaptainBoss.createCaptain`, kích thước `CAPTAIN_SCALE = 0,6`), gọi `ctx.queueChain(...)` để xếp chuỗi quái nhỏ (chế độ Đấu Boss), rồi `ctx.retireMember(boss)` và `boss.destroy()`. Boss chính biến mất mà không tính là bị hạ.

## 5. Bảng boss, giai đoạn và pattern (theo `boss_phases.csv`)

`BOTH` nghĩa là dùng cho cả chế độ Cốt truyện (`STORY`) và Đấu Boss (`BOSS_MODE`). Tham số có dạng `dễ|vừa|khó`.

| Boss | Giai đoạn (máu) | Pattern | Ghi chú |
|---|---|---|---|
| Bác Gà Tây | 1 (100% đến 50%) | `VOLLEY` | quạt 5/7/9 viên |
| | 2 (50% đến 0%) | `VOLLEY`, thêm `SPAWN_ESCORT` ở `BOSS_MODE` | hộ tống `2xG` |
| Vịt Đầu Đàn | 0 (sự kiện) | `SPAWN_FIRST_G` | sinh 1 Gà tẩy não mở màn, hạ xong boss mới vào |
| | 1 (100% đến 50%) | `VOLLEY`, `LOTUS_RANDOM`, thêm `SPAWN_G_OCCASIONAL` ở `BOSS_MODE` | `lotus_max` mặc định 3 (`STORY`: 2) |
| | 2 (50% đến 0%) | `SPLIT_2_CAPTAIN` | `captain_hits = 12/15/20`, lá sen nhỏ |
| | 3, 4, 5 (`BOSS_MODE`) | `CHAIN_2_ROBOT`, `CHAIN_2_SOLDIER_DUCK`, `CHAIN_2_BRAINWASHED` | dòng "sự kiện" (khoảng máu 0 đến 0) chỉ khai báo chuỗi 2 Gà robot, 2 Vịt lính, 2 Gà tẩy não |
| Vịt Mimi | 1 (100% đến 0%) | `FAST_SHOT`, `VOLLEY_OCCASIONAL` | quạt mỗi 240 frame |
| Tướng Ưng Sấm | 1 (100% đến 0%) | `WIND_ZONE`, `LIGHTNING_COLUMN`, thêm `OFFSCREEN_DASH` ở `BOSS_MODE` | `telegraph_sec = 2,0/1,5/1,0` |
| Thiên Ưng | 1 (100% đến 50%) | `VOLLEY` | chiêu của Gà Tây |
| | 2 (50% đến 10%) | `VOLLEY`, `DASH_PHASE` | `dash_count` 2/3/4 (`STORY`) hoặc 4/5/6 (`BOSS_MODE`) |
| | 3 (10% đến 0%) | `DAMAGE_ZONES`, `STATIONARY` | `zone_density` low/mid/high |

Máu mỗi boss tính bằng **số hit x 10** (`BossDef.HP_PER_HIT`), lấy theo độ khó trong `bosses.csv` (cột `hits_easy`, `hits_normal`, `hits_hard`). Ví dụ Bác Gà Tây 60/80/100 hit.

## 6. Cách dùng / mở rộng

- **Chỉnh cân bằng** (máu, tốc độ đạn, số viên, thời gian báo trước, ngưỡng giai đoạn): sửa `res/data/bosses.csv` và `res/data/boss_phases.csv`, không cần sửa code.
- **Thêm kiểu tấn công mới:**
  1. Viết lớp mới `XxxPattern extends AttackPattern`, cài `onUpdate()` (và `onStart`, `onStop` nếu cần); mọi thao tác với thế giới đi qua `ctx`.
  2. Thêm một `case "KHOA_MOI"` trong `AttackPatternFactory.create`.
  3. Dùng khóa đó trong cột `patterns` của `boss_phases.csv`.
- **Thêm boss mới:**
  1. Thêm giá trị vào `type/BossType`.
  2. Viết lớp `YyyBoss extends Boss` (chỉ cần `moveBoss()`).
  3. Thêm `case` trong `BossFactory.create`.
  4. Thêm dòng trong `bosses.csv`, `boss_phases.csv` và sprite trong `animations.csv`.
- Khóa pattern sai chính tả trong CSV sẽ ném `IllegalArgumentException` ngay khi tạo giai đoạn (cố ý, để bắt lỗi sớm).

## 7. Lưu ý

- Boss **bất tử** khi đang bay vào sân, đang bị giữ (`isHeld`), hoặc khi `DashPattern` bật `setInvulnerable(true)`.
- Boss không tự hủy khi ra khỏi màn hình (`checkOffScreen()` rỗng) vì lướt ra ngoài là chủ ý.
- Khi bị chiêu đặc biệt đẩy lùi, boss chỉ lùi một phần (`knockback` nhân 0,4) rồi từ từ trở về độ cao nghỉ.
- Pattern bắn và dựng hazard đều kiểm tra `boss.canAttack()` trước, nên không bắn trong lúc boss khựng hoặc đang lướt.
- Giai đoạn trong CSV có `hp_from <= hp_to` (ví dụ khoảng 100 đến 100 hay 0 đến 0) **không phải giai đoạn thật** mà là dòng "sự kiện"; `BossFactory.phasesOf` bỏ qua chúng.
- Số lá sen đang có được đếm trên mọi hazard còn sống (`LotusPattern` duyệt `ctx.getHazards()`), nên giới hạn áp dụng chung cho mọi boss.
