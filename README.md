# Gà chiến: Hành trình dành lại trái tym

I. Cấu trúc game:<br><br>
<img width="1024" height="459" alt="image" src="https://github.com/user-attachments/assets/6eeb6ed9-8e08-4567-9192-fc9630001c8d" />


II. Giao diện (interface):
1. GameFrame:<br>
   Tọa độ, kích thước màn hình game<br>
   Chứa đối tượng gamePanel để vẽ màn hình game<br>
2. GamePanel:<br>
   Cập nhật (thông qua InputManager để thay đổi màn hình chơi game)<br>
   Vẽ màn hình<br>
3. InputManager:<br>
   Quản lý tương tác giữa người dùng và game<br>
link các phần trong giao diện: https://github.com/phamduynam142857/Ga-chien/tree/main/src/userinterface

III. Quản lý đối tượng (objectmanager):<br><br>
<img width="411" height="469" alt="image" src="https://github.com/user-attachments/assets/7bc7b7ca-4d9d-4769-90cf-9ecf13f6e527" />

1. Đối tượng chính:<br>
&nbsp;&nbsp;&nbsp;&nbsp;Người chơi: Gà Coco<br>
&nbsp;&nbsp;&nbsp;&nbsp;Quái:<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Quái thường:<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Gà bị tẩy não (brainwashedChicken)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Vịt lính (soldierDuck)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Gà Robot (robotChicken)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Lính ưng (eagle)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Boss:<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Bác gà tây khổng lồ (boos1)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Vịt đầu đàn (boss2)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Vịt Mimi (boss3)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Tướng ưng sấm (boss4)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Thiên ưng (finalBoss)<br>
&nbsp;&nbsp;&nbsp;&nbsp;Vũ khí:<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Hạt ngô (popcorn)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Trứng nổ (bombEgg)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Tia gáy (sonicBeam)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Lông vũ tên lửa (rocketFeather)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Chiêu cuối (Ultimate)<br>
&nbsp;&nbsp;&nbsp;&nbsp;Vật phẩm:<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Thóc (paddy)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Khiên rơm (strawShield)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Sâu đỏ (redWorm)<br>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;Xu, ngôi sao (coin, star)<br>
2. Màn chơi:<br>
Quản lý mỗi màn chơi sẽ có:<br>
&nbsp;&nbsp;&nbsp;&nbsp;Giao diện<br>
&nbsp;&nbsp;&nbsp;&nbsp;Thời gian các đợt quái tấn công<br>
&nbsp;&nbsp;&nbsp;&nbsp;Boss<br>
&nbsp;&nbsp;&nbsp;&nbsp;Chế độ rơi vật phẩm<br>
&nbsp;&nbsp;&nbsp;&nbsp;Kết thúc<br>
&nbsp;&nbsp;&nbsp;&nbsp;Điểm<br>
&nbsp;&nbsp;&nbsp;&nbsp;Kinh nghiệm<br>
&nbsp;&nbsp;&nbsp;&nbsp;Thưởng<br>
&nbsp;&nbsp;&nbsp;&nbsp;Chiến thắng<br>
3. Cửa hàng:<br>
&nbsp;&nbsp;&nbsp;&nbsp;Giao diện<br>
&nbsp;&nbsp;&nbsp;&nbsp;Vật phẩm<br>
&nbsp;&nbsp;&nbsp;&nbsp;Quản lý thanh toán<br>
&nbsp;&nbsp;&nbsp;&nbsp;Nâng cấp<br>
