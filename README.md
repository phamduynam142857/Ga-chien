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
* **Vũ khí:** Hạt Ngô (đạn thường vô hạn), Trứng Nổ (bom diện rộng), Tia Gáy (sóng âm xuyên), Lông Vũ Tên Lửa (tự dẫn), Lá Chanh.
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
