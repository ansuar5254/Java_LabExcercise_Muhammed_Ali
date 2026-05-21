package model;

import java.util.Random;

public class ComputerPlayer extends Player {

    private Random random;

    public ComputerPlayer(String name, int chips) {
        super(name, chips);
        random = new Random();
    }

    /**
     * Simple automatic decision.
     * Returns a string describing the action taken.
     *
     * @param callAmount  how much the computer needs to call
     * @param pot         current pot size (not used yet, reserved for later)
     */
    public String decideAction(int callAmount, int pot) {

        // If already folded, do nothing
        if (isFolded()) return "already folded";

        // Roll a number 0–9
        int roll = random.nextInt(10);

        // No bet to call — can check or raise
        if (callAmount == 0) {
            if (roll <= 6) {
                // 70% chance: check
                return "check";
            } else {
                // 30% chance: small raise
                int raiseAmount = 20;
                int actual = bet(raiseAmount);
                return "raise " + actual;
            }
        }

        // There is a bet to call
        if (roll <= 1) {
            // 20% chance: fold
            fold();
            return "fold";
        } else if (roll <= 7) {
            // 60% chance: call
            int actual = bet(callAmount);
            return "call " + actual;
        } else {
            // 20% chance: raise
            int raiseAmount = callAmount + 20;
            int actual = bet(raiseAmount);
            return "raise " + actual;
        }
    }
}