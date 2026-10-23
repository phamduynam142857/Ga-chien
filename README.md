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
1. Đối tượng chính:
   Người chơi: Gà Coco
   Quái:
         Quái thường:
                     Gà bị tẩy não (brainwashedChicken)
                     Vịt lính (soldierDuck)
                     Gà Robot (robotChicken)
                     Lính ưng (eagle)
         Boss:
               Bác gà tây khổng lồ (boos1)
               Vịt đầu đàn (boss2)
               Vịt Mimi (boss3)
               Tướng ưng sấm (boss4)
               Thiên ưng (finalBoss)  
