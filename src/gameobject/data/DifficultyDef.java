package gameobject.data;

import gameobject.type.Difficulty;

/** Một dòng trong difficulty.csv: hệ số theo độ khó. */
public record DifficultyDef(Difficulty difficulty, String nameVi, float enemyHpMult, float enemyDamageMult,
                            float enemySpeedMult, float rewardMult, float telegraphMult) { }
