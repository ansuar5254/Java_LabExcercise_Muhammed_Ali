package gui;

import javax.swing.*;

public class PokerWindow {

    private JFrame frame;
    private PokerTablePanel tablePanel;

    public PokerWindow() {
        frame = new JFrame("Texas Hold'em Poker");
        frame.setSize(900, 670);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        tablePanel = new PokerTablePanel();
        frame.add(tablePanel);
    }

    public PokerTablePanel getTablePanel() { return tablePanel; }

    public void show() {
        frame.setVisible(true);
    }
}