# boss — Boss nhiều giai đoạn, mỗi giai đoạn chạy các kiểu tấn công cấu hình bằng CSV

## 1. Mục đích

Thư mục chứa toàn bộ logic của 5 boss (Bác Gà Tây, Vịt Đầu Đàn, Vịt Mimi, Tướng Ưng Sấm, Thiên Ưng).
Một boss là một `Enemy` đặc biệt có **nhiều giai đoạn (phase)** theo % máu còn lại; mỗi giai đoạn chạy một nhóm **kiểu tấn công (pattern)**. Giai đoạn, pattern và tham số theo độ khó đọc từ `res/data/boss_phases.csv`, máu và đạn từ `bosses.csv`; code chỉ viết một lần cho mỗi loại pattern.

<table>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/boss1-ga-tay.png" alt="Gà Tây" /><br><b>TurkeyBoss</b><br>Quạt đạn 5/7/9 viên</td>
    <td align="center" width="33%"><img src="../../../docs/images/boss2-vit-dau-dan.png" alt="Vịt Đầu Đàn" /><br><b>DuckCaptainBoss</b><br>Lá sen, tách thành 2 captain</td>
    <td align="center" width="33%"><img src="../../../docs/images/boss3-mimi.png" alt="Mimi" /><br><b>MimiBoss</b><br>Đạn nhanh nhắm người chơi</td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="../../../docs/images/boss4-tuong-ung-sam.png" alt="Tướng Ưng Sấm" /><br><b>ThunderEagleBoss</b><br>Gió, sét báo trước, lướt</td>
    <td align="center" width="33%"><img src="../../../docs/images/boss5-thien-ung.png" alt="Thiên Ưng" /><br><b>SkyEagleBoss</b><br>3 giai đoạn, vùng sát thương</td>
    <td align="center" width="33%"><img src="../../../docs/images/hud-boss-bar.png" alt="Thanh máu boss" /><br><b>Thanh máu boss</b><br>Máu = số hit × 10</td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Boss.java` | Lớp cha: bay vào, đổi giai đoạn, chạy pattern; `move()` là `final`, lớp con viết `moveBoss()` |
| `TurkeyBoss`, `DuckCaptainBoss`, `MimiBoss`, `ThunderEagleBoss`, `SkyEagleBoss` | Năm boss, mỗi lớp chỉ khác quỹ đạo (`DuckCaptainBoss` còn xử lý captain tách đôi) |
| `BossFactory.java` | Tạo boss theo `BossType`, dựng danh sách `BossPhase` từ CSV |
| `BossPhase.java` | Một giai đoạn: khoảng máu, danh sách pattern, tham số theo độ khó |
| `BossContext.java` | Giao diện boss/pattern dùng để tác động ván chơi (sinh quái, hazard, đạn, rung màn...) |
| `AttackPattern.java`, `AttackPatternFactory.java` | Lớp cha kiểu tấn công (Strategy); đổi khóa chuỗi trong CSV thành pattern |
| `Shots.java`, `ChainStep.java` | Tạo đạn quạt/nhắm từ đầu nòng; một bước chuỗi quái nhỏ |
| `VolleyPattern`, `AimedShotPattern`, `SpawnMinionsPattern` | Chùm đạn quạt; bắn nhắm; gọi quái hộ tống |
| `LotusPattern`, `WindZonePattern`, `LightningColumnPattern`, `DamageZonesPattern` | Sinh lá sen, gió, cột sét, vùng sát thương (hazard) |
| `DashPattern`, `SplitPattern`, `StationaryPattern` | Lướt ra khỏi màn; tách thành 2 captain; đứng yên |

## 3. Quan hệ giữa các lớp

```mermaid
classDiagram
direction LR

