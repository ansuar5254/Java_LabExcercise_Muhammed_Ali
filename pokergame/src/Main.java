import game.GameController;
import gui.PokerTablePanel;
import gui.PokerWindow;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PokerWindow window = new PokerWindow();
            // Wire game logic to the GUI table panel
            new GameController(window.getTablePanel());
            window.show();
        });
    }
}