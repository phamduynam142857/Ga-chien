package gameobject.enemy;

/** Các loại quái (dùng cho EnemyFactory), gồm quái thường và boss. */
public enum EnemyType {
    // ----- Quái thường -----
    BRAINWASHED_CHICKEN,   // Gà bị tẩy não
    SOLDIER_DUCK,          // Vịt lính
    CROW,                  // Quạ
    ROBOT_CHICKEN,         // Gà robot
    EAGLE,                 // Lính Ưng

    // ----- Boss -----
    GIANT_TURKEY_BOSS,     // Bác gà tây khổng lồ (Boss 1)
    DUCK_LEADER_BOSS,      // Vịt đầu đàn (Boss 2)
    MIMI_DUCK_BOSS,        // Vịt Mimi (Boss 3)
    THUNDER_EAGLE_BOSS,    // Tướng ưng sấm (Boss 4)
    SKY_EAGLE_FINAL_BOSS   // Thiên ưng (Final Boss)
}
