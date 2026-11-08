package gameobject.enemy;

import gameobject.GameObject;

/**
 * Factory tạo quái theo EnemyType (khung). StageManager sau này dùng lớp này để sinh quái theo đợt.
 */
public final class EnemyFactory {

    private EnemyFactory() { }

    /**
     * Tạo quái xuất hiện ở mép trên màn hình tại tọa độ x.
     * @param target mục tiêu để quái nhắm bắn / lao tới (thường là Player)
     */
    public static Enemy create(EnemyType type, float x, GameObject target) {
        Enemy enemy = switch (type) {
            case BRAINWASHED_CHICKEN -> new BrainwashedChicken(x);
            case SOLDIER_DUCK -> new SoldierDuck(x);
            case CROW -> new Crow(x);
            case ROBOT_CHICKEN -> new RobotChicken(x);
            case EAGLE -> new Eagle(x);
        };
        enemy.setTarget(target);
        return enemy;
    }
}
