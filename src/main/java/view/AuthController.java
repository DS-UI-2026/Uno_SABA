package view;

import controller.AccountManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AuthController {
    private static final String ACTIVE_TAB_STYLE =
            "-fx-background-color: #1e3a8a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 24; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String INACTIVE_TAB_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-font-weight: bold; -fx-padding: 8 24; -fx-background-radius: 8; -fx-cursor: hand;";

    @FXML
    private Label subtitleLabel;
    @FXML
    private Button loginTabBtn;
    @FXML
    private Button registerTabBtn;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField displayNameField;
    @FXML
    private Label statusLabel;
    @FXML
    private Button submitBtn;

    private SceneManager sceneManager;
    private AccountManager accountManager;
    private boolean registerMode = false;

    public void init(SceneManager sceneManager, AccountManager accountManager) {
        this.sceneManager = sceneManager;
        this.accountManager = accountManager;
        updateModeUI();
    }

    @FXML
    private void onSelectLoginTab() {
        registerMode = false;
        updateModeUI();
    }

    @FXML
    private void onSelectRegisterTab() {
        registerMode = true;
        updateModeUI();
    }

    private void updateModeUI() {
        subtitleLabel.setText(registerMode ? "Create a new player account" : "Sign in to play");
        loginTabBtn.setStyle(registerMode ? INACTIVE_TAB_STYLE : ACTIVE_TAB_STYLE);
        registerTabBtn.setStyle(registerMode ? ACTIVE_TAB_STYLE : INACTIVE_TAB_STYLE);
        displayNameField.setVisible(registerMode);
        displayNameField.setManaged(registerMode);
        submitBtn.setText(registerMode ? "Create Account" : "Sign In");
        statusLabel.setText("");
    }

    @FXML
    private void onSubmit() {
        String u = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String p = passwordField.getText() == null ? "" : passwordField.getText();
        if (registerMode) {
            String d = displayNameField.getText() == null ? "" : displayNameField.getText().trim();
            AccountManager.AuthResult res = accountManager.register(u, p, d);
            if (res == AccountManager.AuthResult.OK) {
                accountManager.login(u, p);
                sceneManager.showMainMenu();
            } else {
                statusLabel.setText(describeAuthError(res));
            }
        } else {
            AccountManager.AuthResult res = accountManager.login(u, p);
            if (res == AccountManager.AuthResult.OK) {
                sceneManager.showMainMenu();
            } else {
                statusLabel.setText(describeAuthError(res));
            }
        }
    }

    private String describeAuthError(AccountManager.AuthResult res) {
        switch (res) {
            case INVALID_USERNAME: return "Username cannot be empty or contain spaces.";
            case USERNAME_TAKEN: return "That username is already registered.";
            case WEAK_PASSWORD: return "Password must be at least 4 characters.";
            case INVALID_DISPLAY_NAME: return "Display name cannot be empty.";
            case WRONG_CREDENTIALS: return "Invalid username or password.";
            default: return "";
        }
    }
}
