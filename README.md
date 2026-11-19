# Gà Chiến: Hành Trình Giành Lại Trái Tim

## I. Tổng quan

### 1. Tóm tắt
* **Thể loại:** Bắn súng cuộn dọc 2D (shoot ’em up) kết hợp RPG nhẹ (cày EXP, nâng cấp).
* **Người chơi:** 1 người, mọi lứa tuổi, phong cách hài hước dễ thương.
* **Mục tiêu:** Vượt 5 màn, hạ các boss, đánh bại kẻ cướp mất người mình yêu.

### 2. Cốt truyện
#### Dàn nhân vật chính

<table>
  <tr>
    <th align="center" width="260">Coco</th>
    <th align="center" width="260">Mimi</th>
    <th align="center" width="260">Sư phụ Cựa Sắt</th>
  </tr>
  <tr>
    <td align="center" width="260">
      <img src="https://github.com/user-attachments/assets/32664089-384d-4522-a8df-1cb5a49e0365" width="110" height="110" alt="Coco" />
    </td>
    <td align="center" width="260">
      <img src="https://github.com/user-attachments/assets/32664089-384d-4522-a8df-1cb5a49e0365" width="110" height="110" alt="Mimi" />
    </td>
    <td align="center" width="260">
      <img src="https://github.com/user-attachments/assets/32664089-384d-4522-a8df-1cb5a49e0365" width="110" height="110" alt="Sư phụ Cựa Sắt" />
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="260">
      <b>Gà trống nhỏ</b><br>
      Nhát nhưng gáy to, quyết tâm luyện tập để mạnh hơn
    </td>
    <td align="center" valign="top" width="260">
      <b>Cô vịt</b><br>
      Người Coco thầm thương, bị cuốn vào kế hoạch của Thiên Ưng
    </td>
    <td align="center" valign="top" width="260">
      <b>Gà chọi huyền thoại</b><br>
      Người thầy hướng dẫn Coco rèn luyện
    </td>
  </tr>
</table>

<table>
  <tr>
    <th align="center" width="260">Pi</th>
    <th align="center" width="260">Thiên Ưng</th>
  </tr>
  <tr>
    <td align="center" width="260">
      <img src="https://github.com/user-attachments/assets/32664089-384d-4522-a8df-1cb5a49e0365" width="110" height="110" alt="Pi" />
    </td>
    <td align="center" width="260">
      <img src="https://github.com/user-attachments/assets/32664089-384d-4522-a8df-1cb5a49e0365" width="110" height="110" alt="Thiên Ưng" />
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="260">
      <b>Gà con</b><br>
      Quản lý cửa hàng mua đồ & nâng cấp cuối màn
    </td>
    <td align="center" valign="top" width="260">
      <b>Đại bàng thép</b><br>
      Phản diện chính, dã tâm chiếm nông trại
    </td>
  </tr>
</table>

* **Khởi đầu:** Ở lễ hội mùa gặt, Thiên Ưng xuất hiện và Mimi bỏ đi theo ông ta vì “Coco không bay được”. Coco quyết tâm luyện tập, cày cấp để mạnh hơn.
* **Diễn biến:** Gà trong nông trại bị tẩy não thành lính của Thiên Ưng → Coco đi qua nhiều vùng đất và lên cấp → gặp lại Mimi (bị lợi dụng, phải đánh Coco) → phát hiện Thiên Ưng chỉ muốn chiếm nông trại → trận cuối ở Tổ Đại Bàng, mục tiêu đổi thành “bảo vệ nông trại và cứu Mimi”.
* **3 kết thúc** (tùy lựa chọn thoại và điểm Lòng Dũng Cảm):
  * **A – Tha thứ:** Cùng xây lại nông trại.
  * **B – Ra đi:** Mở cho phần 2.
  * **C – Trả thù:** Kết thúc xấu.

### 3. Lối chơi
* **Điều khiển:** `WASD` / phím mũi tên để di chuyển, `Space` bắn, `Q` / `E` đổi vũ khí, `R` kỹ năng đặc biệt, `P` / `Esc` tạm dừng.
* **Cơ chế:** Quái ra theo đợt, hết đợt thì tới boss; có thanh máu; giết quái nhận EXP, điểm, xu; hết màn vào cửa hàng của Pi để mua đồ, nâng cấp.
* **Lên cấp:** Tối đa cấp 30, mỗi 3 cấp được 1 điểm kỹ năng. Cây kỹ năng 3 nhánh: **Cựa Sắt** (sát thương), **Cánh Gió** (tốc độ, né), **Trứng Vàng** (hỗ trợ).

### 4. Các màn chơi
Mỗi màn gồm 3 đợt quái thường rồi đến boss, độ khó tăng dần:

| Màn | Tên | Boss | Điểm đặc biệt |
| --- | --- | --- | --- |
| 1 | Sân Nông Trại | Bác Gà Tây Khổng Lồ | Màn hướng dẫn |
| 2 | Ao Sen | Vịt Đầu Đàn | Lá sen che đạn, nước làm chậm |
| 3 | Thành Phố Trên Mây | Vịt Mimi (mini-boss) | Có đoạn thoại chọn lựa |
| 4 | Bão Sấm | Tướng Ưng Sấm | Sét ngẫu nhiên, gió đẩy |
| 5 | Tổ Đại Bàng | Thiên Ưng | Boss đổi chiêu theo lượng máu |

