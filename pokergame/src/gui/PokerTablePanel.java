package gui;

import model.Card;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PokerTablePanel extends JPanel {

    // ── Colors ───────────────────────────────────────────────
    private static final Color TABLE_GREEN  = new Color(35, 100, 50);
    private static final Color TABLE_BORDER = new Color(20,  60, 30);
    private static final Color FELT_DARK    = new Color(25,  80, 40);
    private static final Color GOLD         = new Color(255, 215,  0);
    private static final Color LIGHT_GREEN  = new Color(180, 230, 180);
    private static final Color PANEL_BG     = new Color(0,   0,   0, 80);

    // ── Card panels ──────────────────────────────────────────
    private List<CardPanel> playerCardPanels;
    private List<CardPanel> computerCardPanels;
    private List<CardPanel> communityCardPanels;

    // ── Info labels ──────────────────────────────────────────
    private JLabel potLabel;
    private JLabel stageLabel;
    private JLabel playerChipsLabel;
    private JLabel computerChipsLabel;
    private JLabel messageLabel;

    // ── Buttons ──────────────────────────────────────────────
    private JButton btnFold;
    private JButton btnCheck;
    private JButton btnCall;
    private JButton btnRaise;
    private JButton btnNewRound;

    public PokerTablePanel() {
        setOpaque(false);
        setLayout(null);
        setPreferredSize(new Dimension(900, 650));

        buildComputerArea();
        buildCommunityArea();
        buildInfoBar();
        buildPlayerArea();
        buildButtons();
        buildMessageLabel();
    }

    // ── Build sections ───────────────────────────────────────

    private void buildComputerArea() {
        JLabel lbl = makeLabel("Computer", Font.BOLD, 13, GOLD);
        lbl.setBounds(30, 115, 120, 22);
        add(lbl);

        computerChipsLabel = makeLabel("Chips: 1000", Font.PLAIN, 12, LIGHT_GREEN);
        computerChipsLabel.setBounds(30, 135, 120, 20);
        add(computerChipsLabel);

        computerCardPanels = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            CardPanel cp = new CardPanel(null, true);
            cp.setBounds(160 + i * 70, 110, 60, 85);
            computerCardPanels.add(cp);
            add(cp);
        }
    }

    private void buildCommunityArea() {
        JLabel lbl = makeLabel("Community Cards", Font.BOLD, 13, GOLD);
        lbl.setBounds(295, 248, 160, 22);
        add(lbl);

        communityCardPanels = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            CardPanel cp = new CardPanel(null, false);
            cp.setBounds(160 + i * 72, 272, 60, 85);
            communityCardPanels.add(cp);
            add(cp);
        }
    }

    private void buildInfoBar() {
        // Semi-transparent bar in the middle
        potLabel = makeLabel("Pot: $0", Font.BOLD, 15, GOLD);
        potLabel.setBounds(390, 370, 120, 28);
        add(potLabel);

        stageLabel = makeLabel("Stage: PRE-FLOP", Font.PLAIN, 13, LIGHT_GREEN);
        stageLabel.setBounds(340, 395, 220, 22);
        add(stageLabel);
    }

    private void buildPlayerArea() {
        JLabel lbl = makeLabel("You", Font.BOLD, 13, GOLD);
        lbl.setBounds(30, 460, 80, 22);
        add(lbl);

        playerChipsLabel = makeLabel("Chips: 1000", Font.PLAIN, 12, LIGHT_GREEN);
        playerChipsLabel.setBounds(30, 480, 120, 20);
        add(playerChipsLabel);

        playerCardPanels = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            CardPanel cp = new CardPanel(null, false);
            cp.setBounds(160 + i * 70, 450, 60, 85);
            playerCardPanels.add(cp);
            add(cp);
        }
    }

    private void buildButtons() {
        btnFold     = makeButton("Fold",      new Color(180, 50,  50));
        btnCheck    = makeButton("Check",     new Color(50,  130, 50));
        btnCall     = makeButton("Call",      new Color(50,  100, 180));
        btnRaise    = makeButton("Raise +20", new Color(180, 130, 30));
        btnNewRound = makeButton("New Round", new Color(80,  80,  80));

        btnFold    .setBounds(540, 450, 100, 38);
        btnCheck   .setBounds(650, 450, 100, 38);
        btnCall    .setBounds(540, 498, 100, 38);
        btnRaise   .setBounds(650, 498, 100, 38);
        btnNewRound.setBounds(595, 556, 110, 38);

        add(btnFold);
        add(btnCheck);
        add(btnCall);
        add(btnRaise);
        add(btnNewRound);
    }

    private void buildMessageLabel() {
        messageLabel = makeLabel("Press New Round to start!", Font.BOLD, 14,
                new Color(255, 240, 150));
        messageLabel.setBounds(0, 610, 900, 24);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(messageLabel);
    }

    // ── Public update methods (called by game logic later) ───

    public void setPlayerCards(List<Card> cards) {
        for (int i = 0; i < playerCardPanels.size(); i++) {
            Card c = (i < cards.size()) ? cards.get(i) : null;
            playerCardPanels.get(i).setCard(c, false);
        }
    }

    public void setComputerCards(List<Card> cards, boolean reveal) {
        for (int i = 0; i < computerCardPanels.size(); i++) {
            Card c = (i < cards.size()) ? cards.get(i) : null;
            computerCardPanels.get(i).setCard(c, !reveal);
        }
    }

    public void setCommunityCards(List<Card> cards) {
        for (int i = 0; i < communityCardPanels.size(); i++) {
            Card c = (i < cards.size()) ? cards.get(i) : null;
            communityCardPanels.get(i).setCard(c, false);
        }
    }

    public void setPot(int amount)            { potLabel.setText("Pot: $" + amount);          }
    public void setStage(String stage)        { stageLabel.setText("Stage: " + stage);        }
    public void setPlayerChips(int chips)     { playerChipsLabel.setText("Chips: " + chips);  }
    public void setComputerChips(int chips)   { computerChipsLabel.setText("Chips: " + chips);}
    public void setMessage(String msg)        { messageLabel.setText(msg);                    }

    public void setButtonsEnabled(boolean enabled) {
        btnFold .setEnabled(enabled);
        btnCheck.setEnabled(enabled);
        btnCall .setEnabled(enabled);
        btnRaise.setEnabled(enabled);
    }

    // ── Button accessors for wiring up actions later ─────────
    public JButton getBtnFold()     { return btnFold;     }
    public JButton getBtnCheck()    { return btnCheck;    }
    public JButton getBtnCall()     { return btnCall;     }
    public JButton getBtnRaise()    { return btnRaise;    }
    public JButton getBtnNewRound() { return btnNewRound; }

    // ── Drawing ──────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dark background
        g2.setColor(new Color(15, 40, 20));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Table border
        g2.setColor(TABLE_BORDER);
        g2.fillOval(40, 60, 820, 520);

        // Table felt
        g2.setColor(TABLE_GREEN);
        g2.fillOval(55, 75, 790, 490);

        // Inner ring
        g2.setColor(FELT_DARK);
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(80, 100, 740, 440);

        // Title
        g2.setColor(GOLD);
        g2.setFont(new Font("Serif", Font.BOLD, 26));
        FontMetrics fm = g2.getFontMetrics();
        String title = "Texas Hold'em Poker";
        g2.drawString(title, (900 - fm.stringWidth(title)) / 2, 52);
    }

    // ── Helpers ──────────────────────────────────────────────

    private JLabel makeLabel(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}