package view;

import controller.GameController;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;
import model.CardType;
import model.Color;
import model.FlipSide;
import model.GameVariant;

public class CheatDialogController {
    @FXML
    private ComboBox<CardType> typeBox;
    @FXML
    private ComboBox<Color> colorBox;
    @FXML
    private Spinner<Integer> valueSpinner;
    @FXML
    private Label feedbackLabel;

    private Stage dialogStage;
    private GameController controller;

    @FXML
    private void initialize() {
        valueSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9, 7));
    }

    public void init(Stage dialogStage, GameController controller) {
        this.dialogStage = dialogStage;
        this.controller = controller;

        typeBox.getItems().clear();
        populateTypes(controller.getVariant(), controller.getActiveSide());
        typeBox.setValue(CardType.NUMBER);

        colorBox.getItems().clear();
        Color[] sideColors = controller.getRuleManager().getPlayableColors(controller.getActiveSide());
        for (Color c : sideColors) {
            colorBox.getItems().add(c);
        }
        colorBox.getItems().add(Color.NONE);
        colorBox.setValue(sideColors[0]);
    }

    private void populateTypes(GameVariant variant, FlipSide side) {
        if (variant == GameVariant.FLIP) {
            if (side == FlipSide.DARK) {
                typeBox.getItems().addAll(
                        CardType.NUMBER, CardType.DRAW_FIVE, CardType.SKIP_EVERYONE,
                        CardType.REVERSE, CardType.FLIP, CardType.WILD, CardType.WILD_DRAW_COLOR
                );
            } else {
                typeBox.getItems().addAll(
                        CardType.NUMBER, CardType.DRAW_ONE, CardType.SKIP,
                        CardType.REVERSE, CardType.FLIP, CardType.WILD, CardType.WILD_DRAW_TWO
                );
            }
        } else if (variant == GameVariant.LABUBU) {
            typeBox.getItems().addAll(
                    CardType.NUMBER, CardType.SKIP, CardType.REVERSE,
                    CardType.DRAW_TWO, CardType.WILD, CardType.WILD_DRAW_FOUR, CardType.WILD_SWAP_HANDS
            );
        } else {
            typeBox.getItems().addAll(
                    CardType.NUMBER, CardType.SKIP, CardType.REVERSE,
                    CardType.DRAW_TWO, CardType.WILD, CardType.WILD_DRAW_FOUR
            );
        }
    }

    @FXML
    private void onGiveCard() {
        controller.cheatGiveCard(typeBox.getValue(), colorBox.getValue(), valueSpinner.getValue());
        feedbackLabel.setText("Added " + typeBox.getValue() + " (" + colorBox.getValue() + ") to hand.");
    }

    @FXML
    private void onSetTop() {
        controller.cheatSetTopCard(typeBox.getValue(), colorBox.getValue(), valueSpinner.getValue());
        feedbackLabel.setText("Top card changed to " + typeBox.getValue() + " (" + colorBox.getValue() + ").");
    }

    @FXML
    private void onEmptyDeck() {
        controller.cheatEmptyDeck();
        feedbackLabel.setText("Deck reduced to " + controller.getDeck().getDrawCount() + " card.");
    }

    @FXML
    private void onWinRound() {
        controller.cheatWinRound();
        dialogStage.close();
    }

    @FXML
    private void onClose() {
        dialogStage.close();
    }
}
