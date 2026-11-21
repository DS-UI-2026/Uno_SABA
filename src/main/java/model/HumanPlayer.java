package model;

public class HumanPlayer extends Player {
    private PlayerAction queuedAction;

    public HumanPlayer(Account account) {
        super(account, account.getDisplayName());
        this.queuedAction = null;
    }

    public void setQueuedAction(PlayerAction action) {
        this.queuedAction = action;
    }

    @Override
    public PlayerAction chooseAction(RoundState state) {
        PlayerAction action = queuedAction;
        queuedAction = null;
        return action;
    }

    @Override
    public boolean isBot() {
        return false;
    }
}
