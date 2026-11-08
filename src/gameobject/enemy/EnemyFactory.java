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
            case GIANT_TURKEY_BOSS -> new GiantTurkeyBoss(x);
            case DUCK_LEADER_BOSS -> new DuckLeaderBoss(x);
            case MIMI_DUCK_BOSS -> new MimiDuckBoss(x);
            case THUNDER_EAGLE_BOSS -> new ThunderEagleBoss(x);
            case SKY_EAGLE_FINAL_BOSS -> new SkyEagleFinalBoss(x);
        };
        enemy.setTarget(target);
        return enemy;
    }
}
