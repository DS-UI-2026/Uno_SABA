package view;

import controller.AccountManager;
import controller.GameController;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Account;
import model.DynamicArray;
import model.GameMode;
import model.GameVariant;

public class MainMenuController {
    private static final String INPUT_STYLE =
            "-fx-background-color: #0f172a; -fx-text-fill: white; -fx-prompt-text-fill: #64748b; "
                    + "-fx-border-color: #334155; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 10; -fx-font-size: 13px;";

    @FXML
    private Label nameLabel;
    @FXML
    private Label statsLabel;
    @FXML
    private Spinner<Integer> humanSpinner;
    @FXML
    private Spinner<Integer> botSpinner;
    @FXML
    private Label totalHintLabel;
    @FXML
    private VBox extraHumansBox;
    @FXML
    private ToggleGroup modeGroup;
    @FXML
    private RadioButton scoreRadio;
    @FXML
    private RadioButton roundsRadio;
    @FXML
    private ComboBox<String> presetLimitCombo;
    @FXML
    private ToggleGroup variantGroup;
    @FXML
    private RadioButton classicRadio;
    @FXML
    private RadioButton labubuRadio;
    @FXML
    private RadioButton flipRadio;
    @FXML
    private Label errorLabel;

    private SceneManager sceneManager;
    private AccountManager accountManager;
    private GameController gameController;

    private final DynamicArray<TextField> extraUserFields = new DynamicArray<>();
    private final DynamicArray<PasswordField> extraPassFields = new DynamicArray<>();

    @FXML
    private void initialize() {
        humanSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        botSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9, 3));
        presetLimitCombo.getItems().setAll("100", "500", "1000");
        presetLimitCombo.setValue("500");

        humanSpinner.valueProperty().addListener((obs, o, n) -> rebuildExtraHumans());
        botSpinner.valueProperty().addListener((obs, o, n) -> rebuildExtraHumans());
    }

    public void init(SceneManager sceneManager, AccountManager accountManager, GameController gameController) {
        this.sceneManager = sceneManager;
        this.accountManager = accountManager;
        this.gameController = gameController;

        Account current = accountManager.getCurrentAccount();
        nameLabel.setText(current.getDisplayName() + " (@" + current.getUsername() + ")");
        statsLabel.setText("Score: " + current.getTotalScore()
                + "   |   Wins: " + current.getWins()
                + "   |   Games: " + current.getGamesPlayed());
        rebuildExtraHumans();
    }

    private void rebuildExtraHumans() {
        extraHumansBox.getChildren().clear();
        extraUserFields.clear();
        extraPassFields.clear();

        int humans = humanSpinner.getValue();
        int bots = botSpinner.getValue();
        int total = humans + bots;
        totalHintLabel.setText("Total: " + total + " / 10 (Min 2, Max 10)");
        totalHintLabel.setStyle((total >= 2 && total <= 10)
                ? "-fx-text-fill: #4ade80; -fx-font-weight: bold;"
                : "-fx-text-fill: #f87171; -fx-font-weight: bold;");

        if (humans > 1) {
            Label hdr = new Label("Additional Human Accounts (must be registered)");
            hdr.setStyle("-fx-text-fill: #94a3b8; -fx-font-weight: bold; -fx-font-size: 12px;");
            extraHumansBox.getChildren().add(hdr);
            for (int i = 2; i <= humans; i++) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                Label pLbl = new Label("Player " + i + ":");
                pLbl.setStyle("-fx-text-fill: #cbd5e1; -fx-min-width: 65;");
                TextField uField = new TextField();
                uField.setPromptText("Username");
                uField.setStyle(INPUT_STYLE);
                PasswordField pField = new PasswordField();
                pField.setPromptText("Password");
                pField.setStyle(INPUT_STYLE);
                extraUserFields.add(uField);
                extraPassFields.add(pField);
                row.getChildren().addAll(pLbl, uField, pField);
                extraHumansBox.getChildren().add(row);
            }
        }
    }

    @FXML
    private void onScoreModeSelected() {
        presetLimitCombo.getItems().setAll("100", "500", "1000");
        presetLimitCombo.setValue("500");
    }

    @FXML
    private void onRoundsModeSelected() {
        presetLimitCombo.getItems().setAll("1", "3", "5", "10");
        presetLimitCombo.setValue("3");
    }

    @FXML
    private void onLeaderboard() {
        sceneManager.showLeaderboard();
    }

    @FXML
    private void onLogout() {
        accountManager.logout();
        sceneManager.showAuthView();
    }

    @FXML
    private void onExit() {
        Platform.exit();
    }

    @FXML
    private void onStartGame() {
        int humans = humanSpinner.getValue();
        int bots = botSpinner.getValue();
        int total = humans + bots;
        if (total < 2 || total > 10) {
            errorLabel.setText("Total players (humans + bots) must be between 2 and 10.");
            return;
        }
        int limit;
        try {
            limit = Integer.parseInt(presetLimitCombo.getEditor().getText().trim());
            if (limit <= 0) {
                errorLabel.setText("Limit must be a positive number.");
                return;
            }
        } catch (NumberFormatException ex) {
            errorLabel.setText("Please enter a valid positive number for the limit.");
            return;
        }

        Account current = accountManager.getCurrentAccount();
        DynamicArray<Account> humanAccounts = new DynamicArray<>();
        humanAccounts.add(current);
        for (int i = 0; i < extraUserFields.size(); i++) {
            String u = extraUserFields.get(i).getText().trim();
            String p = extraPassFields.get(i).getText();
            Account acc = accountManager.verifyAccount(u, p);
            if (acc == null) {
                errorLabel.setText("Invalid credentials for Human Player " + (i + 2) + ".");
                return;
            }
            if (containsAccount(humanAccounts, acc)) {
                errorLabel.setText("Duplicate account selected: @" + acc.getUsername());
                return;
            }
            humanAccounts.add(acc);
        }

        GameMode mode = scoreRadio.isSelected() ? GameMode.SCORE : GameMode.ROUNDS;
        GameVariant variant = GameVariant.CLASSIC;
        if (labubuRadio.isSelected()) {
            variant = GameVariant.LABUBU;
        } else if (flipRadio.isSelected()) {
            variant = GameVariant.FLIP;
        }

        gameController.startNewGame(humanAccounts, bots, mode, limit, variant);
        sceneManager.showGameView();
    }

    private boolean containsAccount(DynamicArray<Account> list, Account target) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getUsername().equals(target.getUsername())) {
                return true;
            }
        }
        return false;
    }
}
