import javax.swing.JFrame;

public class GameWindow extends JFrame {
    public GameWindow() {
        this.add(new GameBoard());
        this.setTitle("Snake Game");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.pack();
        this.setVisible(true);
        this.setLocationRelativeTo(null);
    }
}
