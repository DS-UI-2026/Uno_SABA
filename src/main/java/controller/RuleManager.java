package controller;

import model.Card;
import model.Color;
import model.FlipSide;
import model.SinglyLinkedList;
import model.Stack;

public class RuleManager {
    private Ruleset ruleset;

    public RuleManager() {
        this.ruleset = new ClassicRuleset();
    }

    public RuleManager(Ruleset ruleset) {
        this.ruleset = ruleset != null ? ruleset : new ClassicRuleset();
    }

    public Ruleset getRuleset() {
        return ruleset;
    }

    public void setRuleset(Ruleset ruleset) {
        this.ruleset = ruleset != null ? ruleset : new ClassicRuleset();
    }

    public boolean isValidPlay(Card card, Card topCard, Color activeColor,
                               SinglyLinkedList<Card> hand, Stack<Integer> penaltyStack) {
        return ruleset.isValidPlay(card, topCard, activeColor, FlipSide.LIGHT, hand, penaltyStack);
    }

    public boolean isValidPlay(Card card, Card topCard, Color activeColor, FlipSide activeSide,
                               SinglyLinkedList<Card> hand, Stack<Integer> penaltyStack) {
        return ruleset.isValidPlay(card, topCard, activeColor, activeSide, hand, penaltyStack);
    }

    public boolean isDrawCard(Card card) {
        return ruleset.isDrawCard(card, FlipSide.LIGHT);
    }

    public boolean isDrawCard(Card card, FlipSide activeSide) {
        return ruleset.isDrawCard(card, activeSide);
    }

    public boolean isWildCard(Card card) {
        return ruleset.isWildCard(card, FlipSide.LIGHT);
    }

    public boolean isWildCard(Card card, FlipSide activeSide) {
        return ruleset.isWildCard(card, activeSide);
    }

    public boolean requiresTargetPlayer(Card card, FlipSide activeSide) {
        return ruleset.requiresTargetPlayer(card, activeSide);
    }

    public int penaltyValue(Card card) {
        return ruleset.penaltyValue(card, FlipSide.LIGHT);
    }

    public int penaltyValue(Card card, FlipSide activeSide) {
        return ruleset.penaltyValue(card, activeSide);
    }

    public Color[] getPlayableColors(FlipSide activeSide) {
        return ruleset.getPlayableColors(activeSide);
    }
}
