package gameobject.data;

/** Lỗi dữ liệu: file thiếu, cột sai, giá trị không hợp lệ. Thông báo luôn nêu tên file và số dòng nếu biết. */
public class GameDataException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    public GameDataException(String message) { super(message); }
    public GameDataException(String message, Throwable cause) { super(message, cause); }
}
