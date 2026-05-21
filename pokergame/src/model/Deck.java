package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {

    private List<Card> cards;

    public Deck() {
        cards = new ArrayList<>();
        buildDeck();
    }

    private void buildDeck() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card deal() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Deck is empty!");
        }
        return cards.remove(0);
    }

    public void reset() {
        buildDeck();
        shuffle();
    }

    public int size() { return cards.size(); }

    public void printAll() {
        for (int i = 0; i < cards.size(); i++) {
            System.out.print(cards.get(i) + "  ");
            if ((i + 1) % 13 == 0) System.out.println();
        }
    }
}