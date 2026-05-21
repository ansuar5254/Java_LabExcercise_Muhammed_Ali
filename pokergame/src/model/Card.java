package model;

public class Card {

    private final Rank rank;
    private final Suit suit;
    private boolean faceUp;

    public Card(Rank rank, Suit suit) {
        this.rank   = rank;
        this.suit   = suit;
        this.faceUp = true;
    }

    public Rank getRank()      { return rank;   }
    public Suit getSuit()      { return suit;   }
    public boolean isFaceUp()  { return faceUp; }
    public void setFaceUp(boolean faceUp) { this.faceUp = faceUp; }

    public String toString() {
        if (!faceUp) return "??";
        return rank.getDisplay() + suit.getSymbol();
    }
}