package model;

public enum FlipSide {
    LIGHT, DARK;

    public FlipSide opposite() {
        return this == LIGHT ? DARK : LIGHT;
    }
}
