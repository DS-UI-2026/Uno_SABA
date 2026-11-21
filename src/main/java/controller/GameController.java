package controller;

import model.Account;
import model.BotPlayer;
import model.Card;
import model.CardType;
import model.Color;
import model.Comparator;
import model.DoublyCircularLinkedList;
import model.DoublyNode;
import model.DynamicArray;
import model.FlipSide;
import model.GameMode;
import model.GameVariant;
import model.HumanPlayer;
import model.Node;
import model.Player;
import model.PlayerAction;
import model.RoundState;
import model.RoundSummary;
import model.Stack;

public class GameController {
    public static class DrawMachineResult {
        private final DrawMachine.Outcome outcome;
        private final int penaltyAmount;
        private final String message;

        public DrawMachineResult(DrawMachine.Outcome outcome, int penaltyAmount, String message) {
            this.outcome = outcome;
            this.penaltyAmount = penaltyAmount;
            this.message = message;
        }

        public DrawMachine.Outcome getOutcome() { return outcome; }
        public int getPenaltyAmount() { return penaltyAmount; }
        public String getMessage() { return message; }
    }

    private final AccountManager accountManager;
    private final ScoreManager scoreManager;
    private final TurnManager turnManager;
    private final Deck deck;
    private final RuleManager ruleManager;
    private final DrawMachine drawMachine;

    private GameVariant variant;
    private GameMode mode;
    private int targetLimit;
    private int currentRoundNumber;
    private Color activeColor;
    private FlipSide activeSide;
    private final Stack<Integer> penaltyStack;

    private Card pendingDrawnCard;
    private int pendingDrawnIndex;
    private boolean waitingInitialWildColor;
    private boolean roundActive;
    private boolean gameOver;
    private Player gameWinner;
    private RoundSummary lastRoundSummary;
    private final DynamicArray<String> actionLog;
    private String lastBannerEvent;

    public GameController(AccountManager accountManager) {
        this.accountManager = accountManager;
        this.scoreManager = new ScoreManager();
        this.turnManager = new TurnManager();
        this.deck = new Deck();
        this.ruleManager = new RuleManager(new ClassicRuleset());
        this.drawMachine = new DrawMachine();
        this.penaltyStack = new Stack<>();
        this.actionLog = new DynamicArray<>();
        this.variant = GameVariant.CLASSIC;
        this.mode = GameMode.SCORE;
        this.targetLimit = 500;
        this.activeColor = Color.RED;
        this.activeSide = FlipSide.LIGHT;
        this.pendingDrawnCard = null;
        this.pendingDrawnIndex = -1;
        this.waitingInitialWildColor = false;
        this.roundActive = false;
        this.gameOver = false;
        this.lastBannerEvent = "";
    }

    private Ruleset createRuleset(GameVariant v) {
        if (v == GameVariant.LABUBU) {
            return new LabubuRuleset();
        }
        if (v == GameVariant.FLIP) {
            return new FlipRuleset();
        }
        return new ClassicRuleset();
    }

    public void startNewGame(DynamicArray<Account> humanAccounts, int botCount,
                             GameMode mode, int targetLimit, GameVariant variant) {
        int totalPlayers = humanAccounts.size() + botCount;
        if (totalPlayers < 2 || totalPlayers > 10) {
            throw new IllegalArgumentException("Total players must be between 2 and 10");
        }
        if (targetLimit <= 0) {
            throw new IllegalArgumentException("Target limit must be positive");
        }
        this.variant = variant != null ? variant : GameVariant.CLASSIC;
        this.mode = mode != null ? mode : GameMode.SCORE;
        this.targetLimit = targetLimit;
        this.ruleManager.setRuleset(createRuleset(this.variant));
        this.turnManager.clear();
        this.actionLog.clear();
        this.currentRoundNumber = 0;
        this.gameOver = false;
        this.gameWinner = null;
        this.lastRoundSummary = null;

        for (int i = 0; i < humanAccounts.size(); i++) {
            this.turnManager.addPlayer(new HumanPlayer(humanAccounts.get(i)));
        }
        for (int i = 1; i <= botCount; i++) {
            this.turnManager.addPlayer(new BotPlayer("Bot_" + i));
        }

        addLog("New " + this.variant.name() + " game started (" + this.mode.name() + " limit: " + this.targetLimit + ")");
        startNextRound();
    }

