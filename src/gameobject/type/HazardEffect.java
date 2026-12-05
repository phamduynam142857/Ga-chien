package gameobject.type;

/** Tác dụng của vùng nguy hiểm. NONE: chỉ để báo hiệu, không gây hại (vạch báo trước dash). */
public enum HazardEffect {
    NONE,
    BLOCK_BULLETS,
    SLOW,
    PUSH,
    DAMAGE
}
