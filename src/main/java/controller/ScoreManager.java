package controller;

import model.Card;
import model.Stack;
import model.DoublyCircularLinkedList;
import model.DoublyNode;
import model.Node;
import model.Player;
import model.CardType;
import model.*;
import model.Card;
import model.CardType;
import model.Color;
import model.Stack;
import model.Node;
import model.SinglyLinkedList;



public class ScoreManager {
    public int cardScore(Card card) {
        switch (card.getType()) {
            case NUMBER:
                return card.getValue();
            case WILD:
                return 50;
            case WILD_DRAW_FOUR:
                return 50;
            default:
                return 20;
        }
    }

    public int calcHandScore(Node<Card>node){
        if(node==null){
            return 0;
        }
        return  cardScore(node.getData())+calcHandScore(node.getNext());
    }
    public int sumPenalty(Stack<Integer> penaltyStack) {
        if (penaltyStack.isEmpty()) {
            return 0;
        }
        return penaltyStack.pop() + sumPenalty(penaltyStack);
    }
    public int awardRoundWinner(Player win , DoublyCircularLinkedList<Player> players){
        int total =0;
        DoublyNode<Player> node =players.getHead();
        for (int i = 0; i < players.size(); i++) {
            Player player = node.getData();
            if (player != win) {
                total += calcHandScore(player.getHand().getHead());
                player.getRoundScores().addLast(0);
            }
            node=node.getNext();
        }
        win.getRoundScores().addLast(total);
        win.setCurrentGameScore(win.getCurrentGameScore() + total);
        return total;
    }



}
