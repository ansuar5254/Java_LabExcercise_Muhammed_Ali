package game;

import gui.PokerTablePanel;
import model.Card;
import model.ComputerPlayer;
import model.Deck;
import model.Player;

import java.util.ArrayList;
import java.util.List;

public class GameController {

    // ── Game stages ──────────────────────────────────────────
    public enum Stage { PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN }

    // ── Core objects ─────────────────────────────────────────
    private Deck             deck;
    private Player           human;
    private ComputerPlayer   computer;
    private List<Card>       communityCards;
    private int              pot;
    private Stage            currentStage;
    private int              currentBet;   // amount human must call

    // ── GUI reference ────────────────────────────────────────
    private PokerTablePanel  table;

    public GameController(PokerTablePanel table) {
        this.table          = table;
        this.deck           = new Deck();
        this.human          = new Player("You", 1000);
        this.computer       = new ComputerPlayer("Computer", 1000);
        this.communityCards = new ArrayList<>();
        this.pot            = 0;
        this.currentBet     = 0;

        wireButtons();
        refreshDisplay();
        table.setButtonsEnabled(false);
        table.setMessage("Press  New Round  to start!");
    }

    // ── Button wiring ────────────────────────────────────────

    private void wireButtons() {
        table.getBtnNewRound().addActionListener(e -> startNewRound());
        table.getBtnFold()    .addActionListener(e -> playerFold());
        table.getBtnCheck()   .addActionListener(e -> playerCheck());
        table.getBtnCall()    .addActionListener(e -> playerCall());
        table.getBtnRaise()   .addActionListener(e -> playerRaise());
    }

    // ── New round ────────────────────────────────────────────

    private void startNewRound() {
        // Reset everything
        deck.reset();
        human.resetForNewRound();
        computer.resetForNewRound();
        communityCards.clear();
        pot         = 0;
        currentBet  = 0;
        currentStage = Stage.PRE_FLOP;

        // Deal 2 hole cards each
        human   .addCard(deck.deal());
        human   .addCard(deck.deal());
        computer.addCard(deck.deal());
        computer.addCard(deck.deal());

        // Blind: human posts small blind (10), computer posts big blind (20)
        int sb = human.bet(10);
        pot += sb;
        int bb = computer.bet(20);
        pot += bb;
        currentBet = 20; // human needs to call 20 total (already paid 10, owes 10 more)

        table.setButtonsEnabled(true);
        refreshDisplay();
        table.setMessage("Pre-Flop — Your turn! (Call costs " + (currentBet - human.getCurrentBet()) + ")");
    }

    // ── Player actions ───────────────────────────────────────

    private void playerFold() {
        human.fold();
        table.setButtonsEnabled(false);
        pot += 0; // no extra chips
        table.setMessage("You folded. Computer wins $" + pot + "!");
        computer.addChips(pot);
        pot = 0;
        refreshDisplay();
    }

    private void playerCheck() {
        int owed = currentBet - human.getCurrentBet();
        if (owed > 0) {
            table.setMessage("You can't check — you must call $" + owed + " or fold.");
            return;
        }
        table.setMessage("You checked.");
        computerActs();
    }

    private void playerCall() {
        int owed = currentBet - human.getCurrentBet();
        if (owed <= 0) {
            table.setMessage("Nothing to call — use Check.");
            return;
        }
        int paid = human.bet(owed);
        pot += paid;
        table.setMessage("You called $" + paid + ".");
        computerActs();
    }

    private void playerRaise() {
        int owed   = currentBet - human.getCurrentBet();
        int raise  = owed + 20;           // call whatever is owed + raise 20 on top
        int paid   = human.bet(raise);
        pot       += paid;
        currentBet = human.getCurrentBet(); // new price everyone must match
        table.setMessage("You raised! Total bet: $" + currentBet);
        computerActs();
    }

    // ── Computer acts ────────────────────────────────────────