    public void startNextRound() {
        if (gameOver) {
            return;
        }
        currentRoundNumber++;
        activeSide = FlipSide.LIGHT;
        penaltyStack.clear();
        pendingDrawnCard = null;
        pendingDrawnIndex = -1;
        waitingInitialWildColor = false;
        roundActive = true;
        lastRoundSummary = null;
        lastBannerEvent = "ROUND #" + currentRoundNumber + " STARTED";

        DoublyNode<Player> node = turnManager.getPlayers().getHead();
        for (int i = 0; i < turnManager.getPlayerCount(); i++) {
            Player p = node.getData();
            p.getHand().clear();
            p.setCalledUno(false);
            node = node.getNext();
        }
        turnManager.resetRoundOrder();

        deck.initDeck(ruleManager.getRuleset());
        node = turnManager.getPlayers().getHead();
        for (int i = 0; i < turnManager.getPlayerCount(); i++) {
            deck.dealInitialHand(node.getData());
            node = node.getNext();
        }

        Card startCard = deck.placeStartingCard(ruleManager.getRuleset());
        addLog("Round #" + currentRoundNumber + " starting card: " + startCard.displayLabel(activeSide));
        applyStartingCardEffect(startCard);
    }

    private void applyStartingCardEffect(Card startCard) {
        CardType type = startCard.getType(activeSide);
        activeColor = startCard.getColor(activeSide);
        Player firstPlayer = turnManager.getCurrentPlayer();

        if (type == CardType.SKIP) {
            addLog("Starting card SKIP: " + firstPlayer.getName() + " is skipped.");
            lastBannerEvent = firstPlayer.getName() + " SKIPPED!";
            turnManager.advanceTurn(1);
        } else if (type == CardType.REVERSE) {
            if (turnManager.getPlayerCount() == 2) {
                addLog("Starting card REVERSE (2 players): " + firstPlayer.getName() + " is skipped.");
                lastBannerEvent = "REVERSE! " + firstPlayer.getName() + " SKIPPED!";
                turnManager.advanceTurn(1);
            } else {
                turnManager.reverseDirection();
                addLog("Starting card REVERSE: direction is now COUNTER-CLOCKWISE.");
                lastBannerEvent = "DIRECTION REVERSED!";
            }
        } else if (type == CardType.DRAW_TWO || type == CardType.DRAW_ONE || type == CardType.DRAW_FIVE) {
            int count = ruleManager.penaltyValue(startCard, activeSide);
            drawMultipleCards(firstPlayer, count);
            addLog("Starting card +" + count + ": " + firstPlayer.getName() + " draws " + count + " cards and loses turn.");
            lastBannerEvent = firstPlayer.getName() + " DREW +" + count + "!";
            turnManager.advanceTurn(1);
        } else if (type == CardType.FLIP) {
            activeSide = activeSide.opposite();
            Color flippedColor = startCard.getColor(activeSide);
            activeColor = (flippedColor == null || flippedColor == Color.NONE)
                    ? ruleManager.getPlayableColors(activeSide)[0]
                    : flippedColor;
            addLog("Starting card FLIP: switched to " + activeSide.name() + " side (" + activeColor.name() + ").");
            lastBannerEvent = "FLIPPED TO " + activeSide.name() + " SIDE!";
        } else if (type == CardType.WILD) {
            if (firstPlayer.isBot()) {
                BotPlayer bot = (BotPlayer) firstPlayer;
                activeColor = bot.chooseBestColor(activeSide, ruleManager.getPlayableColors(activeSide), -1);
                addLog("Starting card WILD: " + bot.getName() + " chose " + activeColor.name() + ".");
                lastBannerEvent = "COLOR: " + activeColor.name();
            } else {
                activeColor = ruleManager.getPlayableColors(activeSide)[0];
                waitingInitialWildColor = true;
                lastBannerEvent = "CHOOSE STARTING COLOR";
            }
        }
    }

