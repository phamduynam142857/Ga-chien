package gameobject.data;

import gameobject.type.ItemType;

/** Một dòng trong items.csv. value: xu/máu hồi, hoặc số frame hiệu ứng (Sâu Đỏ, Khiên). */
public record ItemDef(ItemType type, String nameVi, String sprite, int size, float fallSpeed,
                      int value, String effect) { }