### 5. Kẻ địch, vũ khí, vật phẩm
* **Quái thường:** Gà bị tẩy não, Vịt lính, Quạ, Gà robot, Lính Ưng.

#### Vũ khí & Đạn tương ứng

<table>
  <tr>
    <th align="center" width="250">Hạt Ngô (Vũ khí)</th>
    <th align="center" width="250">Đạn Hạt Ngô</th>
    <th align="center" width="250">Trứng Nổ (Vũ khí)</th>
  </tr>
  <tr>
    <td align="center" width="250">
      <img width="128" height="128" alt="súng bắn hạt ngô" src="https://github.com/user-attachments/assets/3e487873-9a3a-4f3b-b46d-14e5157828f7" />
    </td>
    <td align="center" width="250">
      <img width="64" height="64" alt="Hạt ngô" src="https://github.com/user-attachments/assets/ab9befd0-8b57-4b42-afb7-ce31a8f1bf77" />
    </td>
    <td align="center" width="250">
      <img width="42" height="41" alt="Bắn trứng" src="https://github.com/user-attachments/assets/fe9c3c04-4088-4d5f-93ca-0fab6262df8b" />
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="250">
      <b>Hạt Ngô</b><br>
      Vũ khí cơ bản, bắn ổn định
    </td>
    <td align="center" valign="top" width="250">
      <b>Đạn thường vô hạn</b><br>
      Bắn liên tục, không tốn tài nguyên đạn
    </td>
    <td align="center" valign="top" width="250">
      <b>Trứng Nổ</b><br>
      Phóng trứng nổ gây sát thương vùng
    </td>
  </tr>
</table>

<table>
  <tr>
    <th align="center" width="250">Đạn Trứng Nổ</th>
    <th align="center" width="250">Lông Vũ Tên Lửa (Vũ khí)</th>
    <th align="center" width="250">Đạn Lông Vũ Tên Lửa</th>
  </tr>
  <tr>
    <td align="center" width="250">
      <img width="64" height="32" alt="Trứng nổ" src="https://github.com/user-attachments/assets/175e82c2-9e84-4131-b30f-7e4d8de34b95" />
    </td>
    <td align="center" width="250">
      <img width="128" height="128" alt="Bắn tên lửa" src="https://github.com/user-attachments/assets/8068c798-931f-422d-8058-7d1218f2e8b1" />
    </td>
    <td align="center" width="250">
      <img width="64" height="32" alt="Tên lửa" src="https://github.com/user-attachments/assets/9b9119d7-ac26-4374-87f2-8f487713977f" />
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="250">
      <b>Bom diện rộng</b><br>
      Nổ lan trúng nhiều kẻ địch cùng lúc
    </td>
    <td align="center" valign="top" width="250">
      <b>Lông Vũ Tên Lửa</b><br>
      Phóng loạt lông vũ tốc độ cao
    </td>
    <td align="center" valign="top" width="250">
      <b>Đạn tự dẫn</b><br>
      Tự bám theo và lao vào mục tiêu
    </td>
  </tr>
</table>

<table>
  <tr>
    <th align="center" width="250">Lá Chanh (Vũ khí)</th>
    <th align="center" width="250">Đạn Lá Chanh</th>
  </tr>
  <tr>
    <td align="center" width="250">
      <img width="128" height="128" alt="súng bắn lá chanh" src="https://github.com/user-attachments/assets/ce32f172-f28a-4c44-ab47-fe148cea19fe" />
    </td>
    <td align="center" width="250">
      <img width="64" height="32" alt="Lá chanh" src="https://github.com/user-attachments/assets/5300e57a-6fcf-4cb5-bcb5-65caeeb552d5" />
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="250">
      <b>Lá Chanh</b><br>
      Vũ khí đặc trưng đậm chất dân gian
    </td>
    <td align="center" valign="top" width="250">
      <b>Đạn Lá Chanh</b><br>
      <i>(Điền hiệu ứng đạn lá chanh của bạn tại đây)</i>
    </td>
  </tr>
</table>

* **Vật phẩm:** Hạt thóc (hồi máu), Khiên Rơm, Sâu Đỏ (tăng tốc bắn), Xu Vàng, Ngôi sao (tăng cấp đạn).

### 6. Tùy chọn trong game
* **Độ khó:** Dễ / Thường / Khó.
* **Chế độ:** Theo cốt truyện, có thêm màn Vô tận, Đấu Boss để thu thập xu, kinh nghiệm.
* **Loại gà:** Một loại gà (gà Coco).

## II. Các giao diện và màn chơi chính

### 1. Menu trò chơi
*(Thêm ảnh / mô tả giao diện menu tại đây)*

### 2. Một số màn chơi
*(Thêm ảnh / mô tả các màn chơi tại đây)*

### 3. Giao diện chiến thắng và kết thúc game
*(Thêm ảnh / mô tả màn hình chiến thắng và các kết thúc tại đây)*
