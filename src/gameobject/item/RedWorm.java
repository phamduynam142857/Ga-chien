package gameobject.item;

import gameobject.Player;
import gameobject.type.ItemType;

/** SÂU ĐỎ: tăng tốc bắn (thời gian hồi x0,6) trong value frame; nhặt thêm chỉ làm mới thời gian. */
public class RedWorm extends Item {

    public RedWorm(float centerX, float centerY) { super(ItemType.RED_WORM, centerX, centerY); }

    @Override
    public void applyEffect(Player player) { player.boostFireRate(value); }
}
