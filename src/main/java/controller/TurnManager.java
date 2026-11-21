package controller;

import model.DoublyCircularLinkedList;
import model.DoublyNode;
import model.Player;

public class TurnManager {
    private final DoublyCircularLinkedList<Player> players = new DoublyCircularLinkedList<>();
    private DoublyNode<Player> current;
    private boolean isClockwise = true;

    public void addPlayer(Player player) {
        DoublyNode<Player> node = players.addLast(player);
        if (current == null) {
            current = node;
        }
    }

    public void clear() {
        players.clear();
        current = null;
        isClockwise = true;
    }

    public void resetRoundOrder() {
        current = players.getHead();
        isClockwise = true;
    }

    public Player getCurrentPlayer() {
        return current == null ? null : current.getData();
    }

    private DoublyNode<Player> nextNode(DoublyNode<Player> node) {
        if (node == null) {
            return null;
        }
        return isClockwise ? node.getNext() : node.getPrev();
    }

    public Player peekNextPlayer() {
        if (current == null) {
            return null;
        }
        return nextNode(current).getData();
    }

    public void advanceTurn(int steps) {
        if (players.size() == 0 || current == null) {
            return;
        }
        int effectiveSteps = steps % players.size();
        for (int i = 0; i < effectiveSteps; i++) {
            current = nextNode(current);
        }
    }

    public void reverseDirection() {
        isClockwise = !isClockwise;
    }

    public void applySkip() {
        advanceTurn(2);
    }

    public void applyReverse() {
        if (players.size() == 2) {
            advanceTurn(2);
        } else {
            reverseDirection();
            advanceTurn(1);
        }
    }

    public void applySkipEveryone() {
        advanceTurn(players.size());
    }

    public Player getPlayerAtIndex(int index) {
        if (index < 0 || index >= players.size()) {
            return null;
        }
        DoublyNode<Player> node = players.getHead();
        for (int i = 0; i < index; i++) {
            node = node.getNext();
        }
        return node.getData();
    }

    public boolean isClockwise() { return isClockwise; }
    public int getPlayerCount() { return players.size(); }
    public DoublyCircularLinkedList<Player> getPlayers() { return players; }
}
