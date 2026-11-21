package controller;

import model.Card;
import model.CardType;
import model.Color;
import model.FlipSide;
import model.GameVariant;
import model.Node;
import model.SinglyLinkedList;
import model.Stack;

import java.util.Random;

public class FlipRuleset implements Ruleset {
    private final Random random = new Random();

    @Override
    public GameVariant getVariant() {
        return GameVariant.FLIP;
    }

    @Override
    public Card[] buildDeckCards() {
        Card[] lightNonFlip = new Card[104];
        Card[] darkNonFlip = new Card[104];
        Card[] lightFlips = new Card[8];
        Card[] darkFlips = new Card[8];

        Color[] lightColors = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
        Color[] darkColors = {Color.PINK, Color.TEAL, Color.ORANGE, Color.PURPLE};

        int li = 0;
        int lf = 0;
        for (Color c : lightColors) {
            for (int v = 1; v <= 9; v++) {
                lightNonFlip[li++] = new Card(c, CardType.NUMBER, v);
                lightNonFlip[li++] = new Card(c, CardType.NUMBER, v);
            }
            for (int i = 0; i < 2; i++) {
                lightNonFlip[li++] = new Card(c, CardType.DRAW_ONE, 10);
                lightNonFlip[li++] = new Card(c, CardType.SKIP, 20);
                lightNonFlip[li++] = new Card(c, CardType.REVERSE, 20);
                lightFlips[lf++] = new Card(c, CardType.FLIP, 20);
            }
        }
        for (int i = 0; i < 4; i++) {
            lightNonFlip[li++] = new Card(Color.NONE, CardType.WILD, 50);
            lightNonFlip[li++] = new Card(Color.NONE, CardType.WILD_DRAW_TWO, 50);
        }

        int di = 0;
        int df = 0;
        for (Color c : darkColors) {
            for (int v = 1; v <= 9; v++) {
                darkNonFlip[di++] = new Card(c, CardType.NUMBER, v);
                darkNonFlip[di++] = new Card(c, CardType.NUMBER, v);
            }
            for (int i = 0; i < 2; i++) {
                darkNonFlip[di++] = new Card(c, CardType.DRAW_FIVE, 20);
                darkNonFlip[di++] = new Card(c, CardType.SKIP_EVERYONE, 30);
                darkNonFlip[di++] = new Card(c, CardType.REVERSE, 20);
                darkFlips[df++] = new Card(c, CardType.FLIP, 20);
            }
        }
        for (int i = 0; i < 4; i++) {
            darkNonFlip[di++] = new Card(Color.NONE, CardType.WILD, 50);
            darkNonFlip[di++] = new Card(Color.NONE, CardType.WILD_DRAW_COLOR, 60);
        }

        shuffleArray(darkNonFlip);
        shuffleArray(darkFlips);

        Card[] combined = new Card[112];
        int idx = 0;
        for (int i = 0; i < 104; i++) {
            combined[idx++] = new Card(
                    lightNonFlip[i].getColor(),
                    lightNonFlip[i].getType(),
                    lightNonFlip[i].getValue(),
                    darkNonFlip[i].getColor(),
                    darkNonFlip[i].getType(),
                    darkNonFlip[i].getValue()
            );
        }
        for (int i = 0; i < 8; i++) {
            combined[idx++] = new Card(
                    lightFlips[i].getColor(),
                    lightFlips[i].getType(),
                    lightFlips[i].getValue(),
                    darkFlips[i].getColor(),
                    darkFlips[i].getType(),
                    darkFlips[i].getValue()
            );
        }
        return combined;
    }

    private void shuffleArray(Card[] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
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
        if (type == CardType.WILD_DRAW_TWO || type == CardType.WILD_DRAW_COLOR || type == CardType.WILD_DRAW_FOUR) {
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
        return type == CardType.DRAW_ONE
                || type == CardType.WILD_DRAW_TWO
                || type == CardType.DRAW_FIVE
                || type == CardType.DRAW_TWO
                || type == CardType.WILD_DRAW_FOUR;
    }

    @Override
    public boolean isWildCard(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        return type == CardType.WILD
                || type == CardType.WILD_DRAW_TWO
                || type == CardType.WILD_DRAW_COLOR
                || type == CardType.WILD_DRAW_FOUR;
    }

    @Override
    public boolean requiresTargetPlayer(Card card, FlipSide activeSide) {
        return false;
    }

    @Override
    public boolean canStartRoundWith(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        return type != CardType.WILD_DRAW_TWO
                && type != CardType.WILD_DRAW_COLOR
                && type != CardType.WILD_DRAW_FOUR;
    }

    @Override
    public int penaltyValue(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        if (type == CardType.DRAW_ONE) {
            return 1;
        }
        if (type == CardType.DRAW_TWO || type == CardType.WILD_DRAW_TWO) {
            return 2;
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return 4;
        }
        if (type == CardType.DRAW_FIVE) {
            return 5;
        }
        return 0;
    }

    @Override
    public int cardScore(Card card, FlipSide activeSide) {
        CardType type = card.getType(activeSide);
        switch (type) {
            case NUMBER:
                return card.getValue(activeSide);
            case DRAW_ONE:
                return 10;
            case SKIP:
            case REVERSE:
            case FLIP:
            case DRAW_TWO:
            case DRAW_FIVE:
                return 20;
            case SKIP_EVERYONE:
                return 30;
            case WILD:
            case WILD_DRAW_TWO:
            case WILD_DRAW_FOUR:
                return 50;
            case WILD_DRAW_COLOR:
                return 60;
            default:
                return 20;
        }
    }

    @Override
    public Color[] getPlayableColors(FlipSide activeSide) {
        return Color.colorsForSide(activeSide);
    }

    private boolean handHasColor(SinglyLinkedList<Card> hand, Color color, FlipSide activeSide) {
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