    public void chooseInitialWildColor(Color color) {
        if (!waitingInitialWildColor || color == null || color == Color.NONE) {
            return;
        }
        activeColor = color;
        waitingInitialWildColor = false;
        addLog(turnManager.getCurrentPlayer().getName() + " chose starting color: " + color.name());
        lastBannerEvent = "STARTING COLOR: " + color.name();
    }

    public DynamicArray<Integer> getPlayableCardIndices(Player player) {
        DynamicArray<Integer> indices = new DynamicArray<>();
        if (!roundActive || player == null) {
            return indices;
        }
        Card topCard = deck.getTopCard();
        for (int i = 0; i < player.getHand().size(); i++) {
            Card c = player.getHand().get(i);
            if (ruleManager.isValidPlay(c, topCard, activeColor, activeSide, player.getHand(), penaltyStack)) {
                indices.add(i);
            }
        }
        return indices;
    }

    public boolean isCardPlayable(Player player, int index) {
        if (!roundActive || player == null || index < 0 || index >= player.getHand().size()) {
            return false;
        }
        Card card = player.getHand().get(index);
        return ruleManager.isValidPlay(card, deck.getTopCard(), activeColor, activeSide, player.getHand(), penaltyStack);
    }

    public boolean playHumanCard(int cardIndex, Color chosenColor, Player targetPlayer) {
        if (!roundActive || waitingInitialWildColor || pendingDrawnCard != null) {
            return false;
        }
        Player current = turnManager.getCurrentPlayer();
        if (current == null || current.isBot()) {
            return false;
        }
        return executePlayCard(current, cardIndex, chosenColor, targetPlayer);
    }

    public boolean playDrawnCard(Color chosenColor, Player targetPlayer) {
        if (!roundActive || pendingDrawnCard == null) {
            return false;
        }
        Player current = turnManager.getCurrentPlayer();
        int idx = findCardIndex(current, pendingDrawnCard);
        if (idx == -1) {
            idx = pendingDrawnIndex;
        }
        pendingDrawnCard = null;
        pendingDrawnIndex = -1;
        return executePlayCard(current, idx, chosenColor, targetPlayer);
    }

    private int findCardIndex(Player player, Card target) {
        if (player == null || target == null) {
            return -1;
        }
        Node<Card> node = player.getHand().getHead();
        int idx = 0;
        while (node != null) {
            if (node.getData() == target) {
                return idx;
            }
            idx++;
            node = node.getNext();
        }
        return -1;
    }

    public void passAfterDraw() {
        if (!roundActive || pendingDrawnCard == null) {
            return;
        }
        Player current = turnManager.getCurrentPlayer();
        pendingDrawnCard = null;
        pendingDrawnIndex = -1;
        addLog(current.getName() + " kept the drawn card and passed.");
        turnManager.advanceTurn(1);
    }

