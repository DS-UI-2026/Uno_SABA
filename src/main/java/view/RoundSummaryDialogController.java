package view;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Card;
import model.DynamicArray;
import model.RoundSummary;

public class RoundSummaryDialogController {
    @FXML
    private Label headerLabel;
    @FXML
    private Label awardedLabel;
    @FXML
    private VBox entriesBox;
    @FXML
    private Button actionBtn;

    private Stage dialogStage;

    public void init(Stage dialogStage, RoundSummary summary) {
        this.dialogStage = dialogStage;

        headerLabel.setText(summary.isGameOver()
                ? "CHAMPION: " + summary.getGameWinner().getName() + " (" + summary.getGameWinner().getCurrentGameScore() + " pts)"
                : "ROUND #" + summary.getRoundNumber() + " WINNER: " + summary.getRoundWinner().getName());
        awardedLabel.setText("Points Awarded This Round (Recursive Hand Scoring): +" + summary.getPointsAwarded());
        actionBtn.setText(summary.isGameOver() ? "Return to Main Menu" : "Start Next Round");

        entriesBox.getChildren().clear();
        DynamicArray<RoundSummary.PlayerEntry> entries = summary.getEntries();
        for (int i = 0; i < entries.size(); i++) {
            RoundSummary.PlayerEntry entry = entries.get(i);
            VBox row = new VBox(6);
            row.setPadding(new Insets(12));
            row.setMaxWidth(Double.MAX_VALUE);
            boolean isWinner = entry.getPlayer() == summary.getRoundWinner();
            row.setStyle("-fx-background-color: " + (isWinner ? "#14532d" : "#1e293b")
                    + "; -fx-background-radius: 10;");

            Label topLine = new Label(entry.getPlayer().getName()
                    + (isWinner ? "  [ROUND WINNER]" : "  [Hand Value: " + entry.getHandPoints() + " pts]")
                    + "   |   Total Match Score: " + entry.getTotalGameScore() + " pts");
            topLine.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
            row.getChildren().add(topLine);

            if (!isWinner) {
                StringBuilder sb = new StringBuilder("Remaining Cards: ");
                DynamicArray<Card> rem = entry.getRemainingCards();
                if (rem.isEmpty()) {
                    sb.append("None");
                } else {
                    for (int c = 0; c < rem.size(); c++) {
                        if (c > 0) sb.append(", ");
                        sb.append(rem.get(c).displayLabel(summary.getEndSide()));
                    }
                }
                Label cardsLbl = new Label(sb.toString());
                cardsLbl.setWrapText(true);
                cardsLbl.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");
                row.getChildren().add(cardsLbl);
            }
            entriesBox.getChildren().add(row);
        }
    }

    @FXML
    private void onContinue() {
        dialogStage.close();
    }
}
