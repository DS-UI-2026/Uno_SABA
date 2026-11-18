package model;

public class HumanPlayer extends Player {
    public HumanPlayer(Account account) {
        super(account, account.getDisplayName());
    }
}