    public String drawHumanCard() {
        if (!roundActive || waitingInitialWildColor || pendingDrawnCard != null) {
            return "";
        }
        Player current = turnManager.getCurrentPlayer();
        if (current == null || current.isBot()) {
            return "";
        }
        if (!penaltyStack.isEmpty()) {
            int penalty = scoreManager.sumPenalty(penaltyStack);
            drawMultipleCards(current, penalty);
            current.setCalledUno(false);
            String msg = current.getName() + " drew " + penalty + " penalty cards.";
            addLog(msg);
            lastBannerEvent = current.getName() + " DREW +" + penalty + "!";
            turnManager.advanceTurn(1);
            return msg;
        }
        Card drawn = deck.drawCard();
        if (drawn == null) {
            String msg = "No cards left in deck. " + current.getName() + " passed.";
            addLog(msg);
            turnManager.advanceTurn(1);
            return msg;
        }
        current.getHand().addLast(drawn);
        current.setCalledUno(false);
        if (ruleManager.isValidPlay(drawn, deck.getTopCard(), activeColor, activeSide, current.getHand(), penaltyStack)) {
            pendingDrawnCard = drawn;
            pendingDrawnIndex = current.getHand().size() - 1;
            String msg = current.getName() + " drew " + drawn.displayLabel(activeSide) + " (playable!).";
            addLog(msg);
            lastBannerEvent = "DRAWN CARD IS PLAYABLE!";
            return msg;
        }
        String msg = current.getName() + " drew 1 card.";
        addLog(msg);
        turnManager.advanceTurn(1);
        return msg;
    }

    public DrawMachineResult useDrawMachine() {
        if (!roundActive || penaltyStack.isEmpty()) {
            return null;
        }
        Player current = turnManager.getCurrentPlayer();
        int penalty = scoreManager.sumPenalty(penaltyStack);
        DrawMachine.Outcome outcome = drawMachine.spin();
        String msg;
        if (outcome == DrawMachine.Outcome.DRAW_CARDS) {
            drawMultipleCards(current, penalty);
            current.setCalledUno(false);
            msg = "Draw Machine: " + current.getName() + " draws " + penalty + " cards and loses turn!";
            lastBannerEvent = "MACHINE: DRAW " + penalty + " CARDS!";
            turnManager.advanceTurn(1);
        } else if (outcome == DrawMachine.Outcome.LOSE_TURN) {
            msg = "Draw Machine: " + current.getName() + " avoids cards, but loses turn!";
            lastBannerEvent = "MACHINE: LOSE TURN!";
            turnManager.advanceTurn(1);
        } else {
            msg = "Draw Machine: NO PENALTY! " + current.getName() + " plays normally!";
            lastBannerEvent = "MACHINE: NO PENALTY!";
        }
        addLog(msg);
        return new DrawMachineResult(outcome, penalty, msg);
    }

    public String executeBotTurn() {
        if (!roundActive || waitingInitialWildColor) {
            return "";
        }
        Player current = turnManager.getCurrentPlayer();
        if (current == null || !current.isBot()) {
            return "";
        }
        DynamicArray<Integer> validIndices = getPlayableCardIndices(current);
        RoundState state = new RoundState(
                deck.getTopCard(),
                activeColor,
                activeSide,
                !penaltyStack.isEmpty(),
                validIndices,
                ruleManager.getPlayableColors(activeSide),
                turnManager.getPlayers()
        );
        PlayerAction action = current.chooseAction(state);
        if (action.getActionType() == PlayerAction.ActionType.PLAY_CARD) {
            if (current.getHand().size() == 2) {
                current.setCalledUno(true);
            }
            executePlayCard(current, action.getCardIndex(), action.getChosenColor(), action.getTargetPlayer());
            return actionLog.get(actionLog.size() - 1);
        }

        if (!penaltyStack.isEmpty()) {
            int penalty = scoreManager.sumPenalty(penaltyStack);
            drawMultipleCards(current, penalty);
            current.setCalledUno(false);
            String msg = current.getName() + " drew " + penalty + " penalty cards.";
            addLog(msg);
            lastBannerEvent = current.getName() + " DREW +" + penalty + "!";
            turnManager.advanceTurn(1);
            return msg;
        }

        Card drawn = deck.drawCard();
        if (drawn == null) {
            String msg = current.getName() + " passed (deck empty).";
            addLog(msg);
            turnManager.advanceTurn(1);
            return msg;
        }
        current.getHand().addLast(drawn);
        current.setCalledUno(false);
        int drawnIdx = current.getHand().size() - 1;
        if (ruleManager.isValidPlay(drawn, deck.getTopCard(), activeColor, activeSide, current.getHand(), penaltyStack)) {
            BotPlayer bot = (BotPlayer) current;
            Color bestColor = bot.chooseBestColor(activeSide, ruleManager.getPlayableColors(activeSide), drawnIdx);
            Player target = ruleManager.requiresTargetPlayer(drawn, activeSide)
                    ? bot.chooseSwapTarget(turnManager.getPlayers())
                    : null;
            if (current.getHand().size() == 2) {
                current.setCalledUno(true);
            }
            addLog(current.getName() + " drew a playable card and played it immediately!");
            executePlayCard(current, drawnIdx, bestColor, target);
            return actionLog.get(actionLog.size() - 1);
        }
        String msg = current.getName() + " drew 1 card.";
        addLog(msg);
        turnManager.advanceTurn(1);
        return msg;
    }

