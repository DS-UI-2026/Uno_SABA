package controller;

import model.DoublyNode;
import model.Player;
import model.DoublyCircularLinkedList;

public class TurnManager {
         private final DoublyCircularLinkedList<Player> players =new DoublyCircularLinkedList<>();
         private DoublyNode<Player>current;
         private boolean isClockwise=true;

         public void addPlayer(Player player){
             DoublyNode<Player> node =players.addLast(player);
             if(current==null){
                 current=node;
             }
         }
         public Player getCurrentPlayer(){
             return  current.getData();
         }
    private DoublyNode<Player> nextNode(DoublyNode<Player> node) {
        if (isClockwise) {
            return node.getNext();
        } else {
            return node.getPrev();
        }
    }
    public Player peekNextPlayer() {
        return nextNode(current).getData();
    }
    public void advanceTurn(int steps) {
        if (players.size() == 0) {
            return;
        }
        int effectiveSteps = steps % players.size();
        for (int i = 0; i < effectiveSteps; i++) {
            current = nextNode(current);
        }
    }
    public void applySkip() {
        advanceTurn(2);
    }
    public void applyReverse() {
        if (players.size() == 2) {
            advanceTurn(2);
        } else {
            isClockwise = !isClockwise;
            advanceTurn(1);
        }
    }



    public boolean isClockwise() { return isClockwise; }
    public int getPlayerCount() { return players.size(); }
    public DoublyCircularLinkedList<Player> getPlayers() { return players; }
}

