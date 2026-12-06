<h1 align="center">Gà Chiến: Hành Trình Giành Lại Trái Tim</h1>

<p align="center">
  <img src="docs/images/menu.png" width="640" alt="Menu Gà Chiến" /><br>
  <i>Game bắn súng cuộn dọc 2D pixel, viết bằng Java thuần (Swing/Java2D), dự án môn Lập trình hướng đối tượng.</i>
</p>

## Mục lục

* [I. Tổng quan game](#i-tổng-quan-game)
* [II. Demo](#ii-demo)
* [III. Thiết kế hệ thống (UML)](#iii-thiết-kế-hệ-thống-uml)
* [IV. Cài đặt và chạy](#iv-cài-đặt-và-chạy)

---

## I. Tổng quan game

### 1. Tóm tắt

| | |
| --- | --- |
| **Thể loại** | Bắn súng cuộn dọc 2D (shoot ’em up) kết hợp RPG nhẹ: cày EXP, mua và nâng cấp vũ khí, học kỹ năng |
| **Người chơi** | 1 người, mọi lứa tuổi, phong cách hài hước dễ thương |
| **Mục tiêu** | Vượt 5 màn, hạ 5 boss, đánh bại Thiên Ưng và cứu Mimi |
| **Chế độ** | Cốt truyện (5 màn), Đấu Boss, Vô Tận (15 wave) |
| **Độ khó** | Dễ / Thường / Khó, chọn ở Tùy chọn |
| **Kỹ thuật** | Java 17+, chỉ dùng JDK; cửa sổ 1000×600, 80 FPS; mọi số liệu cân bằng nằm trong `res/data/*.csv` |

### 2. Cốt truyện

<table>
  <tr>
    <th align="center">Coco</th><th align="center">Mimi</th><th align="center">Sư phụ Cựa Sắt</th><th align="center">Pi</th><th align="center">Thiên Ưng</th>
  </tr>
  <tr>
    <td align="center"><img src="https://github.com/user-attachments/assets/32664089-384d-4522-a8df-1cb5a49e0365" width="96" alt="Coco" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/3e9084fc-842f-4498-b337-20905743ec2b" width="96" alt="Mimi" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/28eb7a5b-2d45-43f2-93b6-cc3a314d1927" width="140" alt="Sư phụ Cựa Sắt" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/62ceefb9-395c-4e89-9854-144d0fee4ffc" width="96" alt="Pi" /></td>
    <td align="center"><img src="https://github.com/user-attachments/assets/59a3b0cd-b6ea-421f-92ed-577fe9cebde9" width="140" alt="Thiên Ưng" /></td>
  </tr>
  <tr>
    <td align="center" valign="top"><b>Gà trống nhỏ</b><br>Nhát nhưng gáy to, quyết tâm luyện tập</td>
    <td align="center" valign="top"><b>Cô vịt</b><br>Người Coco thầm thương, bị Thiên Ưng lợi dụng</td>
    <td align="center" valign="top"><b>Gà chọi huyền thoại</b><br>Thầy hướng dẫn Coco</td>
    <td align="center" valign="top"><b>Gà con</b><br>Chủ tiệm Pi: mua đồ, nâng cấp cuối màn</td>
    <td align="center" valign="top"><b>Đại bàng thép</b><br>Phản diện chính, muốn chiếm nông trại</td>
  </tr>
</table>

Ở lễ hội mùa gặt, Thiên Ưng xuất hiện và Mimi bỏ đi theo ông ta vì “Coco không bay được”. Coco quyết tâm luyện tập, cày cấp. Gà trong nông trại bị tẩy não thành lính của Thiên Ưng; Coco đi qua nhiều vùng đất, gặp lại Mimi (bị lợi dụng, phải đánh Coco), rồi lên Tổ Đại Bàng với mục tiêu cuối: **bảo vệ nông trại và cứu Mimi**.

**3 kết thúc** tùy lựa chọn thoại ở cuối màn 5 và điểm *Lòng Dũng Cảm* (kiếm từ các câu hỏi lựa chọn): **A – Tha thứ** (cùng xây lại nông trại), **B – Ra đi** (mở cho phần 2), **C – Trả thù** (kết thúc xấu).

### 3. Lối chơi

| Phím | Tác dụng |
| --- | --- |
| `W A S D` / phím mũi tên | Di chuyển. Súng của Coco **tự bắn**, không cần bấm |
| `Shift` | Lướt nhanh, bất tử trong tích tắc (học kỹ năng *Lướt Nhanh*) |
| `R` | Chiêu cuối **Quạ Sấm**: quét sạch quái xung quanh (mở sau khi thắng màn 2) |
| `P` / `Esc` | Tạm dừng; trong đó mở Cây kỹ năng, Cài đặt hoặc thoát về Menu |
| Chuột, `Enter`, `Esc` | Thao tác trên menu và các giao diện |

* **Cơ chế:** quái ra theo đợt, hết đợt thì tới boss. Giết quái nhận EXP, điểm, xu; hết màn vào tiệm của Pi để mua đồ.
* **Lên cấp:** tối đa cấp 30, cứ 3 cấp được 1 điểm kỹ năng (tối đa 10). Cây kỹ năng có 3 nhánh: **Cựa Sắt** (Đạn Xuyên, Đạn Nổ, Chí Mạng), **Cánh Gió** (Lướt Nhanh, Tốc Bắn, Né Đạn), **Trứng Vàng** (Hồi Máu, Khiên, Hút Xu).
* **Phòng thủ:** bất tử ngắn sau khi trúng, rồi khiên, rồi né đạn (xác suất), cuối cùng mới mất máu.

### 4. Các màn chơi và boss

Mỗi màn gồm 3 đợt quái thường rồi đến boss, độ khó tăng dần. Thắng màn trước mới mở màn sau.

| Màn | Tên | Boss (máu độ Thường) | Điểm đặc biệt |
| --- | --- | --- | --- |
| 1 | Sân Nông Trại | Bác Gà Tây Khổng Lồ (800) | Màn hướng dẫn; boss bắn quạt đạn |
| 2 | Ao Sen | Vịt Đầu Đàn (450) | Nước làm chậm, lá sen chặn đạn; dưới 50% máu boss tách thành 2 captain |
| 3 | Thành Phố Trên Mây | Vịt Mimi (500) | Có đoạn thoại chọn lựa; đạn nhanh nhắm vào người chơi |
| 4 | Bão Sấm | Tướng Ưng Sấm (1.600) | Sét ngẫu nhiên báo trước, gió đẩy người chơi |
| 5 | Tổ Đại Bàng | Thiên Ưng (5.600) | 3 giai đoạn: quạt đạn, lướt, vùng sát thương |

### 5. Kẻ địch, vũ khí, vật phẩm

**Quái thường** (số liệu độ Thường)

| | Quái | Máu | Cách di chuyển |
| --- | --- | --- | --- |
| <img src="https://github.com/user-attachments/assets/3d7a184d-7eba-4e21-b71b-2409c9de69af" width="56" alt="Gà bị tẩy não" /> | **Gà Bị Tẩy Não** | 25 | Gà nông trại bị tẩy não, lượn sóng đi xuống |
| <img src="https://github.com/user-attachments/assets/fbb9af47-e339-4343-88c8-18ac952aae98" width="56" alt="Vịt lính" /> | **Vịt Lính** | 50 | Binh đoàn của Thiên Ưng, đi ngang qua màn |
| <img src="https://github.com/user-attachments/assets/aad55245-ee01-41b9-a58c-6436141f1d5a" width="56" alt="Quạ" /> | **Quạ** | 20 | Bay nhanh, lao vào người chơi |
| <img src="https://github.com/user-attachments/assets/3a119f60-265b-4f0f-a76e-8e5a62c214ee" width="56" alt="Gà robot" /> | **Gà Robot** | 100 | Nhiều máu nhất: hạ xuống một độ cao rồi tuần tra và bắn |
| <img src="https://github.com/user-attachments/assets/36dfdc32-e23c-4e46-a6a9-d6ba3853ba99" width="56" alt="Lính Ưng" /> | **Lính Ưng** | 35 | Tinh nhuệ phe phản diện, bay vòng cung, xuất hiện nhiều từ màn 4 |

**Vũ khí** (mua ở tiệm Pi, mỗi màn mang một vũ khí, nâng cấp tối đa cấp 10)

| Vũ khí | Đạn | Giá | Sát thương/giây (cấp 0 → 10) | Đặc điểm |
| --- | --- | --- | --- | --- |
| <img src="https://github.com/user-attachments/assets/3e487873-9a3a-4f3b-b46d-14e5157828f7" width="48" alt="Súng Hạt Ngô" /><br>**Súng Hạt Ngô** | <img src="https://github.com/user-attachments/assets/ab9befd0-8b57-4b42-afb7-ce31a8f1bf77" width="40" alt="Đạn hạt ngô" /> | có sẵn | 40 → 134 | Vũ khí cơ bản, bắn đều, đạn vô hạn |
| <img src="https://github.com/user-attachments/assets/fe9c3c04-4088-4d5f-93ca-0fab6262df8b" width="48" alt="Súng Trứng Nổ" /><br>**Súng Trứng Nổ** | <img src="https://github.com/user-attachments/assets/175e82c2-9e84-4131-b30f-7e4d8de34b95" width="56" alt="Đạn trứng nổ" /> | 400 xu | 69 → 211 | Nổ diện rộng, quét cả cụm quái |
| <img src="https://github.com/user-attachments/assets/8068c798-931f-422d-8058-7d1218f2e8b1" width="48" alt="Súng Lông Vũ Tên Lửa" /><br>**Súng Lông Vũ Tên Lửa** | <img src="https://github.com/user-attachments/assets/9b9119d7-ac26-4374-87f2-8f487713977f" width="56" alt="Đạn tên lửa" /> | 900 xu | 32 → 116 | Đạn tự dẫn, bám theo quái gần nhất nên gần như không trượt |
| <img src="https://github.com/user-attachments/assets/ce32f172-f28a-4c44-ab47-fe148cea19fe" width="48" alt="Súng Lá Chanh" /><br>**Súng Lá Chanh** | <img src="https://github.com/user-attachments/assets/5300e57a-6fcf-4cb5-bcb5-65caeeb552d5" width="56" alt="Đạn lá chanh" /> | 2.000 xu | 107 → 348 | Mạnh nhất: loạt đạn dày, tốc độ cao |

**Vật phẩm** (quái rơi ra; sau khi hạ boss, xu tự bay về phía Coco)

| | Vật phẩm | Tác dụng |
| --- | --- | --- |
| <img src="https://github.com/user-attachments/assets/e003ced7-3cd4-4b44-ab83-3856c3499427" width="40" alt="Xu" /> | **Xu Vàng** | +10 xu, dùng mua và nâng cấp ở tiệm Pi |
| <img src="https://github.com/user-attachments/assets/b0ec1327-6e53-4400-a306-c36d62496375" width="40" alt="Hạt thóc" /> | **Hạt Thóc** | Hồi 20 máu |
| <img src="https://github.com/user-attachments/assets/fb6014a0-0d39-4038-aacb-08361cbde2ca" width="40" alt="Sâu đỏ" /> | **Sâu Đỏ** | Tăng tốc bắn trong khoảng 5 giây |
| <img src="https://github.com/user-attachments/assets/20ba80cc-36a1-4d39-9042-55af92ac8f77" width="40" alt="Khiên rơm" /> | **Khiên Rơm** | Chặn mọi sát thương trong khoảng 3,7 giây |
| <img src="https://github.com/user-attachments/assets/2a252025-231e-42f9-980d-85611ea3e118" width="40" alt="Ngôi sao" /> | **Ngôi Sao** | +1 cấp vũ khí trong màn (tối đa 5); khi đã tối đa thì 50% +50 EXP, 50% đổi thành 5 xu |

### 6. Ba chế độ chơi

| | Cốt truyện | Đấu Boss | Vô Tận |
| --- | --- | --- | --- |
| **Nội dung** | 5 màn tuần tự, có hội thoại và 3 kết thúc | Đấu từng boss với đầy đủ chiêu thức | 15 wave, boss ở wave 3, 6, 9, 12, 15, rồi lặp vòng mới |
| **Mở khóa** | Thắng màn trước mới mở màn sau | Thắng màn Cốt truyện tương ứng | Mở ngay từ đầu |
| **Kết thúc** | Hạ boss cuối màn | Hạ boss | Không bao giờ thắng, chơi tới khi hết máu |
| **Thưởng** | EXP, xu, điểm | EXP, xu, điểm | Mỗi vòng quái mạnh hơn (máu +30%, sát thương +15%) nhưng thưởng +20% |

Chơi lại màn hoặc boss đã thắng chỉ nhận một nửa EXP và xu. Khi thua, Coco vẫn giữ xu và EXP đã nhặt.

---

## II. Demo

Toàn bộ ảnh dưới đây chụp trực tiếp từ game (do bộ kiểm tra `./check.sh` xuất ra).

### 1. Menu và chọn màn

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/menu.png" alt="Menu" /><br><b>Menu chính</b><br>Chọn chế độ Cốt truyện, Đấu Boss, Vô Tận; mở Cửa hàng, Tùy chọn, Hướng dẫn hoặc chơi lại từ đầu.</td>
    <td align="center" width="50%"><img src="docs/images/story-select.png" alt="Chọn màn" /><br><b>Chọn màn Cốt truyện</b><br>5 màn, màn sau bị khóa cho đến khi thắng màn trước. Thẻ màn hiện tên và boss.</td>
  </tr>
</table>

### 2. Chiến đấu

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/stage2-ao-sen.png" alt="Màn 2 Ao Sen" /><br><b>Màn 2 – Ao Sen</b><br>Quái ra theo đợt, tên wave hiện giữa màn; vòng tròn trên mặt nước là vùng làm chậm.</td>
    <td align="center" width="50%"><img src="docs/images/stage4-bao-sam.png" alt="Màn 4 Bão Sấm" /><br><b>Màn 4 – Bão Sấm</b><br>Lính Ưng bay vòng cung, đạn đỏ của quái, vệt sáng báo trước rồi sét đánh xuống.</td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="docs/images/boss-warning.png" alt="Cảnh báo boss" /><br><b>Dải WARNING</b><br>3 giây báo trước khi boss xuất hiện; người chơi vẫn điều khiển bình thường. HUD hiện máu, EXP, điểm, xu, wave.</td>
    <td align="center" width="50%"><img src="docs/images/qua-sam.png" alt="Chiêu cuối Quạ Sấm" /><br><b>Chiêu cuối Quạ Sấm (phím R)</b><br>Vòng sấm lan rộng, quét sạch quái và đạn quái; boss chỉ chịu một phần sát thương.</td>
  </tr>
</table>

### 3. Năm boss

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/boss1-ga-tay.png" alt="Boss 1" /><br><b>1. Bác Gà Tây Khổng Lồ</b><br>Bắn quạt 5/7/9 viên theo độ khó.</td>
    <td align="center" width="33%"><img src="docs/images/boss2-vit-dau-dan.png" alt="Boss 2" /><br><b>2. Vịt Đầu Đàn</b><br>Thả lá sen chặn đạn, dưới 50% máu thì tách đôi.</td>
    <td align="center" width="33%"><img src="docs/images/boss3-mimi.png" alt="Boss 3" /><br><b>3. Vịt Mimi</b><br>Lượn nhanh, bắn đạn nhắm vào người chơi.</td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/boss4-tuong-ung-sam.png" alt="Boss 4" /><br><b>4. Tướng Ưng Sấm</b><br>Sét báo trước theo cột, gió đẩy; ở Đấu Boss còn lướt ra khỏi màn.</td>
    <td align="center" width="33%"><img src="docs/images/boss5-thien-ung.png" alt="Boss 5" /><br><b>5. Thiên Ưng</b><br>Đổi chiêu theo máu; giai đoạn cuối đứng yên, nhả các ô sát thương.</td>
    <td></td>
  </tr>
</table>

### 4. Đấu Boss và Vô Tận

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/boss-select.png" alt="Chọn boss" /><br><b>Đấu Boss</b><br>5 thẻ boss, boss mở khi thắng màn tương ứng.</td>
    <td align="center" width="33%"><img src="docs/images/endless-lobby.png" alt="Sảnh Vô Tận" /><br><b>Sảnh Vô Tận</b><br>15 ô wave (ô đỏ là wave boss), kỷ lục và mức tăng sức mạnh mỗi vòng.</td>
    <td align="center" width="33%"><img src="docs/images/endless-wave.png" alt="Vô Tận" /><br><b>Đang chơi Vô Tận</b><br>Quái dồn dập trên nền rừng, chơi đến khi hết máu.</td>
  </tr>
</table>

### 5. Tiệm của Pi và Cây kỹ năng

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/shop-weapons.png" alt="Tiệm Pi - Vũ khí" /><br><b>Tab Vũ Khí</b><br>Mua và chọn vũ khí; Pi chào và bình luận. Tab Nâng Cấp tăng sát thương và tốc bắn tới cấp 10.</td>
    <td align="center" width="50%"><img src="docs/images/shop-skills.png" alt="Tiệm Pi - Cây kỹ năng" /><br><b>Tab Cây Kỹ Năng</b><br>3 nhánh × 3 kỹ năng, học bằng điểm kỹ năng. Cũng mở được từ menu Tạm dừng.</td>
  </tr>
</table>

### 6. Hội thoại, kết thúc và kết quả

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/dialogue-choice.png" alt="Hội thoại" /><br><b>Hội thoại có lựa chọn</b><br>Giữa màn 3, lựa chọn của người chơi cộng điểm Lòng Dũng Cảm.</td>
    <td align="center" width="33%"><img src="docs/images/ending-forgive.png" alt="Kết thúc" /><br><b>Màn kết thúc</b><br>Ba kết thúc A, B, C; hiện điểm Lòng Dũng Cảm và số kết thúc đã mở.</td>
    <td align="center" width="33%"><img src="docs/images/result.png" alt="Kết quả" /><br><b>Màn kết quả</b><br>Điểm, EXP, xu, số quái đã hạ, lên cấp và màn vừa mở khóa. Tự vào tiệm Pi sau 3 giây.</td>
  </tr>
</table>

---

## III. Thiết kế hệ thống (UML)

Tóm tắt kiến trúc: `animation` đọc file thô (ảnh, CSV, âm thanh), `gameobject.data` biến thành định nghĩa, `GameSession` dựng thế giới và chạy ván, `userinterface` hiển thị và nhận phím, chuột. Kết quả ván ghi ngược vào `PlayerProfile` rồi lưu file. Chi tiết từng package nằm trong `README.md` của package đó.

### 1. Phân tầng package

Quy tắc: không có mũi tên ngược. `animation` không biết gì về `gameobject`; `gameobject.type` chỉ chứa enum; lõi game không vẽ giao diện (HUD, menu do `userinterface` vẽ).

```mermaid
flowchart TD
    UI["<b>userinterface</b><br/>GameFrame, GamePanel, InputManager, GameManager<br/>screen, widget"]
    MGR["<b>gameobject.manager</b><br/>GameSession, StageRunner, WaveSpawner,<br/>CollisionManager, DropManager, EventBus"]
    BOSS["<b>gameobject.boss</b><br/>Boss, 5 boss, AttackPattern"]
    EN["<b>gameobject.enemy</b><br/>Enemy, 5 loại quái"]
    HAZ["<b>gameobject.hazard</b><br/>Hazard, LotusLeaf, SlowZone, WindZone"]
    IT["<b>gameobject.item</b><br/>Item, 5 vật phẩm"]
    CORE["<b>gameobject</b> (lõi)<br/>GameObject, Character, Player,<br/>Weapon, Projectile"]
    PROF["<b>gameobject.profile</b><br/>PlayerProfile, SkillTree, SaveManager"]
    DATA["<b>gameobject.data</b><br/>GameData, các Def, GameDataLoader"]
    TYPE["<b>gameobject.type</b><br/>các enum dùng chung"]
    AN["<b>animation</b><br/>GameConfig, AssetLoader, Animator,<br/>DataLoader, AudioManager"]
    FX["<b>animation.fx</b><br/>EffectManager, ScreenShake, ScreenFlash"]
    UI --> MGR
    UI --> PROF
    UI --> FX
    UI --> AN
    MGR --> BOSS
    MGR --> EN
    MGR --> HAZ
    MGR --> IT
    MGR --> CORE
    MGR --> FX
    BOSS --> EN
    BOSS --> HAZ
    EN --> CORE
    HAZ --> CORE
    IT --> CORE
    CORE --> PROF
    PROF --> DATA
    DATA --> TYPE
    DATA --> AN
    CORE --> AN
    FX --> AN
```

### 2. Đối tượng trong game (lõi, quái, vật phẩm, vùng nguy hiểm)

Mọi vật thể kế thừa `GameObject`. `Character` thêm máu; `Player` và `Enemy` cùng kế thừa nó. Quái chỉ viết lại `move()`; vật phẩm chỉ viết lại `applyEffect()`.

```mermaid
classDiagram
direction TB

class GameObject {
    <<abstract>>
    #float x
    #float y
    #boolean isAlive
    #Animator animator
    +update() void
    +render(Graphics g) void
    +getBounds() Rectangle
    +intersects(GameObject o) boolean
}
class Character {
    <<abstract>>
    -int hp
    -int maxHp
    +takeDamage(int dmg) boolean
    +heal(int amount) void
    +getHpRatio() float
}
class Player {
    -int level
    -int exp
    -int gold
    -Weapon weapon
    -PlayerStats stats
    -SpecialSkill specialSkill
    +setMovement(int dx, int dy) void
    +requestDash() boolean
    +useSpecialSkill() boolean
    +loadFrom(PlayerProfile p) void
    +saveTo(PlayerProfile p) void
}
class Enemy {
    <<abstract>>
    -EnemyType type
    -Weapon weapon
    #move() void
    +claimReward() boolean
}
class Boss {
    <<abstract>>
    -List~BossPhase~ phases
    -List~AttackPattern~ patterns
    #moveBoss() void
}
class Item {
    <<abstract>>
    #ItemType type
    +applyEffect(Player p) void
    +attractTo(GameObject target) void
}
class Weapon {
    -int damage
    -float fireRateFrames
    -ProjectileBehavior behavior
    +shoot(float x, float y) void
    +upgrade() boolean
}
class Projectile {
    -int damage
    -int pierceLeft
    -boolean critical
    +steerToward(float tx, float ty) void
}
class Hazard {
    <<abstract>>
    -HazardState state
    +applyTo(Player p) int
}
class PlayerStats {
    +int critChancePct
    +int pierceCount
    +int dodgeChancePct
    +from(SkillTree t) PlayerStats
}

GameObject <|-- Character
GameObject <|-- Item
GameObject <|-- Weapon
GameObject <|-- Projectile
GameObject <|-- Hazard
Character <|-- Player
Character <|-- Enemy
Enemy <|-- BrainwashedChicken
Enemy <|-- SoldierDuck
Enemy <|-- Crow
Enemy <|-- RobotChicken
Enemy <|-- Eagle
Enemy <|-- Boss
Item <|-- Coin
Item <|-- Paddy
Item <|-- RedWorm
Item <|-- StrawShield
Item <|-- Star
Hazard <|-- LotusLeaf
Hazard <|-- SlowZone
Hazard <|-- WindZone
Hazard <|-- LightningStrike
Hazard <|-- DamageZone
Player *-- PlayerStats
Player o-- Weapon
Weapon ..> Projectile : tạo ra
```

### 3. Boss nhiều giai đoạn

Boss đọc danh sách giai đoạn (theo % máu) và các kiểu tấn công từ `boss_phases.csv`. Cốt truyện dùng bản nhẹ, Đấu Boss và Vô Tận dùng bản đầy đủ. Mỗi kiểu tấn công là một lớp `AttackPattern` (Strategy).

```mermaid
classDiagram
direction LR

class Enemy {
    <<abstract>>
}
class Boss {
    <<abstract>>
    #BossType bossType
    #BossMode mode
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
    +getPatterns() List~String~
}
class AttackPattern {
    <<abstract>>
    #Boss boss
    #BossContext ctx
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

### 4. Điều phối một ván chơi

`GameSession` là “thế giới” của một ván. Ba chế độ chỉ khác nhau ở `StageRunner` (Strategy), dùng chung một màn `PlayScreen`. Các sự kiện (quái chết, nhặt đồ, lên cấp) đi qua `EventBus` (Observer).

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
    -List~Projectile~ projectiles
    -List~Item~ items
    -List~Hazard~ hazards
    -StageRunner runner
    +update() void
    +renderWorld(Graphics2D g) void
    +spawnEnemy(EnemyType t, float x) Enemy
    +buildResult() StageResult
}
class StageRunner {
    <<abstract>>
    #RunnerState state
    +update() void
    #nextWave() void
    +isWon() boolean
}
class StoryRunner
class BossRunner
class EndlessRunner
class WaveSpawner {
    +loadWave(String composition, FormationType f) void
    +isWaveCleared() boolean
}
class BossEncounter {
    +add(Enemy e) void
    +isCleared() boolean
}
class CollisionManager {
    +checkAll(GameSession s) void
}
class DropManager {
    +rollEnemyDrops(Enemy e, DropContext c) List~Item~
    +rollBossRewards(BossType t) List~Item~
}
class EventBus {
    +subscribe(EventType t, GameEventListener l) void
    +publish(GameEvent e) void
}
class RewardSystem {
    +settle(StageResult r, PlayerProfile p) void
}

GameSession --> SessionConfig
GameSession *-- StageRunner
GameSession *-- CollisionManager
GameSession *-- DropManager
GameSession *-- BossEncounter
GameSession *-- EventBus
StageRunner <|-- StoryRunner
StageRunner <|-- BossRunner
StageRunner <|-- EndlessRunner
StageRunner *-- WaveSpawner
RewardSystem ..> PlayerProfile : ghi kết quả
```

**Vòng đời một ván** (`RunnerState`): Cốt truyện và Đấu Boss kết thúc ở `COMPLETE`; Vô Tận lặp wave và chỉ kết thúc khi người chơi chết.

```mermaid
stateDiagram-v2
    [*] --> INTRO
    INTRO --> WAVE_ACTIVE : tên wave phóng to 1,5 giây
    WAVE_ACTIVE --> WAVE_BREAK : hết quái của wave
    WAVE_BREAK --> WAVE_ACTIVE : còn wave thường
    WAVE_BREAK --> BOSS_WARNING : đến wave boss
    BOSS_WARNING --> BOSS_FIGHT : sau 3 giây
    BOSS_FIGHT --> BOSS_DEFEATED : hạ cả nhóm boss
    BOSS_DEFEATED --> COMPLETE : Cốt truyện và Đấu Boss
    BOSS_DEFEATED --> WAVE_BREAK : Vô Tận, sang wave kế
    WAVE_ACTIVE --> FAILED : người chơi chết
    BOSS_FIGHT --> FAILED : người chơi chết
```

**Thứ tự va chạm mỗi frame** (`CollisionManager.checkAll`): người chơi phòng thủ theo thứ tự *bất tử/lướt, khiên, né đạn, mất máu*.

```mermaid
flowchart LR
    A["1. Đạn người chơi<br/>vs lá sen"] --> B["2. Đạn người chơi<br/>vs quái và boss"]
    B --> C["3. Đạn quái<br/>vs người chơi"]
    C --> D["4. Quái chạm<br/>người chơi"]
    D --> E["5. Vùng nguy hiểm<br/>vs người chơi"]
    E --> F["6. Quạ Sấm<br/>vs quái"]
    F --> G["7. Vật phẩm<br/>vs người chơi"]
```

### 5. Hồ sơ người chơi và lưu game

Tách `PlayerProfile` (dữ liệu bền, lưu file) khỏi `Player` (đối tượng trong một ván). `Player` chép dữ liệu vào lúc bắt đầu ván và ghi ngược lại khi kết thúc, kể cả khi chết. File lưu là `save.properties` trong thư mục `~/.ga_chien/`, ghi qua tệp tạm nên không hỏng khi tắt đột ngột.

```mermaid
classDiagram
direction TB

class Saveable {
    <<interface>>
    +toProperties(Properties p, String prefix) void
    +fromProperties(Properties p, String prefix) void
}
class PlayerProfile {
    -int level
    -int exp
    -int gold
    -Set~Integer~ clearedStages
    -Set~BossType~ clearedBosses
    -int endlessBestWave
    +isStageUnlocked(int id) boolean
    +isBossUnlocked(BossType t) boolean
    +spendGold(int amount) void
}
class SkillTree {
    +learn(SkillType t, int playerLevel) boolean
    +getAvailablePoints(int playerLevel) int
}
class WeaponInventory {
    +buyWeapon(WeaponType t, int gold) int
    +upgradeWeapon(WeaponType t, int gold) int
    +selectWeapon(WeaponType t) void
}
class StoryProgress {
    -int courage
    +answer(String id, String result, int delta) void
    +computeEnding() EndingType
}
class Settings {
    -Difficulty difficulty
    -int musicVolume
    -int sfxVolume
}
class SaveManager {
    +load() PlayerProfile
    +save(PlayerProfile p) void
    +backupToOld() Path
}

PlayerProfile ..|> Saveable
SkillTree ..|> Saveable
WeaponInventory ..|> Saveable
StoryProgress ..|> Saveable
Settings ..|> Saveable
PlayerProfile *-- SkillTree
PlayerProfile *-- WeaponInventory
PlayerProfile *-- StoryProgress
PlayerProfile *-- Settings
SaveManager ..> PlayerProfile : lưu và nạp
```

### 6. Giao diện và chuyển màn hình

Mô hình **State**: mỗi giao diện là một `Screen`. `GamePanel` chỉ chạy vòng lặp 80 FPS và chuyển phím, chuột vào `GameManager`. Pause, Cây kỹ năng, hộp xác nhận là *overlay* xếp lên màn bên dưới; màn dưới vẫn được vẽ nhưng không cập nhật.

```mermaid
classDiagram
direction LR

class GamePanel {
    -InputManager input
    +run() void
}
class InputManager {
    +getMoveX() int
    +getMoveY() int
    +consumePressed(int code) boolean
    +consumeClick() boolean
}
class GameManager {
    -Screen current
    -Deque~Screen~ overlays
    -PlayerProfile profile
    -GameSession session
    +requestChange(ScreenId id, Object params) void
    +pushOverlay(ScreenId id) void
    +startStory(int stageId) void
    +saveNow() void
}
class Screen {
    <<abstract>>
    +onEnter(Object params) void
    +update(InputManager in) void
    +render(Graphics2D g) void
}

GamePanel *-- InputManager
GamePanel --> GameManager
GameManager --> Screen
Screen <|-- LoadingScreen
Screen <|-- MenuScreen
Screen <|-- OptionsScreen
Screen <|-- StorySelectScreen
Screen <|-- BossSelectScreen
Screen <|-- EndlessLobbyScreen
Screen <|-- DialogueScreen
Screen <|-- PlayScreen
Screen <|-- PauseScreen
Screen <|-- SkillTreeScreen
Screen <|-- ResultScreen
Screen <|-- GameOverScreen
Screen <|-- ShopScreen
Screen <|-- EndingScreen
Screen <|-- HowToPlayScreen
```

**Chuyển giao diện:** chuyển màn chỉ thực hiện ở cuối frame; mỗi lần chuyển đều xóa trạng thái phím, chuột để cú bấm cũ không rơi trúng nút ở màn mới.

```mermaid
stateDiagram-v2
    [*] --> LOADING
    LOADING --> MENU : nạp xong
    MENU --> STORY_SELECT : Cốt truyện
    MENU --> BOSS_SELECT : Đấu Boss
    MENU --> ENDLESS_LOBBY : Vô Tận
    MENU --> SHOP : Cửa hàng
    MENU --> OPTIONS : Tùy chọn
    MENU --> HOW_TO_PLAY : Hướng dẫn
    STORY_SELECT --> DIALOGUE : thoại đầu màn chưa xem
    STORY_SELECT --> PLAY : thoại đã xem
    BOSS_SELECT --> PLAY : chọn boss đã mở
    ENDLESS_LOBBY --> PLAY : Bắt đầu
    DIALOGUE --> PLAY : hết thoại trước màn
    PLAY --> PAUSE : P hoặc Esc
    PAUSE --> PLAY : Tiếp tục
    PAUSE --> SKILL_TREE : Cây kỹ năng
    SKILL_TREE --> PAUSE : Quay lại
    PAUSE --> MENU : Thoát về menu
    PLAY --> DIALOGUE : thắng màn, thoại cuối màn
    DIALOGUE --> ENDING : sau màn 5
    DIALOGUE --> RESULT : sau màn 1 đến 4
    ENDING --> RESULT
    PLAY --> RESULT : thắng Đấu Boss
    PLAY --> GAME_OVER : Player hết máu
    RESULT --> SHOP : vào tiệm Pi
    RESULT --> MENU : Về menu
    GAME_OVER --> PLAY : Chơi lại
    GAME_OVER --> MENU : Về menu
    SHOP --> DIALOGUE : Tiếp tục chiến đấu
    SHOP --> MENU : Về menu
```

### 7. Luồng dữ liệu và hình ảnh

Thêm số liệu hoặc sprite mới chỉ cần sửa CSV. Ví dụ thêm một loại quái = một dòng trong `enemies.csv`, `enemy_drops.csv`, `animations.csv` và một lớp con của `Enemy`.

```mermaid
flowchart LR
    CSV["res/data/*.csv, rules.properties"] --> DL["DataLoader<br/>readCsv, readProperties"]
    DL --> GL["GameDataLoader<br/>parse và validate"]
    GL --> GD["GameData (Singleton)"]
    GD --> F1["EnemyFactory, ItemFactory,<br/>AttackPatternFactory"]
    GD --> F2["Weapon, SkillTree,<br/>DropManager, StageRunner"]
    ANI["animations.csv"] --> SC["SpriteCatalog"]
    SC --> AL["AssetLoader<br/>cắt khung, trim, scale, cache"]
    AL --> AN["Animator"]
    AN --> OBJ["GameObject.render"]
    BG["backgrounds.csv"] --> SB["ScrollingBackground"]
```

### 8. Mẫu thiết kế và kỹ thuật OOP

| Kỹ thuật | Nơi dùng |
| --- | --- |
| **Kế thừa, đa hình** | `GameObject → Character → Player / Enemy → 5 quái, Boss`; `Item.applyEffect()`, `AttackPattern.update()` |
| **Trừu tượng, interface** | `GameObject`, `Enemy`, `Boss`, `Item`, `Hazard`, `StageRunner`, `Screen`; `Saveable`, `BossContext`, `GameEventListener` |
| **Đóng gói** | Hồ sơ chỉ đổi qua hàm có kiểm tra (`spendGold`, `learn`, `buyWeapon`); Player đổi máu qua `takeDamage()`, `heal()` |
| **Singleton** | `GameManager`, `GameData`, `AudioManager` |
| **Factory** | `EnemyFactory`, `ItemFactory`, `BossFactory`, `AttackPatternFactory`, `FormationFactory` |
| **State** | `Screen`, `RunnerState`, `HazardState`, `BossPhase` |
| **Strategy** | `StageRunner` (3 chế độ), `AttackPattern` (kiểu tấn công boss) |
| **Template Method** | `Enemy.update()`, `Boss.move()`, `Hazard.update()`, `StageRunner.update()` |
| **Observer** | `EventBus` và `GameEventListener` |
| **Khác** | Enum, overloading, Collections, ngoại lệ tự tạo (`NotEnoughCoinException`), File I/O (CSV, properties) |

---

## IV. Cài đặt và chạy

**Yêu cầu:** Java 17 trở lên (chỉ dùng JDK, không cần thư viện ngoài).

```bash
# Linux / macOS (chạy từ thư mục gốc, nơi có thư mục res/)
./run.sh

# Windows
run.bat

# Kiểm tra tự động, không mở cửa sổ: nạp dữ liệu, vũ khí, kỹ năng, lưu game, cân bằng
./check.sh
```

`check.sh` chạy hơn 400 kiểm tra và xuất ảnh chụp các màn hình ra `out/screens/` (nguồn của các ảnh ở mục Demo). Hai script chạy game với `-Dgachien.dev=true` nên có thêm phím thử; bỏ cờ này khi muốn chạy bản chơi thật.

**Cấu trúc thư mục**

```
Ga-chien/
├── src/
│   ├── animation/       nạp ảnh, đọc CSV, animation, âm thanh, hiệu ứng (fx)
│   ├── gameobject/      lõi game: Player, enemy, boss, item, hazard, manager, profile, data, type
│   └── userinterface/   GameManager, các Screen, widget (HUD, nút, hộp thoại)
├── res/                 sprites, backgrounds, audio, portraits, data (CSV, rules, hội thoại)
├── tools/               HealthCheck, các bộ kiểm tra B4 đến B9, BalanceSim (bot đo cân bằng)
├── docs/images/         ảnh demo trong README
├── run.sh, run.bat      biên dịch và chạy game
└── check.sh             kiểm tra sức khỏe dự án
```

Muốn chỉnh cân bằng (máu quái, sát thương vũ khí, giá cửa hàng, thành phần wave) chỉ cần sửa các file trong `res/data/`; code không cần đổi.
