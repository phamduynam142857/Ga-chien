package gameobject.type;

/** Các sự kiện trong ván (EventBus). */
public enum EventType {
    ENEMY_KILLED,
    BOSS_PHASE_CHANGED,
    BOSS_DEFEATED,
    ITEM_COLLECTED,
    PLAYER_DAMAGED,
    PLAYER_LEVEL_UP,
    WAVE_STARTED,
    WAVE_CLEARED,
    SKILL_LEARNED,
    PLAYER_SHOT
}
