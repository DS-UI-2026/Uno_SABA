package org.example.uno;

import controller.AccountManager;
import controller.GameController;
import javafx.application.Application;
import javafx.stage.Stage;
import view.SceneManager;

public class UnoApplication extends Application {
    @Override
    public void start(Stage stage) {
        AccountManager accountManager = new AccountManager();
        GameController gameController = new GameController(accountManager);
        SceneManager sceneManager = new SceneManager(stage, accountManager, gameController);
        sceneManager.showAuthView();
        stage.setTitle("UNO");
        stage.setMinWidth(1080);
        stage.setMinHeight(720);
        stage.show();
    }
}
