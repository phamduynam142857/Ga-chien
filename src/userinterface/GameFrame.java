//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package userinterface;

import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {
    public static final int SCREEN_WIDTH = 1000;
    public static final int SCREEN_HEIGHT = 600;
    GamePanel gamePanel;

    public GameFrame() {
        Toolkit toolkit = this.getToolkit();
        Dimension dimension = toolkit.getScreenSize();
        this.setBounds((dimension.width - 1000) / 2, (dimension.height - 600) / 2, 1000, 600);
        this.setDefaultCloseOperation(3);
        this.gamePanel = new GamePanel();
        this.add(this.gamePanel);
        this.addKeyListener(this.gamePanel);
    }

    public void startGame() {
        this.gamePanel.startGame();
    }

    public static void main(String[] args) {
        GameFrame gameFrame = new GameFrame();
        gameFrame.setVisible(true);
        gameFrame.startGame();
    }
}
