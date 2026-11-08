package gameobject.item;

import gameobject.Player;

import java.awt.Color;

/**
 * Ngôi sao: tăng 1 cấp vũ khí trong màn (tối đa Weapon.MAX_MATCH_LEVEL).
 * Vũ khí đã đạt cấp tối đa của màn thì cộng EXP (value) thay thế.
 */
public class Star extends Item {
    private static final int SIZE = 28;

    public Star(float centerX, float centerY) {
        super(ItemType.STAR, centerX - SIZE / 2f, centerY - SIZE / 2f, SIZE, SIZE, 1.5f, 50);
        this.color = Color.MAGENTA;
        this.label = "*";
    }

    @Override
    public void applyEffect(Player player) {
        if (!player.upgradeWeapon()) {
            player.gainExp(value);          // thừa sao: +50 EXP
        }
    }
}
