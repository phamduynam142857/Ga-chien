package gameobject;

/** Hành vi đặc biệt của đạn theo loại vũ khí (xem WeaponType). CollisionManager xử lý theo giá trị này. */
public enum ProjectileBehavior {
    NORMAL,      // trúng là biến mất
    EXPLOSIVE,   // trúng thì nổ, gây sát thương diện rộng (Trứng Nổ)
    PIERCING,    // xuyên qua kẻ địch, mỗi kẻ địch trúng 1 lần (Tia Gáy)
    HOMING       // tự dẫn về kẻ địch gần nhất (Lông Vũ Tên Lửa)
}
