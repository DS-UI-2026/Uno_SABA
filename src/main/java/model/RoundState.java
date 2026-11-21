package model;

public class RoundState {
    private final Card topCard;
    private final Color activeColor;
    private final FlipSide activeSide;
    private final boolean penaltyActive;
    private final DynamicArray<Integer> validCardIndices;
    private final Color[] availableColors;
    private final DoublyCircularLinkedList<Player> players;

    public RoundState(Card topCard, Color activeColor, FlipSide activeSide, boolean penaltyActive,
                      DynamicArray<Integer> validCardIndices, Color[] availableColors,
                      DoublyCircularLinkedList<Player> players) {
        this.topCard = topCard;
        this.activeColor = activeColor;
        this.activeSide = activeSide;
        this.penaltyActive = penaltyActive;
        this.validCardIndices = validCardIndices;
        this.availableColors = availableColors;
        this.players = players;
    }

    public Card getTopCard() { return topCard; }
    public Color getActiveColor() { return activeColor; }
    public FlipSide getActiveSide() { return activeSide; }
    public boolean isPenaltyActive() { return penaltyActive; }
    public DynamicArray<Integer> getValidCardIndices() { return validCardIndices; }
    public Color[] getAvailableColors() { return availableColors; }
    public DoublyCircularLinkedList<Player> getPlayers() { return players; }
}
