package EventBus;

import java.util.ArrayList;
import java.util.List;

public class GameEventBus {

    public interface GameEventListener {
        void onEvent(String eventType, Object data);
    }

    private static final List<GameEventListener> listeners = new ArrayList<>();

    public static void register(GameEventListener listener) {
        listeners.add(listener);
    }

    public static void notify(String eventType, Object data) {
        for (GameEventListener l : listeners) {
            l.onEvent(eventType, data);
        }
    }
}
