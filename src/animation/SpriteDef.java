package animation;

/**
 * Một dòng trong animations.csv: mô tả một sprite sheet (dải ngang các khung bằng nhau)
 * và kích thước hiển thị cuối cùng của nó.
 *
 * @param delay   số frame game giữa hai khung hình (0 = ảnh tĩnh)
 * @param trim    true = cắt viền trong suốt bằng hộp bao chung của mọi khung
 * @param targetW chiều rộng hiển thị cuối (px trên màn 1000x600)
 * @param filter  "nearest" (phóng số nguyên, giữ pixel sắc nét) hoặc "smooth" (thu nhỏ, làm mượt)
 * @param facing  hướng gốc của ảnh: up/down/left/right. Ảnh quay "left" được xoay 90 độ thuận chiều kim đồng hồ để hướng lên.
 */
public record SpriteDef(String id, String file, int frames, int frameW, int frameH, int delay,
                        boolean loop, boolean trim, int targetW, int targetH,
                        String filter, String facing) {

    public boolean smooth() {
        return "smooth".equalsIgnoreCase(filter);
    }
}
