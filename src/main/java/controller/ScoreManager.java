package controller;

import model.Card;
import model.Stack;
import model.DoublyCircularLinkedList;
import model.DoublyNode;
import model.Node;
import model.Player;
import model.*;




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

    public DynamicArray<Account> getRanking(DynamicArray<Account> source) {
        if (source.size() == 0) {
            return new DynamicArray<>();
        }
        return mergeSort(source, 0, source.size() - 1);
    }

    private DynamicArray<Account> mergeSort(DynamicArray<Account> source, int low, int high) {
        if (low == high) {
            DynamicArray<Account> single = new DynamicArray<>();
            single.add(source.get(low));
            return single;
        }
        int mid = low + (high - low) / 2;
        DynamicArray<Account> left = mergeSort(source, low, mid);
        DynamicArray<Account> right = mergeSort(source, mid + 1, high);
        return merge(left, right, 0, 0, new DynamicArray<>());
    }

    private DynamicArray<Account> merge(DynamicArray<Account> left, DynamicArray<Account> right,
                                        int i, int j, DynamicArray<Account> result) {
        boolean leftDone = i >= left.size();
        boolean rightDone = j >= right.size();
        if (leftDone && rightDone) {
            return result;
        }
        if (rightDone || (!leftDone && isBefore(left.get(i), right.get(j)))) {
            result.add(left.get(i));
            return merge(left, right, i + 1, j, result);
        }
        result.add(right.get(j));
        return merge(left, right, i, j + 1, result);
    }

    private boolean isBefore(Account a, Account b) {
        if (a.getTotalScore() != b.getTotalScore()) {
            return a.getTotalScore() > b.getTotalScore();
        }
        return a.getWins() >= b.getWins();
    }



}
