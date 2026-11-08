package gameobject.item;

import gameobject.Player;

import java.awt.Color;

/** Xu vàng: +10 vàng. */
public class Coin extends Item {
    private static final int SIZE = 20;

    public Coin(float centerX, float centerY) {
        super(ItemType.COIN, centerX - SIZE / 2f, centerY - SIZE / 2f, SIZE, SIZE, 2.5f, 10);
        this.color = Color.YELLOW;
        this.label = "$";
    }

    @Override
    public void applyEffect(Player player) {
        player.addGold(value);                 // +10 xu
    }
}
