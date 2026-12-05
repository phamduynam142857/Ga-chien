package gameobject.manager;

import gameobject.type.EventType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Kênh phát sự kiện của một ván. publish() gọi các listener ngay lập tức, theo thứ tự đăng ký. */
public class EventBus {

    private final Map<EventType, List<GameEventListener>> listeners = new EnumMap<>(EventType.class);

    public void subscribe(EventType type, GameEventListener l) {
        listeners.computeIfAbsent(type, k -> new ArrayList<>()).add(l);
    }

    public void publish(GameEvent e) {
        List<GameEventListener> list = listeners.get(e.type());
        if (list == null) return;
        for (GameEventListener l : new ArrayList<>(list)) l.onEvent(e);   // sao chép để listener được phép đăng ký thêm
    }

    public void publish(EventType type, Object source, int value) { publish(new GameEvent(type, source, value)); }
}
