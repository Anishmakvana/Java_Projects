import javax.swing.*;

public class MainGame {
    public static void main(String[] args) {
        // Create the game window
        JFrame frame = new JFrame("Pinball Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Add your custom panel
        Panel00 gamePanel = new Panel00();
        frame.add(gamePanel);

        // Set window size
        frame.setSize(600, 600);
        frame.setLocationRelativeTo(null); // Center on screen
        frame.setVisible(true);
    }
}