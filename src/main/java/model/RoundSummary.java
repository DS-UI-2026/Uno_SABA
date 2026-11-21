package model;

public class RoundSummary {
    public static class PlayerEntry {
        private final Player player;
        private final int handPoints;
        private final DynamicArray<Card> remainingCards;
        private final int totalGameScore;

        public PlayerEntry(Player player, int handPoints, DynamicArray<Card> remainingCards, int totalGameScore) {
            this.player = player;
            this.handPoints = handPoints;
            this.remainingCards = remainingCards;
            this.totalGameScore = totalGameScore;
        }

        public Player getPlayer() { return player; }
        public int getHandPoints() { return handPoints; }
        public DynamicArray<Card> getRemainingCards() { return remainingCards; }
        public int getTotalGameScore() { return totalGameScore; }
    }

    private final int roundNumber;
    private final Player roundWinner;
    private final int pointsAwarded;
    private final FlipSide endSide;
    private final boolean gameOver;
    private final Player gameWinner;
    private final DynamicArray<PlayerEntry> entries;

    public RoundSummary(int roundNumber, Player roundWinner, int pointsAwarded, FlipSide endSide,
                        boolean gameOver, Player gameWinner, DynamicArray<PlayerEntry> entries) {
        this.roundNumber = roundNumber;
        this.roundWinner = roundWinner;
        this.pointsAwarded = pointsAwarded;
        this.endSide = endSide;
        this.gameOver = gameOver;
        this.gameWinner = gameWinner;
        this.entries = entries;
    }

    public int getRoundNumber() { return roundNumber; }
    public Player getRoundWinner() { return roundWinner; }
    public int getPointsAwarded() { return pointsAwarded; }
    public FlipSide getEndSide() { return endSide; }
    public boolean isGameOver() { return gameOver; }
    public Player getGameWinner() { return gameWinner; }
    public DynamicArray<PlayerEntry> getEntries() { return entries; }
}
