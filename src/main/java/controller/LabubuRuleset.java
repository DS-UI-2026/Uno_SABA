package controller;

import model.Card;
import model.CardType;
import model.Color;
import model.FlipSide;
import model.GameVariant;
import model.SinglyLinkedList;
import model.Stack;

public class LabubuRuleset extends ClassicRuleset {
    @Override
    public GameVariant getVariant() {
        return GameVariant.LABUBU;
    }

    @Override
    public Card[] buildDeckCards() {
        Card[] classicCards = super.buildDeckCards();
        Card[] cards = new Card[classicCards.length + 4];
        for (int i = 0; i < classicCards.length; i++) {
            cards[i] = classicCards[i];
        }
        for (int i = 0; i < 4; i++) {
            cards[classicCards.length + i] = new Card(Color.NONE, CardType.WILD_SWAP_HANDS, 50);
        }
        return cards;
    }

    @Override
    public boolean isValidPlay(Card card, Card topCard, Color activeColor, FlipSide activeSide,
                               SinglyLinkedList<Card> hand, Stack<Integer> penaltyStack) {
        if (card != null && penaltyStack.isEmpty() && card.getType(activeSide) == CardType.WILD_SWAP_HANDS) {
            return true;
        }
        return super.isValidPlay(card, topCard, activeColor, activeSide, hand, penaltyStack);
    }

    @Override
    public boolean isWildCard(Card card, FlipSide activeSide) {
        return super.isWildCard(card, activeSide) || card.getType(activeSide) == CardType.WILD_SWAP_HANDS;
    }

    @Override
    public boolean requiresTargetPlayer(Card card, FlipSide activeSide) {
        return card.getType(activeSide) == CardType.WILD_SWAP_HANDS;
    }

    @Override
    public boolean canStartRoundWith(Card card, FlipSide activeSide) {
        return super.canStartRoundWith(card, activeSide)
                && card.getType(activeSide) != CardType.WILD_SWAP_HANDS;
    }

    @Override
    public int cardScore(Card card, FlipSide activeSide) {
        if (card.getType(activeSide) == CardType.WILD_SWAP_HANDS) {
            return 50;
        }
        return super.cardScore(card, activeSide);
    }
}
