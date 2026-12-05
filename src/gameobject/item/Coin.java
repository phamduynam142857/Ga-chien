package gameobject.item;

import gameobject.Player;
import gameobject.type.ItemType;

/** XU VÀNG: cộng xu = giá trị x hệ số thưởng của ván (lần chơi lại, độ khó, chu kỳ Vô tận). Ít nhất 1 xu. */
public class Coin extends Item {

    public Coin(float centerX, float centerY) { super(ItemType.COIN, centerX, centerY); }

    @Override
    public void applyEffect(Player player) {
        player.addGold(Math.max(1, Math.round(value * player.getRewardMultiplier())));
    }
}