    private boolean executePlayCard(Player player, int cardIndex, Color chosenColor, Player targetPlayer) {
        if (cardIndex < 0 || cardIndex >= player.getHand().size()) {
            return false;
        }
        Card card = player.getHand().get(cardIndex);
        if (!ruleManager.isValidPlay(card, deck.getTopCard(), activeColor, activeSide, player.getHand(), penaltyStack)) {
            return false;
        }
        CardType type = card.getType(activeSide);
        if (ruleManager.isWildCard(card, activeSide)) {
            if (chosenColor == null || chosenColor == Color.NONE) {
                chosenColor = ruleManager.getPlayableColors(activeSide)[0];
            }
            card.setColor(activeSide, chosenColor);
            activeColor = chosenColor;
        } else {
            activeColor = card.getColor(activeSide);
        }

        player.getHand().removeAt(cardIndex);
        deck.playToDiscard(card);

        if (player.getHand().isEmpty()) {
            addLog(player.getName() + " played " + card.displayLabel(activeSide) + " and won the round!");
            finishRound(player);
            return true;
        }

        boolean hadOneCardBeforeEffect = (player.getHand().size() == 1);
        boolean hadCalledUno = player.hasCalledUno();

        applyPlayedCardEffect(player, card, type, chosenColor, targetPlayer);

        if (hadOneCardBeforeEffect && player.getHand().size() == 1) {
            if (hadCalledUno) {
                addLog(player.getName() + " shouted UNO!");
            } else {
                drawMultipleCards(player, 2);
                player.setCalledUno(false);
                addLog(player.getName() + " forgot to call UNO! Penalty: +2 cards.");
                lastBannerEvent = "FORGOT UNO! " + player.getName() + " DREW +2 PENALTY CARDS!";
            }
        }
        return true;
    }

