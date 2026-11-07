package gameobject;

/**
 * Kiểu bắn của vũ khí QUÁI / BOSS (vũ khí người chơi luôn bắn thẳng lên, không dùng enum này).
 * Gán cho vũ khí bằng weapon.setFirePattern(FirePattern.CIRCLE).
 */
public enum FirePattern {

    //            số viên mỗi lần bắn (mặc định)
    STRAIGHT (1),   // bắn thẳng xuống
    AIMED    (1),   // nhắm vào vị trí người chơi lúc bắn (bắn xiên theo người chơi)
    FAN      (3),   // bắn xiên tỏa quạt: nhiều viên lệch góc nhau quanh hướng thẳng xuống
    CIRCLE   (12);  // bắn vòng tròn: các viên tỏa đều 360 độ

    private final int defaultBulletCount;

    FirePattern(int defaultBulletCount) {
        this.defaultBulletCount = defaultBulletCount;
    }

    public int getDefaultBulletCount() { return defaultBulletCount; }
}
