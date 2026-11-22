package view;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import model.Card;
import model.CardType;
import model.Color;
import model.FlipSide;

public class CardNode extends StackPane {
    private static final double DEFAULT_WIDTH = 92;
    private static final double DEFAULT_HEIGHT = 136;

    public static String colorToHex(Color color) {
        if (color == null) return "#1e293b";
        switch (color) {
            case RED: return "#e53935";
            case BLUE: return "#1e88e5";
            case GREEN: return "#2e7d32";
            case YELLOW: return "#f9a825";
            case PINK: return "#d81b60";
            case TEAL: return "#00897b";
            case ORANGE: return "#f4511e";
            case PURPLE: return "#7b1fa2";
            default: return "#18181b";
        }
    }

    public static String colorToAccentHex(Color color) {
        if (color == null) return "#334155";
        switch (color) {
            case RED: return "#b71c1c";
            case BLUE: return "#0d47a1";
            case GREEN: return "#1b5e20";
            case YELLOW: return "#f57f17";
            case PINK: return "#880e4f";
            case TEAL: return "#004d40";
            case ORANGE: return "#bf360c";
            case PURPLE: return "#4a148c";
            default: return "#09090b";
        }
    }

    public static String symbolFor(Card card, FlipSide side) {
        CardType type = card.getType(side);
        switch (type) {
            case NUMBER: return String.valueOf(card.getValue(side));
            case SKIP: return "SKIP";
            case REVERSE: return "REV";
            case DRAW_TWO: return "+2";
            case WILD: return "WILD";
            case WILD_DRAW_FOUR: return "+4";
            case WILD_SWAP_HANDS: return "SWAP";
            case FLIP: return "FLIP";
            case DRAW_ONE: return "+1";
            case WILD_DRAW_TWO: return "W+2";
            case DRAW_FIVE: return "+5";
            case SKIP_EVERYONE: return "ALL";
            case WILD_DRAW_COLOR: return "W+C";
            default: return "?";
        }
    }

    public static String subtitleFor(Card card, FlipSide side) {
        CardType type = card.getType(side);
        switch (type) {
            case SKIP: return "SKIP";
            case REVERSE: return "REVERSE";
            case DRAW_TWO: return "DRAW 2";
            case WILD: return "CHOOSE";
            case WILD_DRAW_FOUR: return "WILD +4";
            case WILD_SWAP_HANDS: return "LABUBU";
            case FLIP: return side == FlipSide.DARK ? "TO LIGHT" : "TO DARK";
            case DRAW_ONE: return "DRAW 1";
            case WILD_DRAW_TWO: return "WILD +2";
            case DRAW_FIVE: return "DRAW 5";
            case SKIP_EVERYONE: return "SKIP ALL";
            case WILD_DRAW_COLOR: return "DRAW CLR";
            default: return "";
        }
    }

