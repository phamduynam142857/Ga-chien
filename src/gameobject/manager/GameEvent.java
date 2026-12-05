package gameobject.manager;

import gameobject.type.EventType;

/** Một sự kiện trong ván: loại, đối tượng gây ra (Enemy, Item...), và một số kèm theo (sát thương, giá trị...). */
public record GameEvent(EventType type, Object source, int value) { }
