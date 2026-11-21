package controller;

import model.Card;
import model.CardType;
import model.Color;
import model.FlipSide;
import model.Player;
import model.Queue;
import model.Stack;

import java.util.Random;

public class Deck {
    private Queue<Card> drawQueue = new Queue<>();
    private Stack<Card> discardPile = new Stack<>();
    private final Random random = new Random();

    public void initDeck(Ruleset ruleset) {
        drawQueue = new Queue<>();
        discardPile = new Stack<>();
        Card[] cards = ruleset.buildDeckCards();
        shuffle(cards, cards.length);
        enqueueAll(cards, cards.length);
    }

    public void initDeck() {
        initDeck(new ClassicRuleset());
    }

    private void shuffle(Card[] cards, int count) {
        for (int i = count - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    public void dealInitialHand(Player player) {
        for (int i = 0; i < 7; i++) {
            Card c = drawCard();
            if (c != null) {
                player.getHand().addLast(c);
            }
        }
    }

    private void enqueueAll(Card[] cards, int count) {
        for (int i = 0; i < count; i++) {
            drawQueue.enqueue(cards[i]);
        }
    }

    public Card drawCard() {
        if (drawQueue.isEmpty()) {
            rebuildFromDiscardPile();
        }
        if (drawQueue.isEmpty()) {
            return null;
        }
        return drawQueue.dequeue();
    }

    public void reshuffleDrawQueue() {
        int count = drawQueue.size();
        if (count <= 1) {
            return;
        }
        Card[] cards = new Card[count];
        for (int i = 0; i < count; i++) {
            cards[i] = drawQueue.dequeue();
        }
        shuffle(cards, count);
        enqueueAll(cards, count);
    }

    public void rebuildFromDiscardPile() {
        if (discardPile.size() <= 1) {
            return;
        }
        Card topCard = discardPile.pop();
        int count = discardPile.size();
        Card[] cards = new Card[count];
        for (int i = 0; i < count; i++) {
            Card card = discardPile.pop();
            resetWildColors(card);
            cards[i] = card;
        }
        shuffle(cards, count);
        enqueueAll(cards, count);
        discardPile.push(topCard);
    }

    private void resetWildColors(Card card) {
        if (isWildType(card.getType())) {
            card.setColor(Color.NONE);
        }
        if (card.hasDarkSide() && isWildType(card.getDarkType())) {
            card.setDarkColor(Color.NONE);
        }
    }

    private boolean isWildType(CardType type) {
        return type == CardType.WILD
                || type == CardType.WILD_DRAW_FOUR
                || type == CardType.WILD_SWAP_HANDS
                || type == CardType.WILD_DRAW_TWO
                || type == CardType.WILD_DRAW_COLOR;
    }

    public Card placeStartingCard(Ruleset ruleset) {
        Card card = drawCard();
        int guard = 0;
        while (card != null && !ruleset.canStartRoundWith(card, FlipSide.LIGHT) && guard < 200) {
            drawQueue.enqueue(card);
            reshuffleDrawQueue();
            card = drawCard();
            guard++;
        }
        if (card != null) {
            discardPile.push(card);
        }
        return card;
    }

    public void emptyToOneCard() {
        while (drawQueue.size() > 1) {
            drawQueue.dequeue();
        }
    }

    public void playToDiscard(Card card) {
        discardPile.push(card);
    }

    public Card getTopCard() {
        return discardPile.isEmpty() ? null : discardPile.peek();
    }

    public int getDrawCount() { return drawQueue.size(); }
    public int getDiscardCount() { return discardPile.size(); }
}
