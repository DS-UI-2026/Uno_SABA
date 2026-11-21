package model;

public class Card {
    private Color color;
    private CardType type;
    private int value;
    private Color darkColor;
    private CardType darkType;
    private int darkValue;

    public Card(Color color, CardType type, int value) {
        this.color = color;
        this.type = type;
        this.value = value;
        this.darkColor = null;
        this.darkType = null;
        this.darkValue = 0;
    }

    public Card(Color color, CardType type, int value, Color darkColor, CardType darkType, int darkValue) {
        this.color = color;
        this.type = type;
        this.value = value;
        this.darkColor = darkColor;
        this.darkType = darkType;
        this.darkValue = darkValue;
    }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public CardType getType() { return type; }
    public void setType(CardType type) { this.type = type; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }

    public Color getDarkColor() { return darkColor; }
    public void setDarkColor(Color darkColor) { this.darkColor = darkColor; }
    public CardType getDarkType() { return darkType; }
    public void setDarkType(CardType darkType) { this.darkType = darkType; }
    public int getDarkValue() { return darkValue; }
    public void setDarkValue(int darkValue) { this.darkValue = darkValue; }

    public boolean hasDarkSide() {
        return darkType != null;
    }

    public Color getColor(FlipSide side) {
        if (side == FlipSide.DARK && darkType != null) {
            return darkColor;
        }
        return color;
    }

    public void setColor(FlipSide side, Color newColor) {
        if (side == FlipSide.DARK && darkType != null) {
            this.darkColor = newColor;
        } else {
            this.color = newColor;
        }
    }

    public CardType getType(FlipSide side) {
        if (side == FlipSide.DARK && darkType != null) {
            return darkType;
        }
        return type;
    }

    public int getValue(FlipSide side) {
        if (side == FlipSide.DARK && darkType != null) {
            return darkValue;
        }
        return value;
    }

    public String displayLabel(FlipSide side) {
        CardType t = getType(side);
        Color c = getColor(side);
        String prefix = (c == null || c == Color.NONE) ? "" : c.name() + " ";
        switch (t) {
            case NUMBER:
                return prefix + getValue(side);
            case SKIP:
                return prefix + "SKIP";
            case REVERSE:
                return prefix + "REVERSE";
            case DRAW_TWO:
                return prefix + "+2";
            case WILD:
                return "WILD";
            case WILD_DRAW_FOUR:
                return "WILD +4";
            case WILD_SWAP_HANDS:
                return "SWAP HANDS";
            case FLIP:
                return prefix + "FLIP";
            case DRAW_ONE:
                return prefix + "+1";
            case WILD_DRAW_TWO:
                return "WILD +2";
            case DRAW_FIVE:
                return prefix + "+5";
            case SKIP_EVERYONE:
                return prefix + "SKIP ALL";
            case WILD_DRAW_COLOR:
                return "WILD DRAW COLOR";
            default:
                return prefix + t.name();
        }
    }
}
