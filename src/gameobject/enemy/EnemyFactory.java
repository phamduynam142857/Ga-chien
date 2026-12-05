package gameobject.enemy;

import gameobject.GameObject;
import gameobject.data.BossDef;
import gameobject.data.StatScale;
import gameobject.type.EnemyType;

/** Nhà máy tạo quái theo loại. Quái luôn xuất hiện ngay phía trên mép màn hình. */
public final class EnemyFactory {

    private EnemyFactory() { }

    /** Tạo quái tại cột x (góc trái), phía trên màn hình, với hệ số độ khó/chu kỳ và mục tiêu để nhắm. */
    public static Enemy create(EnemyType type, float x, GameObject target, StatScale scale) {
        Enemy e = switch (type) {
            case BRAINWASHED_CHICKEN -> new BrainwashedChicken(x, scale);
            case SOLDIER_DUCK -> new SoldierDuck(x, scale);
            case CROW -> new Crow(x, scale);
            case ROBOT_CHICKEN -> new RobotChicken(x, scale);
            case EAGLE -> new Eagle(x, scale);
        };
        e.setTarget(target);
        return e;
    }

    /** Tạo quái tại (x, y) với máu = hits x sát thương gốc (dùng cho chuỗi quái của boss Vịt Đầu Đàn). */
    public static Enemy createWithHits(EnemyType type, float x, float y, int hits, GameObject target) {
        return createWithHits(type, x, y, hits, target, StatScale.none());
    }

    /** Như trên nhưng sát thương và tốc độ theo hệ số độ khó/chu kỳ; máu vẫn do số hit quyết định. */
    public static Enemy createWithHits(EnemyType type, float x, float y, int hits, GameObject target, StatScale scale) {
        Enemy e = switch (type) {
            case BRAINWASHED_CHICKEN -> new BrainwashedChicken(x, y, scale);
            case SOLDIER_DUCK -> new SoldierDuck(x, y, scale);
            case CROW -> new Crow(x, y, scale);
            case ROBOT_CHICKEN -> new RobotChicken(x, y, scale);
            case EAGLE -> new Eagle(x, y, scale);
        };
        e.overrideHealth(Math.max(1, hits) * BossDef.HP_PER_HIT);
        e.setTarget(target);
        return e;
    }
}
