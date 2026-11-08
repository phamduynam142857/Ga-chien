package gameobject.manager;

/** Trạng thái của game (State pattern). Sẽ bổ sung MENU, SHOP, STORY... khi làm các màn hình tương ứng. */
public enum GameState {
    PLAYING,
    PAUSED,
    GAME_OVER
}
