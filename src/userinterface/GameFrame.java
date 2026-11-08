package userinterface;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Cửa sổ chính của game. Kích thước màn hình lấy từ animation.GameConfig. */
public class GameFrame extends JFrame {

    private final GamePanel gamePanel;

    public GameFrame() {
        super("Gà Chiến: Hành Trình Giành Lại Trái Tim");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);
        pack();                       // kích thước vùng chơi = preferredSize của GamePanel
        setLocationRelativeTo(null);  // giữa màn hình
    }

    public void startGame() {
        gamePanel.startGame();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFrame gameFrame = new GameFrame();
            gameFrame.setVisible(true);
            gameFrame.startGame();
        });
    }
}