    private void applyPlayedCardEffect(Player player, Card card, CardType type, Color chosenColor, Player targetPlayer) {
        String label = card.displayLabel(activeSide);
        if (type == CardType.SKIP) {
            Player skipped = turnManager.peekNextPlayer();
            addLog(player.getName() + " played " + label + " (" + skipped.getName() + " skipped).");
            lastBannerEvent = skipped.getName() + " SKIPPED!";
            turnManager.applySkip();
        } else if (type == CardType.REVERSE) {
            addLog(player.getName() + " played " + label + ".");
            lastBannerEvent = turnManager.getPlayerCount() == 2 ? "REVERSE (SKIP)!" : "DIRECTION REVERSED!";
            turnManager.applyReverse();
        } else if (type == CardType.SKIP_EVERYONE) {
            addLog(player.getName() + " played " + label + " and plays again!");
            lastBannerEvent = "SKIP EVERYONE! " + player.getName() + " AGAIN!";
            turnManager.applySkipEveryone();
        } else if (type == CardType.FLIP) {
            activeSide = activeSide.opposite();
            Color newColor = card.getColor(activeSide);
            activeColor = (newColor == null || newColor == Color.NONE)
                    ? ruleManager.getPlayableColors(activeSide)[0]
                    : newColor;
            addLog(player.getName() + " played FLIP! Switched to " + activeSide.name() + " side (" + activeColor.name() + ").");
            lastBannerEvent = "FLIPPED TO " + activeSide.name() + " SIDE!";
            turnManager.advanceTurn(1);
        } else if (type == CardType.WILD_SWAP_HANDS) {
            Player swapTarget = targetPlayer;
            if (swapTarget == null || swapTarget == player) {
                swapTarget = turnManager.peekNextPlayer();
            }
            player.swapHandWith(swapTarget);
            addLog(player.getName() + " played SWAP HANDS with " + swapTarget.getName() + " (Color: " + activeColor.name() + ").");
            lastBannerEvent = "HANDS SWAPPED WITH " + swapTarget.getName() + "!";
            turnManager.advanceTurn(1);
        } else if (type == CardType.WILD_DRAW_COLOR) {
            Player victim = turnManager.peekNextPlayer();
            int drawnCount = drawUntilColor(victim, activeColor);
            victim.setCalledUno(false);
            addLog(player.getName() + " played WILD DRAW COLOR (" + activeColor.name() + "). "
                    + victim.getName() + " drew " + drawnCount + " cards and lost turn!");
            lastBannerEvent = victim.getName() + " DREW " + drawnCount + " UNTIL " + activeColor.name() + "!";
            turnManager.applySkip();
        } else if (ruleManager.isDrawCard(card, activeSide)) {
            int val = ruleManager.penaltyValue(card, activeSide);
            penaltyStack.push(val);
            int total = peekPendingPenalty();
            addLog(player.getName() + " played " + label + " (Color: " + activeColor.name() + ", Penalty Stack: +" + total + ").");
            lastBannerEvent = "PENALTY STACK: +" + total + "!";
            turnManager.advanceTurn(1);
        } else if (type == CardType.WILD) {
            addLog(player.getName() + " played WILD and chose " + activeColor.name() + ".");
            lastBannerEvent = "COLOR CHANGED TO " + activeColor.name();
            turnManager.advanceTurn(1);
        } else {
            addLog(player.getName() + " played " + label + ".");
            lastBannerEvent = "";
            turnManager.advanceTurn(1);
        }
    }

    private int drawUntilColor(Player victim, Color targetColor) {
        int count = 0;
        while (true) {
            Card c = deck.drawCard();
            if (c == null) {
                break;
            }
            victim.getHand().addLast(c);
            count++;
            if (c.getColor(activeSide) == targetColor) {
                break;
            }
        }
        return count;
    }

    private void drawMultipleCards(Player player, int count) {
        for (int i = 0; i < count; i++) {
            Card c = deck.drawCard();
            if (c != null) {
                player.getHand().addLast(c);
            }
        }
    }

    private void finishRound(Player winner) {
        roundActive = false;
        penaltyStack.clear();
        pendingDrawnCard = null;
        pendingDrawnIndex = -1;
        waitingInitialWildColor = false;

        int pointsAwarded = scoreManager.awardRoundWinner(
                winner, turnManager.getPlayers(), ruleManager.getRuleset(), activeSide
        );

        DynamicArray<RoundSummary.PlayerEntry> entries = new DynamicArray<>();
        DoublyNode<Player> node = turnManager.getPlayers().getHead();
        for (int i = 0; i < turnManager.getPlayerCount(); i++) {
            Player p = node.getData();
            int contributed = (p == winner) ? 0
                    : scoreManager.calcHandScore(p.getHand().getHead(), ruleManager.getRuleset(), activeSide);
            DynamicArray<Card> remaining = new DynamicArray<>();
            Node<Card> cNode = p.getHand().getHead();
            while (cNode != null) {
                remaining.add(cNode.getData());
                cNode = cNode.getNext();
            }
            entries.add(new RoundSummary.PlayerEntry(p, contributed, remaining, p.getCurrentGameScore()));
            node = node.getNext();
        }

        checkGameOver();
        if (gameOver) {
            persistGameResults();
        }

        lastRoundSummary = new RoundSummary(
                currentRoundNumber,
                winner,
                pointsAwarded,
                activeSide,
                gameOver,
                gameWinner,
                entries
        );
        lastBannerEvent = winner.getName() + " WON ROUND #" + currentRoundNumber + " (+" + pointsAwarded + " PTS)";
    }

