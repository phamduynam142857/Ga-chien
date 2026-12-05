package gameobject.profile;

/**
 * Báo lỗi khi người chơi không đủ vàng để mua vũ khí hoặc nâng cấp ở cửa hàng.
 * Là checked exception nên giao diện cửa hàng bắt buộc phải xử lý (ví dụ Pi nói "Không đủ xu").
 */
public class NotEnoughCoinException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int required;
    private final int current;

    public NotEnoughCoinException(int required, int current) {
        super("Không đủ xu: cần " + required + ", đang có " + current);
        this.required = required;
        this.current = current;
    }

    public int getRequired() { return required; }
    public int getCurrent() { return current; }
}
