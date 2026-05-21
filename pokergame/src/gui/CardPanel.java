package gui;

import model.Card;

import javax.swing.*;
import java.awt.*;

public class CardPanel extends JPanel {

    private static final int CARD_WIDTH  = 60;
    private static final int CARD_HEIGHT = 85;

    private Card card;
    private boolean hidden; // true = show card back

    public CardPanel(Card card, boolean hidden) {
        this.card   = card;
        this.hidden = hidden;
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setOpaque(false);
    }

    public void setCard(Card card, boolean hidden) {
        this.card   = card;
        this.hidden = hidden;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (card == null) {
            // Empty slot — draw faint outline
            g2.setColor(new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);
            return;
        }

        if (hidden) {
            // Card back — blue pattern
            g2.setColor(new Color(30, 80, 160));
            g2.fillRoundRect(0, 0, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);
            g2.setColor(new Color(20, 55, 120));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(4, 4, CARD_WIDTH - 9, CARD_HEIGHT - 9, 6, 6);
            g2.setColor(new Color(255, 255, 255, 60));
            g2.drawRoundRect(0, 0, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);
        } else {
            // Card face — white background
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);
            g2.setColor(new Color(180, 180, 180));
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);

            // Card color: red for hearts/diamonds, black for clubs/spades
            Color textColor = card.getSuit().isRed()
                    ? new Color(200, 20, 20)
                    : new Color(20, 20, 20);

            g2.setColor(textColor);

            // Rank top-left
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(card.getRank().getDisplay(), 5, 18);

            // Suit symbol top-left below rank
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(card.getSuit().getSymbol(), 5, 30);

            // Big suit symbol in centre
            g2.setFont(new Font("SansSerif", Font.PLAIN, 28));
            FontMetrics fm = g2.getFontMetrics();
            String sym = card.getSuit().getSymbol();
            int sx = (CARD_WIDTH  - fm.stringWidth(sym)) / 2;
            g2.drawString(sym, sx, 62);
        }
    }
}