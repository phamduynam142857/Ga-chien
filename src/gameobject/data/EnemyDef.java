package gameobject.data;

import gameobject.type.EnemyType;
import gameobject.type.FirePattern;

/** Một dòng trong enemies.csv. */
public record EnemyDef(EnemyType type, String nameVi, String sprite, int hp, int contactDamage,
                       int rewardExp, int rewardScore, float speed, int attackCooldownFrames,
                       FirePattern firePattern, int bulletCount, int bulletDamage, float bulletSpeed,
                       boolean showHealthBar) { }
