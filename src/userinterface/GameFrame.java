package userinterface;

import animation.GameConfig;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Cửa sổ game 1000x600 (kích thước vùng vẽ, không tính viền cửa sổ), không đổi kích thước được.
 * Cửa sổ mở ngay và chạy màn Loading; mọi việc nạp dữ liệu, tài nguyên, hồ sơ do màn Loading thực hiện.
 */
public class GameFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient GamePanel gamePanel;

    public GameFrame() {
        super("Gà Chiến: Hành Trình Giành Lại Trái Tim");
        GameManager gm = GameManager.getInstance();
        gm.startLoading();
        this.gamePanel = new GamePanel(gm);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(gamePanel);
        pack();                       // cỡ cửa sổ = vùng vẽ 1000x600 + viền
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { gm.saveNow(); }
        });
    }

    public void startGame() { gamePanel.startGame(); }

    public static void main(String[] args) {
        System.out.println("Thư mục tài nguyên: " + GameConfig.resPath("").toAbsolutePath());
        SwingUtilities.invokeLater(() -> {
            GameFrame f = new GameFrame();
            f.setVisible(true);
            f.startGame();
        });
    }
}
