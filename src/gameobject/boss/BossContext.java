package gameobject.boss;

import gameobject.Player;
import gameobject.Projectile;
import gameobject.data.StatScale;
import gameobject.enemy.Enemy;
import gameobject.hazard.Hazard;
import gameobject.type.Difficulty;
import gameobject.type.EnemyType;
import gameobject.type.EventType;
import java.util.List;

/**
 * Những gì boss và các kiểu tấn công được phép làm với thế giới của ván (GameSession cài đặt).
 * Boss không giữ tham chiếu GameSession: lớp này là ranh giới giữa boss và phần còn lại của lõi game.
 */
public interface BossContext {

    Player getPlayer();

    StatScale getStatScale();

    Difficulty getDifficulty();

    /** Sinh một quái thường rơi từ phía trên màn hình (quái hộ tống, Gà tẩy não mở màn). Có thưởng và rơi đồ như quái thường. */
    Enemy spawnMinion(EnemyType type, float x);

    /** Thêm thành viên của trận boss: trận chỉ thắng khi mọi thành viên đã chết (và chuỗi đang chờ đã hết). */
    void spawnEncounterMember(Enemy e);

    /** Boss chính tách ra thành quái khác: bỏ khỏi thế hệ hiện tại (không tính là bị hạ, không thưởng). */
    void retireMember(Enemy e);

    /** Xếp hàng chuỗi quái nhỏ: mỗi bước sinh ra khi nhóm trước đã bị hạ hết. */
    void queueChain(List<ChainStep> steps);

    void spawnHazard(Hazard h);

    List<Hazard> getHazards();

    void spawnProjectiles(List<Projectile> list);

    void shake(int frames);

    /** Chớp sáng toàn màn hình (đổi phase). */
    void flash(int frames);

    void publish(EventType type, Object source, int value);
}
