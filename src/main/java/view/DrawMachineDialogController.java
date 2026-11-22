package view;

import controller.DrawMachine;
import controller.GameController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class DrawMachineDialogController {
    @FXML
    private Label titleLabel;
    @FXML
    private HBox oddsRow;
    @FXML
    private Label reelLabel;
    @FXML
    private Label resultDescLabel;
    @FXML
    private Button spinBtn;
    @FXML
    private Button closeBtn;

    private Stage dialogStage;
    private GameController controller;
    private int pending;
    private GameController.DrawMachineResult result;

    public void init(Stage dialogStage, GameController controller) {
        this.dialogStage = dialogStage;
        this.controller = controller;
        this.pending = controller.peekPendingPenalty();
        this.result = null;

        titleLabel.setText("DRAW LUCK MACHINE (Penalty: +" + pending + ")");
        oddsRow.getChildren().clear();

        DrawMachine machine = controller.getDrawMachine();
        DrawMachine.Outcome[] outcomes = machine.getOutcomes();
        for (int i = 0; i < outcomes.length; i++) {
            VBox pill = new VBox(4);
            pill.setAlignment(Pos.CENTER);
            pill.setPadding(new Insets(10, 14, 10, 14));
            pill.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 10;");
            Label oLbl = new Label(outcomeName(outcomes[i], pending));
            oLbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px;");
            Label pLbl = new Label(machine.getProbabilityPercent(i) + "%");
            pLbl.setStyle("-fx-text-fill: #38bdf8; -fx-font-weight: 900; -fx-font-size: 15px;");
            pill.getChildren().addAll(oLbl, pLbl);
            oddsRow.getChildren().add(pill);
        }
    }

    @FXML
    private void onSpin() {
        spinBtn.setDisable(true);
        result = controller.useDrawMachine();
        String[] frames = {
                "DRAW " + pending + " CARDS",
                "LOSE TURN",
                "NO PENALTY!",
                "DRAW " + pending + " CARDS",
                "NO PENALTY!",
                "LOSE TURN",
                "NO PENALTY!",
                "DRAW " + pending + " CARDS"
        };
        Timeline timeline = new Timeline();
        for (int i = 0; i < frames.length; i++) {
            final String frameText = frames[i];
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(90 * (i + 1)), ev -> reelLabel.setText(frameText)));
        }
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(820), ev -> {
            if (result != null) {
                reelLabel.setText(outcomeName(result.getOutcome(), result.getPenaltyAmount()));
                String borderHex = result.getOutcome() == DrawMachine.Outcome.NO_PENALTY
                        ? "#4ade80"
                        : (result.getOutcome() == DrawMachine.Outcome.LOSE_TURN ? "#38bdf8" : "#f87171");
                reelLabel.setStyle("-fx-background-color: #1e293b; -fx-border-color: " + borderHex
                        + "; -fx-border-width: 3; -fx-background-radius: 12; -fx-border-radius: 12; "
                        + "-fx-text-fill: " + borderHex + "; -fx-font-size: 19px; -fx-font-weight: 900; -fx-padding: 18;");
                resultDescLabel.setText(result.getMessage());
            }
            closeBtn.setVisible(true);
        }));
        timeline.play();
    }

    @FXML
    private void onClose() {
        dialogStage.close();
    }

    public GameController.DrawMachineResult getResult() {
        return result;
    }

    private String outcomeName(DrawMachine.Outcome o, int amount) {
        switch (o) {
            case DRAW_CARDS: return "DRAW " + amount + " CARDS";
            case LOSE_TURN: return "LOSE TURN";
            case NO_PENALTY: return "NO PENALTY";
            default: return "";
        }
    }
}
