package model;

public abstract class Player {
    private Account account;
    private String name;
    private SinglyLinkedList<Card> hand;
    private SinglyLinkedList<Integer> roundScores;
    private int currentGameScore;
    private boolean calledUno;

    protected Player(Account account, String name) {
        this.account = account;
        this.name = name;
        this.hand = new SinglyLinkedList<>();
        this.roundScores = new SinglyLinkedList<>();
        this.currentGameScore = 0;
        this.calledUno = false;
    }

    public abstract PlayerAction chooseAction(RoundState state);

    public abstract boolean isBot();

    public void swapHandWith(Player other) {
        if (other != null && other != this) {
            this.hand.swapWith(other.hand);
            this.calledUno = this.hand.size() == 1;
            other.calledUno = other.hand.size() == 1;
        }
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
    public boolean hasCalledUno() { return calledUno; }
    public void setCalledUno(boolean calledUno) { this.calledUno = calledUno; }
}
