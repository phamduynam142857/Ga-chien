package gameobject.manager;

import gameobject.enemy.Enemy;
import gameobject.type.EnemyType;
import gameobject.type.FormationType;
import java.util.ArrayList;
import java.util.List;

/**
 * Biến chuỗi thành phần quái của một wave (ví dụ "4V+4Q": 4 Vịt lính rồi 4 Quạ) thành các lần sinh quái theo đội hình.
 * Chữ cái: G Gà tẩy não, V Vịt lính, Q Quạ, R Gà Robot, U Lính Ưng. Lính Ưng luôn xuất phát từ hai góc trên (luân phiên trái/phải).
 * Không sinh thêm khi số quái đang sống đã chạm giới hạn (max_enemies_on_screen): phần còn lại chờ trong hàng đợi.
 */
public class WaveSpawner {

    private record Task(EnemyType type, float x, int delay) { }

    private static final float EAGLE_LEFT_X = 20f;
    private static final float EAGLE_RIGHT_X = 890f;

    private final List<Task> pending = new ArrayList<>();
    private int timer = 0;
    private int total = 0;

    /** Chuỗi thành phần -> danh sách loại quái theo thứ tự. Ném IllegalArgumentException nếu sai định dạng. */
    public static List<EnemyType> parseComposition(String composition) {
        List<EnemyType> out = new ArrayList<>();
        for (String part : composition.split("\\+")) {
            String p = part.trim();
            if (p.length() < 2) throw new IllegalArgumentException("Thành phần quái sai: '" + composition + "'");
            int n = Integer.parseInt(p.substring(0, p.length() - 1));
            EnemyType t = typeOf(p.charAt(p.length() - 1));
            for (int i = 0; i < n; i++) out.add(t);
        }
        return out;
    }

    private static EnemyType typeOf(char c) {
        return switch (c) {
            case 'G' -> EnemyType.BRAINWASHED_CHICKEN;
            case 'V' -> EnemyType.SOLDIER_DUCK;
            case 'Q' -> EnemyType.CROW;
            case 'R' -> EnemyType.ROBOT_CHICKEN;
            case 'U' -> EnemyType.EAGLE;
            default -> throw new IllegalArgumentException("Ký hiệu quái không hợp lệ: " + c);
        };
    }

    /** Nạp một wave mới (xóa hàng đợi cũ). */
    public void loadWave(String composition, FormationType formation) {
        pending.clear();
        timer = 0;
        List<EnemyType> types = parseComposition(composition);
        total = types.size();
        List<FormationFactory.Slot> slots = FormationFactory.slots(formation, types.size());
        int eagleCount = 0;
        for (int i = 0; i < types.size(); i++) {
            EnemyType t = types.get(i);
            float x = slots.get(i).x();
            if (t == EnemyType.EAGLE) x = (eagleCount++ % 2 == 0) ? EAGLE_LEFT_X : EAGLE_RIGHT_X;
            pending.add(new Task(t, x, slots.get(i).delay()));
        }
    }

    /** Mỗi frame: sinh các quái đã đến giờ, miễn là chưa chạm giới hạn quái cùng lúc. */
    public void update(GameSession session, int aliveLimit) {
        timer++;
        for (int i = 0; i < pending.size(); ) {
            Task task = pending.get(i);
            if (task.delay() > timer) { i++; continue; }
            if (countAlive(session) >= aliveLimit) break;          // đầy: chờ chỗ trống
            session.spawnEnemy(task.type(), task.x());
            pending.remove(i);
        }
    }

    private static int countAlive(GameSession session) {
        int n = 0;
        for (Enemy e : session.getEnemies()) if (e.isAlive()) n++;
        return n;
    }

    /** Bỏ hàng đợi còn lại (hết trận boss thì quái hộ tống chưa kịp sinh không sinh nữa). */
    public void clear() { pending.clear(); total = 0; }

    public boolean isDone() { return pending.isEmpty(); }

    public int getRemaining() { return pending.size(); }

    public int getTotal() { return total; }
}