class Enemy {
    <<abstract>>
}
class Boss {
    <<abstract>>
    -int phaseIndex
    +move() void
    #moveBoss() void
    -updatePhase() void
}
class BossFactory {
    +create(BossType t, BossMode m, BossContext c) Boss
}
class BossPhase {
    +contains(float hpRatio) boolean
}
class AttackPattern {
    <<abstract>>
    +start() void
    +update() void
    #onUpdate() void
}
class AttackPatternFactory {
    +create(String key, BossPhase ph, Boss b, BossContext c) AttackPattern
}
class BossContext {
    <<interface>>
    +spawnMinion(EnemyType t, float x) Enemy
    +spawnHazard(Hazard h) void
    +spawnProjectiles(List p) void
    +shake(int frames) void
    +flash(int frames) void
}

Enemy <|-- Boss
Boss <|-- TurkeyBoss
Boss <|-- DuckCaptainBoss
Boss <|-- MimiBoss
Boss <|-- ThunderEagleBoss
Boss <|-- SkyEagleBoss
BossFactory ..> Boss : tạo
Boss *-- BossPhase
Boss *-- AttackPattern
Boss --> BossContext
AttackPatternFactory ..> AttackPattern : tạo
AttackPattern <|-- VolleyPattern
AttackPattern <|-- AimedShotPattern
AttackPattern <|-- SpawnMinionsPattern
AttackPattern <|-- LotusPattern
AttackPattern <|-- WindZonePattern
AttackPattern <|-- LightningColumnPattern
AttackPattern <|-- DashPattern
AttackPattern <|-- DamageZonesPattern
AttackPattern <|-- SplitPattern
AttackPattern <|-- StationaryPattern
```

`Boss` **không giữ tham chiếu tới `GameSession`**: mọi thứ boss và pattern làm với thế giới ván đều qua `BossContext`, nên có thể thử boss mà không dựng cả ván. Mẫu: **Template Method** (`Boss.move()`), **Strategy** (`AttackPattern`), **Factory** (`BossFactory`, `AttackPatternFactory`).

## 4. Luồng hoạt động chính

```mermaid
flowchart TD
    A["Boss.move mỗi frame"] --> B{"isHeld?"}
    B -->|"Có"| Z["Không làm gì"]
    B -->|"Không"| C{"Đang bay vào?"}
    C -->|"Có"| D["Bay xuống tới restY<br/>onEntered, bất tử"]
    C -->|"Không"| E["updatePhase<br/>tìm giai đoạn chứa hpRatio"]
    E --> F{"Đổi giai đoạn?"}
    F -->|"Có"| G["Dừng pattern cũ, tạo pattern mới<br/>chớp sáng, rung màn, BOSS_PHASE_CHANGED<br/>đứng khựng 30 frame"]
    F -->|"Không"| H["moveBoss của lớp con<br/>update từng pattern"]
    G --> H
