package model;

public class BotPlayer extends Player {
    public BotPlayer(String name) {
        super(null, name);
    }

    @Override
    public boolean isBot() {
        return true;
    }

    @Override
    public PlayerAction chooseAction(RoundState state) {
        DynamicArray<Integer> validIndices = state.getValidCardIndices();
        if (validIndices == null || validIndices.isEmpty()) {
            return PlayerAction.draw();
        }
        FlipSide side = state.getActiveSide();
        int chosenIndex = -1;
        if (state.isPenaltyActive()) {
            chosenIndex = validIndices.get(0);
        } else {
            int coloredIndex = -1;
            int wildIndex = -1;
            int swapIndex = -1;
            int wildDrawIndex = -1;
            for (int i = 0; i < validIndices.size(); i++) {
                int idx = validIndices.get(i);
                Card card = getHand().get(idx);
                CardType type = card.getType(side);
                if (type == CardType.WILD) {
                    if (wildIndex == -1) wildIndex = idx;
                } else if (type == CardType.WILD_SWAP_HANDS) {
                    if (swapIndex == -1) swapIndex = idx;
                } else if (type == CardType.WILD_DRAW_FOUR || type == CardType.WILD_DRAW_TWO || type == CardType.WILD_DRAW_COLOR) {
                    if (wildDrawIndex == -1) wildDrawIndex = idx;
                } else {
                    if (coloredIndex == -1) coloredIndex = idx;
                }
            }
            if (coloredIndex != -1) {
                chosenIndex = coloredIndex;
            } else if (wildIndex != -1) {
                chosenIndex = wildIndex;
            } else if (swapIndex != -1) {
                chosenIndex = swapIndex;
            } else if (wildDrawIndex != -1) {
                chosenIndex = wildDrawIndex;
            }
        }
        if (chosenIndex == -1) {
            return PlayerAction.draw();
        }
        Card chosenCard = getHand().get(chosenIndex);
        CardType chosenType = chosenCard.getType(side);
        Color bestColor = chooseBestColor(side, state.getAvailableColors(), chosenIndex);
        Player target = null;
        if (chosenType == CardType.WILD_SWAP_HANDS) {
            target = chooseSwapTarget(state.getPlayers());
        }
        return PlayerAction.playCard(chosenIndex, bestColor, target);
    }

    public Color chooseBestColor(FlipSide side, Color[] availableColors, int excludeIndex) {
        int[] counts = new int[availableColors.length];
        Node<Card> node = getHand().getHead();
        int idx = 0;
        while (node != null) {
            if (idx != excludeIndex) {
                Color c = node.getData().getColor(side);
                for (int i = 0; i < availableColors.length; i++) {
                    if (c == availableColors[i]) {
                        counts[i]++;
                        break;
                    }
                }
            }
            idx++;
            node = node.getNext();
        }
        int bestIdx = 0;
        for (int i = 1; i < counts.length; i++) {
            if (counts[i] > counts[bestIdx]) {
                bestIdx = i;
            }
        }
        return availableColors[bestIdx];
    }

    public Player chooseSwapTarget(DoublyCircularLinkedList<Player> players) {
        if (players == null || players.isEmpty()) {
            return null;
        }
        DoublyNode<Player> node = players.getHead();
        Player bestTarget = null;
        int minCards = Integer.MAX_VALUE;
        for (int i = 0; i < players.size(); i++) {
            Player candidate = node.getData();
            if (candidate != this && candidate.getHand().size() < minCards) {
                minCards = candidate.getHand().size();
                bestTarget = candidate;
            }
            node = node.getNext();
        }
        return bestTarget;
    }
}
