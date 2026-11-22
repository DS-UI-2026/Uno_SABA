package view;

import controller.AccountManager;
import controller.GameController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.RoundSummary;

import java.io.IOException;

public class SceneManager {
    private final Stage stage;
    private final AccountManager accountManager;
    private final GameController gameController;
    private Scene scene;

    public SceneManager(Stage stage, AccountManager accountManager, GameController gameController) {
        this.stage = stage;
        this.accountManager = accountManager;
        this.gameController = gameController;
    }

    private void switchRoot(Parent root) {
        if (scene == null) {
            scene = new Scene(root, 1220, 780);
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    private FXMLLoader createLoader(String fxmlPath) {
        return new FXMLLoader(SceneManager.class.getResource(fxmlPath));
    }

    public void showAuthView() {
        try {
            FXMLLoader loader = createLoader("/fxml/auth-view.fxml");
            Parent root = loader.load();
            AuthController controller = loader.getController();
            controller.init(this, accountManager);
            switchRoot(root);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load auth-view.fxml", e);
        }
    }

    public void showMainMenu() {
        try {
            FXMLLoader loader = createLoader("/fxml/main-menu-view.fxml");
            Parent root = loader.load();
            MainMenuController controller = loader.getController();
            controller.init(this, accountManager, gameController);
            switchRoot(root);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load main-menu-view.fxml", e);
        }
    }

    public void showLeaderboard() {
        try {
            FXMLLoader loader = createLoader("/fxml/leaderboard-view.fxml");
            Parent root = loader.load();
            LeaderboardController controller = loader.getController();
            controller.init(this, gameController);
            switchRoot(root);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load leaderboard-view.fxml", e);
        }
    }

    public void showGameView() {
        try {
            FXMLLoader loader = createLoader("/fxml/game-view.fxml");
            Parent root = loader.load();
            GameViewController controller = loader.getController();
            controller.init(this, gameController);
            switchRoot(root);
            controller.startTurnLoop();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load game-view.fxml", e);
        }
    }

    public GameController.DrawMachineResult showDrawMachineDialog() {
        try {
            FXMLLoader loader = createLoader("/fxml/draw-machine-dialog.fxml");
            Parent root = loader.load();
            Stage dialog = createModalStage("Draw Luck Machine", root);
            DrawMachineDialogController controller = loader.getController();
            controller.init(dialog, gameController);
            dialog.showAndWait();
            return controller.getResult();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load draw-machine-dialog.fxml", e);
        }
    }

    public void showCheatDialog() {
        try {
            FXMLLoader loader = createLoader("/fxml/cheat-dialog.fxml");
            Parent root = loader.load();
            Stage dialog = createModalStage("Debug & Cheat Console", root);
            CheatDialogController controller = loader.getController();
            controller.init(dialog, gameController);
            dialog.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load cheat-dialog.fxml", e);
        }
    }

    public void showRoundSummaryDialog(RoundSummary summary) {
        try {
            FXMLLoader loader = createLoader("/fxml/round-summary-dialog.fxml");
            Parent root = loader.load();
            String title = summary.isGameOver()
                    ? "Match Complete!"
                    : "Round #" + summary.getRoundNumber() + " Summary";
            Stage dialog = createModalStage(title, root);
            RoundSummaryDialogController controller = loader.getController();
            controller.init(dialog, summary);
            dialog.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load round-summary-dialog.fxml", e);
        }
    }

    public void showScoresDialog() {
        try {
            FXMLLoader loader = createLoader("/fxml/scores-dialog.fxml");
            Parent root = loader.load();
            Stage dialog = createModalStage("Match Scoreboard", root);
            ScoresDialogController controller = loader.getController();
            controller.init(dialog, gameController);
            dialog.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load scores-dialog.fxml", e);
        }
    }

    private Stage createModalStage(String title, Parent root) {
        Stage dialog = new Stage();
        dialog.initOwner(stage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(title);
        dialog.setScene(new Scene(root));
        return dialog;
    }

    public Stage getStage() {
        return stage;
    }
}
