package gameobject.manager;

/** Bên muốn được báo khi có sự kiện (Observer): HUD, âm thanh, hệ thống thưởng... */
public interface GameEventListener {
    void onEvent(GameEvent e);
}
