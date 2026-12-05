package gameobject.type;

/** Lúc nào boss của wave Vô tận gọi thêm quái hộ tống (cột escort trong endless_waves.csv). */
public enum EscortTiming {
    NONE,
    /** Ngay khi boss vào trận. */
    START,
    /** Khi boss còn không quá endless_escort_half_pct % máu. */
    HALF,
    /** Cả hai lúc. */
    START_HALF;

    public boolean atStart() { return this == START || this == START_HALF; }

    public boolean atHalf() { return this == HALF || this == START_HALF; }
}
