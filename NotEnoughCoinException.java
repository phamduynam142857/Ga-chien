package gameobject;

/**
 * Báo lỗi khi người chơi không đủ vàng để mua vũ khí hoặc nâng cấp ở cửa hàng.
 * Là checked exception nên giao diện cửa hàng bắt buộc phải xử lý (ví dụ hiện thông báo "Không đủ xu").
 */
public class NotEnoughCoinException extends Exception {

    private final int required; // số vàng cần
    private final int current;  // số vàng đang có

    public NotEnoughCoinException(int required, int current) {
        super("Không đủ xu: cần " + required + ", đang có " + current);
        this.required = required;
        this.current = current;
    }

    public int getRequired() { return required; }
    public int getCurrent() { return current; }
}
