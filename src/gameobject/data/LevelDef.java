package gameobject.data;

/** Một dòng trong levels.csv. expToNext = 0 ở cấp tối đa. */
public record LevelDef(int level, int expToNext, int maxHp, int totalSkillPoints) { }
