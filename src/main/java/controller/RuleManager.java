package controller;

import model.*;
import model.Card;
import model.CardType;
import model.Color;
import model.Stack;
import model.Node;
import model.SinglyLinkedList;

import javax.smartcardio.CardTerminals;

public class RuleManager {
    public boolean isValidPlay(Card card, Card topCard, Color activeColor,
                               SinglyLinkedList<Card> hand, Stack<Integer> penaltyStack){
        CardType type = card.getType();
        if(!penaltyStack.isEmpty()){
            return isDrawCard(card);
        }
        if (type==CardType.WILD){
                return true;
        }
        if (type==CardType.WILD_DRAW_FOUR){
            return !handHasColor(hand,activeColor);
        }
        if(card.getColor()== activeColor){
            return true;
        }
        if (type == CardType.NUMBER) {
            return topCard.getType() == CardType.NUMBER && card.getValue() == topCard.getValue();
        }
        return type == topCard.getType();


    }
    public boolean isDrawCard(Card card) {
        return card.getType() == CardType.DRAW_TWO || card.getType() == CardType.WILD_DRAW_FOUR;
    }
    public boolean isWildCard(Card card) {
        return card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR;
    }
    public int penaltyValue(Card card) {

        if (card.getType() == CardType.DRAW_TWO) {
            return 2;
        } else {
            return 4;
        }
    }
    private boolean handHasColor(SinglyLinkedList<Card> hand ,Color color){
        Node<Card> node =hand.getHead();
        while (node != null){
            if(node.getData().getColor() == color){
                return  true;
            }
            node=node.getNext();
        }
        return false;
    }

}
