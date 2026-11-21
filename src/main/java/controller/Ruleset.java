package controller;

import model.Card;
import model.Color;
import model.FlipSide;
import model.GameVariant;
import model.SinglyLinkedList;
import model.Stack;

public interface Ruleset {
    GameVariant getVariant();
    Card[] buildDeckCards();
    boolean isValidPlay(Card card, Card topCard, Color activeColor, FlipSide activeSide,
                        SinglyLinkedList<Card> hand, Stack<Integer> penaltyStack);
    boolean isDrawCard(Card card, FlipSide activeSide);
    boolean isWildCard(Card card, FlipSide activeSide);
    boolean requiresTargetPlayer(Card card, FlipSide activeSide);
    boolean canStartRoundWith(Card card, FlipSide activeSide);
    int penaltyValue(Card card, FlipSide activeSide);
    int cardScore(Card card, FlipSide activeSide);
    Color[] getPlayableColors(FlipSide activeSide);
}
