package controller;

import model.Account;
import model.Card;
import model.DoublyCircularLinkedList;
import model.DoublyNode;
import model.DynamicArray;
import model.FlipSide;
import model.Node;
import model.Player;
import model.Stack;

public class ScoreManager {
    public int cardScore(Card card, Ruleset ruleset, FlipSide activeSide) {
        return ruleset.cardScore(card, activeSide);
    }

    public int cardScore(Card card) {
        return cardScore(card, new ClassicRuleset(), FlipSide.LIGHT);
    }

    public int calcHandScore(Node<Card> node, Ruleset ruleset, FlipSide activeSide) {
        if (node == null) {
            return 0;
        }
        return cardScore(node.getData(), ruleset, activeSide) + calcHandScore(node.getNext(), ruleset, activeSide);
    }

    public int calcHandScore(Node<Card> node) {
        return calcHandScore(node, new ClassicRuleset(), FlipSide.LIGHT);
    }

    public int sumPenalty(Stack<Integer> penaltyStack) {
        if (penaltyStack.isEmpty()) {
            return 0;
        }
        return penaltyStack.pop() + sumPenalty(penaltyStack);
    }

    public int awardRoundWinner(Player winner, DoublyCircularLinkedList<Player> players,
                                Ruleset ruleset, FlipSide activeSide) {
        int total = 0;
        DoublyNode<Player> node = players.getHead();
        for (int i = 0; i < players.size(); i++) {
            Player player = node.getData();
            if (player != winner) {
                total += calcHandScore(player.getHand().getHead(), ruleset, activeSide);
                player.getRoundScores().addLast(0);
            }
            node = node.getNext();
        }
        winner.getRoundScores().addLast(total);
        winner.setCurrentGameScore(winner.getCurrentGameScore() + total);
        return total;
    }

    public DynamicArray<Account> getRanking(DynamicArray<Account> source) {
        if (source == null || source.size() == 0) {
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
