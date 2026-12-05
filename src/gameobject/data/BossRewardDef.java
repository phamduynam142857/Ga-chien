package gameobject.data;

import gameobject.type.BossType;

/** Một dòng trong boss_rewards.csv: phần thưởng chắc chắn khi hạ boss. coinItems tính theo số Coin rơi ra. */
public record BossRewardDef(BossType bossType, int star, int paddy, int coinItems, int redWorm,
                            int strawShield, int bonusGold) { }
