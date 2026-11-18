package model;

public abstract class Player {
    private Account account;
    private String name;
    private SinglyLinkedList<Card> hand;
    private SinglyLinkedList<Integer> roundScores;
    private int currentGameScore;

    protected Player(Account account, String name) {
        this.account = account;
        this.name = name;
        this.hand = new SinglyLinkedList<>();
        this.roundScores = new SinglyLinkedList<>();
        this.currentGameScore = 0;
    }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public SinglyLinkedList<Card> getHand() { return hand; }
    public void setHand(SinglyLinkedList<Card> hand) { this.hand = hand; }

    public SinglyLinkedList<Integer> getRoundScores() { return roundScores; }
    public void setRoundScores(SinglyLinkedList<Integer> roundScores) { this.roundScores = roundScores; }

    public int getCurrentGameScore() { return currentGameScore; }
    public void setCurrentGameScore(int currentGameScore) { this.currentGameScore = currentGameScore; }
}