package gameobject.item;

import gameobject.Player;

import java.awt.Color;

/** Hạt thóc: hồi 20 máu. */
public class Paddy extends Item {
    private static final int SIZE = 24;

    public Paddy(float centerX, float centerY) {
        super(ItemType.PADDY, centerX - SIZE / 2f, centerY - SIZE / 2f, SIZE, SIZE, 2f, 20);
        this.color = Color.ORANGE;
        this.label = "+";
    }

    @Override
    public void applyEffect(Player player) {
        player.heal(value);                    // hồi 20 máu
    }
}
