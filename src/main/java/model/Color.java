package model;

public enum Color {
    RED, YELLOW, GREEN, BLUE, PINK, TEAL, ORANGE, PURPLE, NONE;

    public static Color[] lightColors() {
        return new Color[]{RED, BLUE, GREEN, YELLOW};
    }

    public static Color[] darkColors() {
        return new Color[]{PINK, TEAL, ORANGE, PURPLE};
    }

    public static Color[] colorsForSide(FlipSide side) {
        return side == FlipSide.DARK ? darkColors() : lightColors();
    }

    public boolean isLightColor() {
        return this == RED || this == YELLOW || this == GREEN || this == BLUE;
    }

    public boolean isDarkColor() {
        return this == PINK || this == TEAL || this == ORANGE || this == PURPLE;
    }
}
