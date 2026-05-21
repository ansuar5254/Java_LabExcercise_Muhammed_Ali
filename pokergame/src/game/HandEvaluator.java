package game;

import model.Card;
import model.Rank;
import model.Suit;

import java.util.*;

public class HandEvaluator {

    // Hand ranks from lowest to highest
    public static final int HIGH_CARD       = 1;
    public static final int PAIR            = 2;
    public static final int TWO_PAIR        = 3;
    public static final int THREE_OF_A_KIND = 4;
    public static final int STRAIGHT        = 5;
    public static final int FLUSH           = 6;
    public static final int FULL_HOUSE      = 7;
    public static final int FOUR_OF_A_KIND  = 8;
    public static final int STRAIGHT_FLUSH  = 9;

    public static class HandResult implements Comparable<HandResult> {
        public int  rank;
        public String name;
        public List<Integer> tieBreakers; // high cards for tie-breaking

        public HandResult(int rank, String name, List<Integer> tieBreakers) {
            this.rank        = rank;
            this.name        = name;
            this.tieBreakers = tieBreakers;
        }

        @Override
        public int compareTo(HandResult other) {
            if (this.rank != other.rank) return Integer.compare(this.rank, other.rank);
            // Same hand rank — compare tie-breakers
            for (int i = 0; i < Math.min(this.tieBreakers.size(), other.tieBreakers.size()); i++) {
                int c = Integer.compare(this.tieBreakers.get(i), other.tieBreakers.get(i));
                if (c != 0) return c;
            }
            return 0;
        }
    }

    /** Evaluate best 5-card hand from 7 cards (2 hole + 5 community) */
    public static HandResult evaluate(List<Card> cards) {
        // Try all C(7,5) = 21 combinations, return the best
        HandResult best = null;
        List<List<Card>> combos = combinations(cards, 5);
        for (List<Card> five : combos) {
            HandResult result = evaluateFive(five);
            if (best == null || result.compareTo(best) > 0) {
                best = result;
            }
        }
        return best;
    }

    /** Evaluate exactly 5 cards */
    private static HandResult evaluateFive(List<Card> cards) {
        List<Integer> values = new ArrayList<>();
        for (Card c : cards) values.add(c.getRank().getValue());
        Collections.sort(values, Collections.reverseOrder());

        boolean isFlush    = isFlush(cards);
        boolean isStraight = isStraight(values);

        Map<Integer,Integer> freq = frequency(values);
        List<Integer> counts = new ArrayList<>(freq.values());
        Collections.sort(counts, Collections.reverseOrder());

        if (isFlush && isStraight)
            return new HandResult(STRAIGHT_FLUSH, "Straight Flush", values);

        if (counts.get(0) == 4)
            return new HandResult(FOUR_OF_A_KIND, "Four of a Kind", orderedByFreq(freq));

        if (counts.get(0) == 3 && counts.get(1) == 2)
            return new HandResult(FULL_HOUSE, "Full House", orderedByFreq(freq));

        if (isFlush)
            return new HandResult(FLUSH, "Flush", values);

        if (isStraight)
            return new HandResult(STRAIGHT, "Straight", values);

        if (counts.get(0) == 3)
            return new HandResult(THREE_OF_A_KIND, "Three of a Kind", orderedByFreq(freq));

        if (counts.get(0) == 2 && counts.get(1) == 2)
            return new HandResult(TWO_PAIR, "Two Pair", orderedByFreq(freq));

        if (counts.get(0) == 2)
            return new HandResult(PAIR, "Pair", orderedByFreq(freq));

        return new HandResult(HIGH_CARD, "High Card", values);
    }

    // ── Helpers ──────────────────────────────────────────────

    private static boolean isFlush(List<Card> cards) {
        Suit s = cards.get(0).getSuit();
        for (Card c : cards) if (c.getSuit() != s) return false;
        return true;
    }

    private static boolean isStraight(List<Integer> sorted) {
        // Normal straight
        boolean straight = true;
        for (int i = 0; i < sorted.size() - 1; i++) {
            if (sorted.get(i) - sorted.get(i+1) != 1) { straight = false; break; }
        }
        if (straight) return true;
        // Wheel: A-2-3-4-5  (ace counts as 1)
        List<Integer> wheel = Arrays.asList(14, 5, 4, 3, 2);
        return sorted.equals(wheel);
    }

    private static Map<Integer,Integer> frequency(List<Integer> values) {
        Map<Integer,Integer> map = new HashMap<>();
        for (int v : values) map.merge(v, 1, Integer::sum);
        return map;
    }

    /** Sort card values by frequency desc, then by value desc — for tie-breaking */
    private static List<Integer> orderedByFreq(Map<Integer,Integer> freq) {
        List<Integer> result = new ArrayList<>(freq.keySet());
        result.sort((a, b) -> {
            int cmpFreq = Integer.compare(freq.get(b), freq.get(a));
            return cmpFreq != 0 ? cmpFreq : Integer.compare(b, a);
        });
        // Expand: repeat each value by its frequency
        List<Integer> expanded = new ArrayList<>();
        for (int v : result) for (int i = 0; i < freq.get(v); i++) expanded.add(v);
        return expanded;
    }

    /** Generate all k-size combinations from a list */
    private static <T> List<List<T>> combinations(List<T> list, int k) {
        List<List<T>> result = new ArrayList<>();
        combine(list, k, 0, new ArrayList<>(), result);
        return result;
    }

    private static <T> void combine(List<T> list, int k, int start,
                                    List<T> current, List<List<T>> result) {
        if (current.size() == k) { result.add(new ArrayList<>(current)); return; }
        for (int i = start; i < list.size(); i++) {
            current.add(list.get(i));
            combine(list, k, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }
}