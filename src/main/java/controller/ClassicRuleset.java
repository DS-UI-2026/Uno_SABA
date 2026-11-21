package controller;

import model.Card;
import model.CardType;
import model.Color;
import model.FlipSide;
import model.GameVariant;
import model.Node;
import model.SinglyLinkedList;
import model.Stack;

public class ClassicRuleset implements Ruleset {
    @Override
    public GameVariant getVariant() {
        return GameVariant.CLASSIC;
    }

    @Override
    public Card[] buildDeckCards() {
        Card[] cards = new Card[108];
        Color[] colors = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
        int index = 0;
        for (Color color : colors) {
            cards[index++] = new Card(color, CardType.NUMBER, 0);
            for (int value = 1; value <= 9; value++) {
                cards[index++] = new Card(color, CardType.NUMBER, value);
                cards[index++] = new Card(color, CardType.NUMBER, value);
            }
            for (int i = 0; i < 2; i++) {
                cards[index++] = new Card(color, CardType.SKIP, 20);
                cards[index++] = new Card(color, CardType.REVERSE, 20);
                cards[index++] = new Card(color, CardType.DRAW_TWO, 20);
            }
        }
        for (int i = 0; i < 4; i++) {
            cards[index++] = new Card(Color.NONE, CardType.WILD, 50);
            cards[index++] = new Card(Color.NONE, CardType.WILD_DRAW_FOUR, 50);
        }
        return cards;
    }

    @Override
    public boolean isValidPlay(Card card, Card topCard, Color activeColor, FlipSide activeSide,
                               SinglyLinkedList<Card> hand, Stack<Integer> penaltyStack) {
        if (card == null || topCard == null) {
            return false;
        }
        CardType type = card.getType(activeSide);
        if (!penaltyStack.isEmpty()) {
            return isDrawCard(card, activeSide);
        }
        if (type == CardType.WILD) {
            return true;
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return !handHasColor(hand, activeColor, activeSide);
        }
        if (activeColor != Color.NONE && card.getColor(activeSide) == activeColor) {
            return true;
        }
        if (type == CardType.NUMBER) {
            return topCard.getType(activeSide) == CardType.NUMBER
                    && card.getValue(activeSide) == topCard.getValue(activeSide);
        }
        return type == topCard.getType(activeSide);
    }

    @Override
    public boolean isDrawCard(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        return type == CardType.DRAW_TWO || type == CardType.WILD_DRAW_FOUR;
    }

    @Override
    public boolean isWildCard(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        return type == CardType.WILD || type == CardType.WILD_DRAW_FOUR;
    }

    @Override
    public boolean requiresTargetPlayer(Card card, FlipSide activeSide) {
        return false;
    }

    @Override
    public boolean canStartRoundWith(Card card, FlipSide activeSide) {
        return card.getType(activeSide) != CardType.WILD_DRAW_FOUR;
    }

    @Override
    public int penaltyValue(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        if (type == CardType.DRAW_TWO) {
            return 2;
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return 4;
        }
        return 0;
    }

    @Override
    public int cardScore(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        if (type == CardType.NUMBER) {
            return card.getValue(activeSide);
        }
        if (type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            return 50;
        }
        return 20;
    }

    @Override
    public Color[] getPlayableColors(FlipSide activeSide) {
        return Color.lightColors();
    }

    protected boolean handHasColor(SinglyLinkedList<Card> hand, Color color, FlipSide activeSide) {
        if (color == null || color == Color.NONE) {
            return false;
        }
        Node<Card> node = hand.getHead();
        while (node != null) {
            if (node.getData().getColor(activeSide) == color) {
                return true;
            }
            node = node.getNext();
        }
        return false;
    }
}
