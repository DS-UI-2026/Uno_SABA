package view;

import controller.GameController;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.DoublyNode;
import model.Node;
import model.Player;

public class ScoresDialogController {
    @FXML
    private VBox scoresBox;

    private Stage dialogStage;

    public void init(Stage dialogStage, GameController controller) {
        this.dialogStage = dialogStage;
        scoresBox.getChildren().clear();

        DoublyNode<Player> node = controller.getTurnManager().getPlayers().getHead();
        for (int i = 0; i < controller.getTurnManager().getPlayerCount(); i++) {
            Player p = node.getData();
            StringBuilder roundsText = new StringBuilder();
            Node<Integer> rNode = p.getRoundScores().getHead();
            int rNum = 1;
            while (rNode != null) {
                if (rNum > 1) roundsText.append(" | ");
                roundsText.append("R").append(rNum).append(": ").append(rNode.getData());
                rNum++;
                rNode = rNode.getNext();
            }
            if (roundsText.length() == 0) {
                roundsText.append("No completed rounds yet");
            }
            VBox row = new VBox(4);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 8;");
            Label pName = new Label(p.getName() + " - Total: " + p.getCurrentGameScore() + " pts");
            pName.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            Label rLbl = new Label(roundsText.toString());
            rLbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");
            row.getChildren().addAll(pName, rLbl);
            scoresBox.getChildren().add(row);
            node = node.getNext();
        }
    }

    @FXML
    private void onClose() {
        dialogStage.close();
    }
}