    private void checkGameOver() {
        if (mode == GameMode.SCORE) {
            DoublyNode<Player> node = turnManager.getPlayers().getHead();
            for (int i = 0; i < turnManager.getPlayerCount(); i++) {
                Player p = node.getData();
                if (p.getCurrentGameScore() >= targetLimit) {
                    gameOver = true;
                    gameWinner = p;
                    return;
                }
                node = node.getNext();
            }
        } else if (mode == GameMode.ROUNDS && currentRoundNumber >= targetLimit) {
            gameOver = true;
            DoublyNode<Player> node = turnManager.getPlayers().getHead();
            Player best = node.getData();
            for (int i = 1; i < turnManager.getPlayerCount(); i++) {
                node = node.getNext();
                if (node.getData().getCurrentGameScore() > best.getCurrentGameScore()) {
                    best = node.getData();
                }
            }
            gameWinner = best;
        }
    }

    private void persistGameResults() {
        DoublyNode<Player> node = turnManager.getPlayers().getHead();
        for (int i = 0; i < turnManager.getPlayerCount(); i++) {
            Player p = node.getData();
            if (!p.isBot() && p.getAccount() != null) {
                boolean won = (p == gameWinner);
                accountManager.recordGameStats(p.getAccount(), p.getCurrentGameScore(), won);
            }
            node = node.getNext();
        }
        if (gameWinner != null) {
            accountManager.getDatabaseManager().saveGameHistory(
                    variant.name(),
                    mode.name(),
                    targetLimit,
                    gameWinner.getName(),
                    gameWinner.getCurrentGameScore(),
                    currentRoundNumber
            );
        }
    }

    public void callUno(Player player) {
        if (player != null && player.getHand().size() <= 2) {
            player.setCalledUno(true);
            addLog(player.getName() + " called UNO!");
            lastBannerEvent = player.getName() + " CALLED UNO!";
        }
    }

    public void sortPlayerHand(Player player) {
        if (player == null) {
            return;
        }
        final FlipSide side = activeSide;
        player.getHand().sort(new Comparator<Card>() {
            @Override
            public int compare(Card a, Card b) {
                int colorCmp = a.getColor(side).ordinal() - b.getColor(side).ordinal();
                if (colorCmp != 0) {
                    return colorCmp;
                }
                int typeCmp = a.getType(side).ordinal() - b.getType(side).ordinal();
                if (typeCmp != 0) {
                    return typeCmp;
                }
                return a.getValue(side) - b.getValue(side);
            }
        });
    }

    public void cheatGiveCard(CardType type, Color color, int value) {
        if (!roundActive) {
            return;
        }
        Player current = turnManager.getCurrentPlayer();
        if (current == null) {
            return;
        }
        Card card = buildCheatCard(type, color, value);
        current.getHand().addLast(card);
        if (current.getHand().size() > 2) {
            current.setCalledUno(false);
        }
        addLog("[CHEAT] Gave " + card.displayLabel(activeSide) + " to " + current.getName());
    }