    private void computerActs() {
        if (computer.isFolded()) {
            advanceStage();
            return;
        }

        int owed   = currentBet - computer.getCurrentBet();
        String action = computer.decideAction(owed, pot);

        // Sync pot with whatever the computer bet
        pot += computer.getCurrentBet() - (pot - getHumanContribution());

        // Rebuild pot cleanly from both bets
        pot = human.getCurrentBet() + computer.getCurrentBet();

        refreshDisplay();

        if (action.equals("fold")) {
            table.setButtonsEnabled(false);
            table.setMessage("Computer folded. You win $" + pot + "!");
            human.addChips(pot);
            pot = 0;
            refreshDisplay();
            return;
        }

        // Show what computer did, then advance stage
        String displayAction = action.startsWith("raise") ? "Computer raised!"
                : action.startsWith("call")  ? "Computer called."
                  : "Computer checked.";
        table.setMessage(displayAction + "  →  " + nextStageName());

        advanceStage();
    }

    // Utility: how much has the human contributed total this round
    private int getHumanContribution() {
        return human.getCurrentBet();
    }

    // ── Stage progression ────────────────────────────────────

    private void advanceStage() {
        // Reset per-street bets but keep total chips deducted
        currentBet = 0;
        human   .setCurrentBet(0);
        computer.setCurrentBet(0);

        switch (currentStage) {
            case PRE_FLOP:
                dealFlop();
                currentStage = Stage.FLOP;
                break;
            case FLOP:
                dealTurn();
                currentStage = Stage.TURN;
                break;
            case TURN:
                dealRiver();
                currentStage = Stage.RIVER;
                break;
            case RIVER:
                currentStage = Stage.SHOWDOWN;
                doShowdown();
                return;
            default:
                break;
        }

        table.setButtonsEnabled(!human.isFolded());
        refreshDisplay();
    }

    private void dealFlop() {
        deck.deal(); // burn card
        communityCards.add(deck.deal());
        communityCards.add(deck.deal());
        communityCards.add(deck.deal());
        table.setMessage("Flop dealt — your turn!");
    }

    private void dealTurn() {
        deck.deal(); // burn
        communityCards.add(deck.deal());
        table.setMessage("Turn dealt — your turn!");
    }

    private void dealRiver() {
        deck.deal(); // burn
        communityCards.add(deck.deal());
        table.setMessage("River dealt — final betting round!");
    }

    // ── Showdown ─────────────────────────────────────────────

    private void doShowdown() {
        table.setButtonsEnabled(false);

        // Reveal computer cards
        table.setComputerCards(computer.getHand(), true);

        // Evaluate hands
        List<Card> humanCards = new ArrayList<>(human.getHand());
        humanCards.addAll(communityCards);

        List<Card> computerCards = new ArrayList<>(computer.getHand());
        computerCards.addAll(communityCards);

        HandEvaluator.HandResult humanResult    = HandEvaluator.evaluate(humanCards);
        HandEvaluator.HandResult computerResult = HandEvaluator.evaluate(computerCards);

        int cmp = humanResult.compareTo(computerResult);

        String resultMsg;
        if (cmp > 0) {
            human.addChips(pot);
            resultMsg = "🏆 You win $" + pot + " with " + humanResult.name + "!";
        } else if (cmp < 0) {
            computer.addChips(pot);
            resultMsg = "Computer wins $" + pot + " with " + computerResult.name + "!";
        } else {
            // Split pot
            human   .addChips(pot / 2);
            computer.addChips(pot / 2);
            resultMsg = "Split pot! Both have " + humanResult.name + ".";
        }
        pot = 0;
        refreshDisplay();
        table.setMessage(resultMsg);
    }

    // ── Helpers ──────────────────────────────────────────────

    private String nextStageName() {
        switch (currentStage) {
            case PRE_FLOP: return "Flop coming...";
            case FLOP:     return "Turn coming...";
            case TURN:     return "River coming...";
            case RIVER:    return "Showdown!";
            default:       return "";
        }
    }

    private void refreshDisplay() {
        table.setPlayerCards(human.getHand());
        table.setComputerCards(computer.getHand(), currentStage == Stage.SHOWDOWN);
        table.setCommunityCards(communityCards);
        table.setPot(pot);
        table.setPlayerChips(human.getChips());
        table.setComputerChips(computer.getChips());
        if (currentStage != null) {
            table.setStage(currentStage.name().replace("_", "-"));
        }
    }
}