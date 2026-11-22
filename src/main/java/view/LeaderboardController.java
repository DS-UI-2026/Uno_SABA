package view;

import controller.GameController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import model.Account;
import model.DynamicArray;

public class LeaderboardController {
    @FXML
    private GridPane tableGrid;

    private SceneManager sceneManager;

    public void init(SceneManager sceneManager, GameController gameController) {
        this.sceneManager = sceneManager;
        tableGrid.getChildren().clear();

        String[] headers = {"Rank", "Display Name", "Username", "Total Score", "Wins", "Games Played"};
        for (int col = 0; col < headers.length; col++) {
            Label h = new Label(headers[col]);
            h.setStyle("-fx-text-fill: #38bdf8; -fx-font-weight: bold; -fx-font-size: 13px;");
            tableGrid.add(h, col, 0);
        }

        DynamicArray<Account> ranked = gameController.getLeaderboard();
        for (int i = 0; i < ranked.size(); i++) {
            Account acc = ranked.get(i);
            String rankColor = i == 0 ? "#facc15" : (i == 1 ? "#cbd5e1" : (i == 2 ? "#f97316" : "#94a3b8"));
            Label rankLbl = new Label("#" + (i + 1));
            rankLbl.setStyle("-fx-text-fill: " + rankColor + "; -fx-font-weight: 900; -fx-font-size: 14px;");

            tableGrid.add(rankLbl, 0, i + 1);
            tableGrid.add(styledCell(acc.getDisplayName(), "#ffffff"), 1, i + 1);
            tableGrid.add(styledCell("@" + acc.getUsername(), "#94a3b8"), 2, i + 1);
            tableGrid.add(styledCell(String.valueOf(acc.getTotalScore()), "#4ade80"), 3, i + 1);
            tableGrid.add(styledCell(String.valueOf(acc.getWins()), "#facc15"), 4, i + 1);
            tableGrid.add(styledCell(String.valueOf(acc.getGamesPlayed()), "#e2e8f0"), 5, i + 1);
        }
    }

    @FXML
    private void onBack() {
        sceneManager.showMainMenu();
    }

    private Label styledCell(String text, String colorHex) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-size: 14px;");
        return l;
    }
}
