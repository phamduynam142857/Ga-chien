package gameobject.manager;

/** Các trạng thái của một ván (xem PIPELINE mục 5). */
public enum RunnerState {
    INTRO,          // hiện tên màn
    WAVE_ACTIVE,    // đang sinh và đánh quái của một wave
    WAVE_BREAK,     // nghỉ giữa các wave để nhặt đồ
    BOSS_WARNING,   // dải WARNING, người chơi vẫn điều khiển, chưa sinh quái
    BOSS_FIGHT,
    BOSS_DEFEATED,  // phát thưởng, hút xu
    COMPLETE,       // thắng
    FAILED          // người chơi chết
}
