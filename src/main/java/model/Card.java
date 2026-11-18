package model;

public class Card {
    private Color color;
    private CardType type;
    private int value;

    public Card(Color color, CardType type, int value) {
        this.color = color;
        this.type = type;
        this.value = value;
    }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public CardType getType() { return type; }
    public void setType(CardType type) { this.type = type; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
}
