package model;

public enum Suit {
    HEARTS, DIAMONDS, CLUBS, SPADES;

    public String getSymbol() {
        switch (this) {
            case HEARTS:   return "♥";
            case DIAMONDS: return "♦";
            case CLUBS:    return "♣";
            case SPADES:   return "♠";
            default:       return "?";
        }
    }

    public boolean isRed() {
        return this == HEARTS || this == DIAMONDS;
    }
}