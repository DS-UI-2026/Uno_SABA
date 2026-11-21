package model;

public class PlayerAction {
    public enum ActionType {
        PLAY_CARD, DRAW, PASS
    }

    private final ActionType actionType;
    private final int cardIndex;
    private final Color chosenColor;
    private final Player targetPlayer;

    public PlayerAction(ActionType actionType, int cardIndex, Color chosenColor, Player targetPlayer) {
        this.actionType = actionType;
        this.cardIndex = cardIndex;
        this.chosenColor = chosenColor;
        this.targetPlayer = targetPlayer;
    }

    public static PlayerAction playCard(int cardIndex, Color chosenColor, Player targetPlayer) {
        return new PlayerAction(ActionType.PLAY_CARD, cardIndex, chosenColor, targetPlayer);
    }

    public static PlayerAction draw() {
        return new PlayerAction(ActionType.DRAW, -1, null, null);
    }

    public static PlayerAction pass() {
        return new PlayerAction(ActionType.PASS, -1, null, null);
    }

    public ActionType getActionType() { return actionType; }
    public int getCardIndex() { return cardIndex; }
    public Color getChosenColor() { return chosenColor; }
    public Player getTargetPlayer() { return targetPlayer; }
}
