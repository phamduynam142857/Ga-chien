# Gà chiến: Hành trình dành lại trái tym

I. Cấu trúc game:<br>
<img width="512" height="226" alt="image" src="https://github.com/user-attachments/assets/b6e5b1d0-55bd-475a-934e-9da3dc21255b" />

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

III. Quản lý đối tượng (objectmanager):
1. Đối tượng chính:<br>
   &nbsp;&nbsp;&nbsp;&nbsp;Người chơi: Gà Coco<br>
   &nbsp;&nbsp;&nbsp;&nbsp;Quái:<br>
         &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;>Quái thường:<br>
                     &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;****Gà bị tẩy não (brainwashedChicken)<br>
                     Vịt lính (soldierDuck)<br>
                     Gà Robot (robotChicken)<br>
                     Lính ưng (eagle)<br>
         &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;>Boss:<br>
               Bác gà tây khổng lồ (boos1)<br>
               Vịt đầu đàn (boss2)<br>
               Vịt Mimi (boss3)<br>
               Tướng ưng sấm (boss4)<br>
               Thiên ưng (finalBoss)<br>
   &nbsp;&nbsp;&nbsp;&nbsp;>Vũ khí:<br>
         Hạt ngô (popcorn)<br>
         Trứng nổ (bombEgg)<br>
         Tia gáy (sonicBeam)<br>
         Lông vũ tên lửa (rocketFeather)<br>
         Chiêu cuối (Ultimate)<br>
   &nbsp;&nbsp;&nbsp;&nbsp;>Vật phẩm:<br>
            Thóc (paddy)<br>
            Khiên rơm (strawShield)<br>
            Sâu đỏ (redWorm)<br>
            Xu, ngôi sao (coin, star)<br>
2. Màn chơi:<br>
Quản lý mỗi màn chơi sẽ có:<br>
   Giao diện<br>
   Thời gian các đợt quái tấn công<br>
   Boss<br>
   Chế độ rơi vật phẩm<br>
   Kết thúc<br>
   Điểm<br>
   Kinh nghiệm<br>
   Thưởng<br>
   Chiến thắng<br>
3. Cửa hàng:<br>
Giao diện<br>
Vật phẩm<br>
Quản lý thanh toán<br>
Nâng cấp<br>