```

* **Pattern** (ví dụ `VolleyPattern`): chỉ đếm khi `boss.canAttack()` (đã vào sân, không bất tử, không khựng); hết hồi thì `ctx.spawnProjectiles(Shots.fan(boss, count))`.
* **Vịt Đầu Đàn tách đôi:** dưới 50% máu, `SplitPattern` tạo 2 captain (thu nhỏ 0,6), xếp chuỗi quái nhỏ qua `ctx.queueChain(...)` (Đấu Boss), rồi `ctx.retireMember(boss)`; boss chính biến mất mà không tính là bị hạ.

## 5. Bảng boss, giai đoạn và pattern (theo `boss_phases.csv`)

`BOTH` là dùng cho cả Cốt truyện (`STORY`) và Đấu Boss (`BOSS_MODE`); tham số dạng `dễ|vừa|khó`.

| Boss | Giai đoạn (máu) | Pattern | Ghi chú |
|---|---|---|---|
| Bác Gà Tây | 1 (100% đến 50%), 2 (50% đến 0%) | `VOLLEY`; thêm `SPAWN_ESCORT` ở giai đoạn 2 của `BOSS_MODE` | quạt 5/7/9 viên, hộ tống 2 Gà tẩy não |
| Vịt Đầu Đàn | 0 (sự kiện) | `SPAWN_FIRST_G` | sinh 1 Gà tẩy não mở màn; hạ xong boss mới vào |
| | 1 (100% đến 50%) | `VOLLEY`, `LOTUS_RANDOM`; thêm `SPAWN_G_OCCASIONAL` ở `BOSS_MODE` | `lotus_max` 3 (`STORY`: 2) |
| | 2 (50% đến 0%) | `SPLIT_2_CAPTAIN` | 12/15/20 hit mỗi captain, lá sen nhỏ |
| | 3, 4, 5 (`BOSS_MODE`) | `CHAIN_2_ROBOT`, `CHAIN_2_SOLDIER_DUCK`, `CHAIN_2_BRAINWASHED` | chuỗi 2 Gà robot, 2 Vịt lính, 2 Gà tẩy não |
| Vịt Mimi | 1 (100% đến 0%) | `FAST_SHOT`, `VOLLEY_OCCASIONAL` | quạt mỗi 240 frame |
| Tướng Ưng Sấm | 1 (100% đến 0%) | `WIND_ZONE`, `LIGHTNING_COLUMN`; thêm `OFFSCREEN_DASH` ở `BOSS_MODE` | báo trước 2,0/1,5/1,0 giây |
| Thiên Ưng | 1 (100% đến 50%) | `VOLLEY` | chiêu của Gà Tây |
| | 2 (50% đến 10%) | `VOLLEY`, `DASH_PHASE` | lướt 2/3/4 (`STORY`) hoặc 4/5/6 (`BOSS_MODE`) |
| | 3 (10% đến 0%) | `DAMAGE_ZONES`, `STATIONARY` | mật độ low/mid/high |

Máu mỗi boss = **số hit × 10** (`BossDef.HP_PER_HIT`), theo độ khó trong `bosses.csv` (`hits_easy`, `hits_normal`, `hits_hard`); ví dụ Bác Gà Tây 60/80/100 hit.

## 6. Cách dùng / mở rộng
* **Chỉnh cân bằng** (máu, tốc độ đạn, số viên, thời gian báo trước, ngưỡng giai đoạn): sửa `bosses.csv` và `boss_phases.csv`.
* **Kiểu tấn công mới:** viết `XxxPattern extends AttackPattern` (cài `onUpdate`, mọi thao tác qua `ctx`), thêm `case` trong `AttackPatternFactory.create`, dùng khóa đó trong cột `patterns` của CSV.
* **Boss mới:** thêm `BossType`, viết `YyyBoss extends Boss` (chỉ cần `moveBoss`), thêm `case` trong `BossFactory.create`, thêm dòng `bosses.csv`, `boss_phases.csv` và sprite trong `animations.csv`.
* Khóa pattern sai chính tả ném `IllegalArgumentException` ngay khi tạo giai đoạn (cố ý, để bắt lỗi sớm).

## 7. Lưu ý
* Boss **bất tử** khi bay vào sân, khi bị giữ (`isHeld`), hoặc khi `DashPattern` bật bất tử; boss không tự hủy khi ra khỏi màn vì lướt ra ngoài là chủ ý.
* Bị chiêu cuối đẩy lùi, boss chỉ lùi một phần (×0,4) rồi từ từ về độ cao nghỉ. Pattern bắn và dựng hazard đều kiểm tra `canAttack()` trước.
* Dòng trong CSV có `hp_from <= hp_to` (khoảng 100 đến 100 hay 0 đến 0) **không phải giai đoạn thật** mà là dòng "sự kiện"; `BossFactory.phasesOf` bỏ qua chúng.
* Số lá sen được đếm trên mọi hazard còn sống (`ctx.getHazards()`), nên giới hạn áp dụng chung cho mọi boss.
