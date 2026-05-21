package model;

import java.util.ArrayList;
import java.util.List;

public class Player {

    private String name;
    private int chips;
    private List<Card> hand;
    private boolean folded;
    private int currentBet;

    public Player(String name, int chips) {
        this.name       = name;
        this.chips      = chips;
        this.hand       = new ArrayList<>();
        this.folded     = false;
        this.currentBet = 0;
    }

    /** Add a card to this player's hand */
    public void addCard(Card card) {
        hand.add(card);
    }

    /** Clear hand between rounds */
    public void clearHand() {
        hand.clear();
    }

    /** Player folds — out of this round */
    public void fold() {
        folded = true;
    }

    /**
     * Bet an amount. Subtracts from chips, adds to currentBet.
     * Returns the actual amount bet (capped at available chips).
     */
    public int bet(int amount) {
        int actual = Math.min(amount, chips);
        chips      -= actual;
        currentBet += actual;
        return actual;
    }

    /** Reset bet and folded state for a new round */
    public void resetForNewRound() {
        folded     = false;
        currentBet = 0;
        hand.clear();
    }

    // ── Getters ──────────────────────────────────────────────
    public String      getName()       { return name;       }
    public int         getChips()      { return chips;      }
    public List<Card>  getHand()       { return hand;       }
    public boolean     isFolded()      { return folded;     }
    public int         getCurrentBet() { return currentBet; }

    public void addChips(int amount)      { chips += amount;    }
    public void setCurrentBet(int amount) { currentBet = amount; }

    /** Print hand to console — used for testing */
    public void printHand() {
        System.out.print(name + "'s hand: ");
        for (Card c : hand) {
            System.out.print(c + "  ");
        }
        System.out.println();
    }
}