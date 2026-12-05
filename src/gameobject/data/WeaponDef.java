package gameobject.data;

import gameobject.type.ProjectileBehavior;
import gameobject.type.WeaponType;

/** Một dòng trong weapons.csv. fireRateFrames = số frame giữa hai lần bắn (càng nhỏ càng nhanh). */
public record WeaponDef(WeaponType type, String nameVi, int damage, int fireRateFrames, float projectileSpeed,
                        boolean playerOnly, int upgradeDamage, float upgradeRateFactor,
                        int price, int upgradeCostBase, ProjectileBehavior behavior,
                        int blastRadius, float homingTurnDeg, String gunSprite, String projectileSprite) {

    /** Sát thương ở cấp nâng cấp level (0 = gốc). */
    public int damageAt(int level) { return damage + upgradeDamage * Math.max(0, level); }

    /** Thời gian hồi (frame) ở cấp nâng cấp level. */
    public float fireRateFramesAt(int level) { return (float) (fireRateFrames * Math.pow(upgradeRateFactor, Math.max(0, level))); }

    /** Số viên mỗi giây ở cấp level (80 FPS). */
    public float shotsPerSecondAt(int level) { return 80f / fireRateFramesAt(level); }
}