    public void cheatSetTopCard(CardType type, Color color, int value) {
        if (!roundActive) {
            return;
        }
        Card card = buildCheatCard(type, color, value);
        deck.playToDiscard(card);
        if (color != null && color != Color.NONE) {
            activeColor = color;
        } else {
            activeColor = ruleManager.getPlayableColors(activeSide)[0];
        }
        addLog("[CHEAT] Top card set to " + card.displayLabel(activeSide) + " (Active Color: " + activeColor.name() + ")");
    }

    public void cheatEmptyDeck() {
        if (!roundActive) {
            return;
        }
        deck.emptyToOneCard();
        addLog("[CHEAT] Draw deck reduced to " + deck.getDrawCount() + " card.");
    }

    public void cheatWinRound() {
        if (!roundActive) {
            return;
        }
        Player current = turnManager.getCurrentPlayer();
        if (current == null) {
            return;
        }
        while (current.getHand().size() > 1) {
            current.getHand().removeAt(current.getHand().size() - 1);
        }
        if (!current.getHand().isEmpty()) {
            current.getHand().removeAt(0);
        }
        addLog("[CHEAT] Instant round win triggered for " + current.getName());
        finishRound(current);
    }

    private Card buildCheatCard(CardType type, Color color, int value) {
        Color effectiveColor = ruleManager.isWildCard(new Card(color, type, value), FlipSide.LIGHT)
                ? Color.NONE : color;
        int scoreVal = type == CardType.NUMBER ? value : 20;
        if (variant == GameVariant.FLIP) {
            if (activeSide == FlipSide.DARK) {
                return new Card(Color.RED, CardType.NUMBER, 1, effectiveColor, type, scoreVal);
            }
            return new Card(effectiveColor, type, scoreVal, Color.PINK, CardType.NUMBER, 1);
        }
        return new Card(effectiveColor, type, scoreVal);
    }

    public int peekPendingPenalty() {
        return peekPenaltyRecursive(penaltyStack);
    }

    private int peekPenaltyRecursive(Stack<Integer> stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        int val = stack.pop();
        int total = val + peekPenaltyRecursive(stack);
        stack.push(val);
        return total;
    }

    public boolean hasPendingPenalty() {
        return !penaltyStack.isEmpty();
    }

    public DynamicArray<Account> getLeaderboard() {
        return scoreManager.getRanking(accountManager.getAccounts());
    }

    public DynamicArray<String> getRecentGames() {
        return accountManager.getDatabaseManager().loadRecentGames(6);
    }

    public void quitGame() {
        roundActive = false;
        pendingDrawnCard = null;
        pendingDrawnIndex = -1;
        waitingInitialWildColor = false;
    }

    private void addLog(String message) {
        actionLog.add(message);
        if (actionLog.size() > 80) {
            actionLog.removeAt(0);
        }
    }

    public AccountManager getAccountManager() { return accountManager; }
    public ScoreManager getScoreManager() { return scoreManager; }
    public TurnManager getTurnManager() { return turnManager; }
    public Deck getDeck() { return deck; }
    public RuleManager getRuleManager() { return ruleManager; }
    public DrawMachine getDrawMachine() { return drawMachine; }
    public GameVariant getVariant() { return variant; }
    public GameMode getMode() { return mode; }
    public int getTargetLimit() { return targetLimit; }
    public int getCurrentRoundNumber() { return currentRoundNumber; }
    public Color getActiveColor() { return activeColor; }
    public FlipSide getActiveSide() { return activeSide; }
    public Card getPendingDrawnCard() { return pendingDrawnCard; }
    public boolean isWaitingInitialWildColor() { return waitingInitialWildColor; }
    public boolean isRoundActive() { return roundActive; }
    public boolean isGameOver() { return gameOver; }
    public Player getGameWinner() { return gameWinner; }
    public RoundSummary getLastRoundSummary() { return lastRoundSummary; }
    public DynamicArray<String> getActionLog() { return actionLog; }
    public String getLastBannerEvent() { return lastBannerEvent; }
}