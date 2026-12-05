package gameobject.profile;

import java.util.Properties;

/** Đối tượng có thể ghi vào / đọc từ file lưu (properties). Mỗi lớp dùng tiền tố khóa riêng để không đụng nhau. */
public interface Saveable {
    void toProperties(Properties p, String prefix);
    void fromProperties(Properties p, String prefix);
}