    public CardNode(Card card, FlipSide side, boolean playable, boolean interactive, double scale) {
        double w = DEFAULT_WIDTH * scale;
        double h = DEFAULT_HEIGHT * scale;
        setPrefSize(w, h);
        setMinSize(w, h);
        setMaxSize(w, h);

        Color c = card.getColor(side);
        String bgHex = colorToHex(c);
        String darkHex = colorToAccentHex(c);
        String borderColor = (side == FlipSide.DARK) ? "#e879f9" : "#ffffff";

        Rectangle outer = new Rectangle(w, h);
        outer.setArcWidth(16 * scale);
        outer.setArcHeight(16 * scale);
        outer.setFill(javafx.scene.paint.Color.web(bgHex));
        outer.setStroke(javafx.scene.paint.Color.web(borderColor));
        outer.setStrokeWidth(3 * scale);

        Rectangle inner = new Rectangle(w - 10 * scale, h - 10 * scale);
        inner.setArcWidth(12 * scale);
        inner.setArcHeight(12 * scale);
        inner.setFill(javafx.scene.paint.Color.web(darkHex, 0.35));

        Ellipse oval = new Ellipse(w * 0.36, h * 0.31);
        oval.setRotate(-24);
        if (c == Color.NONE) {
            oval.setFill(javafx.scene.paint.Color.web("#27272a", 0.92));
            oval.setStroke(javafx.scene.paint.Color.web("#facc15"));
            oval.setStrokeWidth(2 * scale);
        } else {
            oval.setFill(javafx.scene.paint.Color.web("#ffffff", 0.92));
        }

        String sym = symbolFor(card, side);
        String sub = subtitleFor(card, side);

        Label centerLabel = new Label(sym);
        String centerTextColor = (c == Color.NONE) ? "#ffffff" : darkHex;
        double fontSize = sym.length() <= 2 ? 26 * scale : (sym.length() == 3 ? 20 * scale : 15 * scale);
        centerLabel.setStyle("-fx-font-size: " + fontSize + "px; -fx-font-weight: 900; -fx-text-fill: " + centerTextColor + ";");

        Label topLeft = new Label(sym);
        topLeft.setStyle("-fx-font-size: " + (11 * scale) + "px; -fx-font-weight: bold; -fx-text-fill: white;");
        StackPane.setAlignment(topLeft, Pos.TOP_LEFT);
        StackPane.setMargin(topLeft, new Insets(6 * scale, 0, 0, 8 * scale));

        Label bottomRight = new Label(sym);
        bottomRight.setStyle("-fx-font-size: " + (11 * scale) + "px; -fx-font-weight: bold; -fx-text-fill: white;");
        StackPane.setAlignment(bottomRight, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(bottomRight, new Insets(0, 8 * scale, 6 * scale, 0));

        getChildren().addAll(outer, inner, oval, centerLabel, topLeft, bottomRight);

        if (!sub.isEmpty()) {
            Label subLabel = new Label(sub);
            subLabel.setStyle("-fx-font-size: " + (8.5 * scale) + "px; -fx-font-weight: bold; -fx-text-fill: white;");
            StackPane.setAlignment(subLabel, Pos.BOTTOM_CENTER);
            StackPane.setMargin(subLabel, new Insets(0, 0, 18 * scale, 0));
            getChildren().add(subLabel);
        }

        DropShadow shadow = new DropShadow();
        shadow.setRadius(10 * scale);
        shadow.setOffsetY(4 * scale);
        shadow.setColor(playable && interactive
                ? javafx.scene.paint.Color.web("#facc15", 0.75)
                : javafx.scene.paint.Color.rgb(0, 0, 0, 0.45));
        setEffect(shadow);

        if (interactive) {
            if (playable) {
                setStyle("-fx-cursor: hand;");
                setOpacity(1.0);
                setOnMouseEntered(e -> animateLift(-14));
                setOnMouseExited(e -> animateLift(0));
            } else {
                setOpacity(0.55);
            }
        }
    }

    private void animateLift(double targetY) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(120), this);
        tt.setToY(targetY);
        tt.play();
    }

    public static StackPane createCardBack(int deckCount, FlipSide side, double scale) {
        double w = DEFAULT_WIDTH * scale;
        double h = DEFAULT_HEIGHT * scale;
        StackPane pane = new StackPane();
        pane.setPrefSize(w, h);
        pane.setMinSize(w, h);
        pane.setMaxSize(w, h);
        pane.setStyle("-fx-cursor: hand;");

        Rectangle outer = new Rectangle(w, h);
        outer.setArcWidth(16 * scale);
        outer.setArcHeight(16 * scale);
        outer.setFill(javafx.scene.paint.Color.web(side == FlipSide.DARK ? "#3b0764" : "#111827"));
        outer.setStroke(javafx.scene.paint.Color.web(side == FlipSide.DARK ? "#e879f9" : "#ffffff"));
        outer.setStrokeWidth(3 * scale);

        Ellipse oval = new Ellipse(w * 0.37, h * 0.28);
        oval.setRotate(-24);
        oval.setFill(javafx.scene.paint.Color.web(side == FlipSide.DARK ? "#c026d3" : "#dc2626"));

        Label uno = new Label("UNO");
        uno.setStyle("-fx-font-size: " + (20 * scale) + "px; -fx-font-weight: 900; -fx-text-fill: #facc15;");

        Label count = new Label(deckCount + " left");
        count.setStyle("-fx-font-size: " + (11 * scale) + "px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");
        StackPane.setAlignment(count, Pos.BOTTOM_CENTER);
        StackPane.setMargin(count, new Insets(0, 0, 8 * scale, 0));

        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(javafx.scene.paint.Color.rgb(0, 0, 0, 0.55));
        pane.setEffect(shadow);

        pane.getChildren().addAll(outer, oval, uno, count);
        return pane;
    }
}
