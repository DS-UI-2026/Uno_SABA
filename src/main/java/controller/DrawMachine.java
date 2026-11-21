package controller;

import java.util.Random;

public class DrawMachine {
    public enum Outcome {
        DRAW_CARDS, LOSE_TURN, NO_PENALTY
    }

    private final Outcome[] outcomes;
    private final int[] weights;
    private final int[] prefixSums;
    private final int totalWeight;
    private final Random random;

    public DrawMachine() {
        this(
                new Outcome[]{Outcome.DRAW_CARDS, Outcome.LOSE_TURN, Outcome.NO_PENALTY},
                new int[]{1, 2, 2},
                new Random()
        );
    }

    public DrawMachine(Outcome[] outcomes, int[] weights) {
        this(outcomes, weights, new Random());
    }

    public DrawMachine(Outcome[] outcomes, int[] weights, Random random) {
        if (outcomes == null || weights == null || outcomes.length == 0 || outcomes.length != weights.length) {
            throw new IllegalArgumentException("Outcomes and weights must be non-empty and of equal length");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random generator cannot be null");
        }
        this.outcomes = new Outcome[outcomes.length];
        this.weights = new int[weights.length];
        this.prefixSums = new int[weights.length];
        int runningTotal = 0;
        for (int i = 0; i < outcomes.length; i++) {
            if (outcomes[i] == null) {
                throw new IllegalArgumentException("Outcome option cannot be null");
            }
            if (weights[i] < 0) {
                throw new IllegalArgumentException("Weight cannot be negative");
            }
            this.outcomes[i] = outcomes[i];
            this.weights[i] = weights[i];
            runningTotal += weights[i];
            this.prefixSums[i] = runningTotal;
        }
        if (runningTotal <= 0) {
            throw new IllegalArgumentException("Total weight must be greater than zero");
        }
        this.totalWeight = runningTotal;
        this.random = random;
    }

    public Outcome spin() {
        int r = random.nextInt(totalWeight);
        for (int i = 0; i < prefixSums.length; i++) {
            if (r < prefixSums[i]) {
                return outcomes[i];
            }
        }
        return outcomes[outcomes.length - 1];
    }

    public Outcome[] getOutcomes() { return outcomes; }
    public int[] getWeights() { return weights; }
    public int getTotalWeight() { return totalWeight; }

    public int getProbabilityPercent(int index) {
        if (index < 0 || index >= weights.length) {
            return 0;
        }
        return (int) Math.round((weights[index] * 100.0) / totalWeight);
    }
}
