package view;

import controller.GameController;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import model.Card;
import model.Color;
import model.DoublyNode;
import model.DynamicArray;
import model.FlipSide;
import model.GameMode;
import model.GameVariant;
import model.Node;
import model.Player;
import model.RoundSummary;

public class GameViewController {
    private static final String PRIMARY_BTN =
            "-fx-background-color: linear-gradient(to right, #2563eb, #1d4ed8); -fx-text-fill: white; "
                    + "-fx-font-weight: 900; -fx-font-size: 13px; -fx-padding: 8 18; -fx-background-radius: 10; -fx-cursor: hand;";
    private static final String SECONDARY_BTN =
            "-fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String DANGER_BTN =
            "-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String OVERLAY_CARD_STYLE =
            "-fx-background-color: rgba(30, 41, 59, 0.94); -fx-border-color: rgba(255, 255, 255, 0.14); "
                    + "-fx-border-width: 1; -fx-background-radius: 16; -fx-border-radius: 16;";

    @FXML
    private BorderPane mainPane;
    @FXML
    private Label roundLabel;
    @FXML
    private Label variantLabel;
    @FXML
    private Label directionLabel;
    @FXML
    private Label winCondLabel;
    @FXML
    private Label penaltyLabel;
    @FXML
    private Label bannerLabel;
    @FXML
    private Label activeColorLabel;
    @FXML
    private Circle activeColorDot;
    @FXML
    private HBox playersBar;
    @FXML
    private StackPane drawPileHolder;
    @FXML
    private StackPane discardPileHolder;
    @FXML
    private VBox logBox;
    @FXML
    private HBox controlsBar;
    @FXML
    private HBox handTray;
    @FXML
    private Label handTitleLabel;
    @FXML
    private StackPane overlayLayer;

    private SceneManager sceneManager;
    private GameController controller;
    private PauseTransition botTimer;
    private Player lastHumanShown = null;
    private boolean handHiddenForHandoff = false;
    private Player displayedHuman = null;
    private boolean handlingRoundFinish = false;

    public void init(SceneManager sceneManager, GameController controller) {
        this.sceneManager = sceneManager;
        this.controller = controller;
    }

    @FXML
    private void onScores() {
        sceneManager.showScoresDialog();
    }

    @FXML
    private void onCheat() {
        stopBotTimer();
        sceneManager.showCheatDialog();
        if (!controller.isRoundActive() && controller.getLastRoundSummary() != null) {
            handleRoundFinished();
        } else {
            refreshAll();
            scheduleNextIfBot();
        }
    }

    @FXML
    private void onQuit() {
        stopBotTimer();
        controller.quitGame();
        sceneManager.showMainMenu();
    }

    public void startTurnLoop() {
        overlayLayer.setVisible(false);
        displayedHuman = findFirstHuman();
        lastHumanShown = null;
        handHiddenForHandoff = false;
        refreshAll();
        if (controller.isWaitingInitialWildColor()) {
            showColorPickerOverlay("Choose Starting Color for Initial WILD", color -> {
                controller.chooseInitialWildColor(color);
                refreshAll();
                scheduleNextIfBot();
            });
            return;
        }
        scheduleNextIfBot();
    }

    private void refreshAll() {
        applyThemeForSide();

        roundLabel.setText("ROUND #" + controller.getCurrentRoundNumber());
        String sideText = controller.getVariant() == GameVariant.FLIP
                ? " (" + controller.getActiveSide().name() + " SIDE)" : "";
        variantLabel.setText(controller.getVariant().name() + sideText);
        directionLabel.setText(controller.getTurnManager().isClockwise() ? "CLOCKWISE (CW)" : "COUNTER-CLOCKWISE (CCW)");
        winCondLabel.setText(controller.getMode() == GameMode.SCORE
                ? "Target: " + controller.getTargetLimit() + " pts"
                : "Target: " + controller.getTargetLimit() + " rounds");

        int pendingPenalty = controller.peekPendingPenalty();
        penaltyLabel.setVisible(pendingPenalty > 0);
        penaltyLabel.setManaged(pendingPenalty > 0);
        penaltyLabel.setText("PENDING PENALTY: +" + pendingPenalty);

        String banner = controller.getLastBannerEvent();
        bannerLabel.setText(banner == null ? "" : banner);
        if (banner != null && banner.startsWith("FORGOT UNO!")) {
            bannerLabel.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-size: 14px; "
                    + "-fx-font-weight: 900; -fx-padding: 6 16; -fx-background-radius: 10;");
        } else {
            bannerLabel.setStyle("-fx-text-fill: #facc15; -fx-font-size: 15px; -fx-font-weight: 900;");
        }
        if (banner != null && !banner.isEmpty()) {
            FadeTransition ft = new FadeTransition(Duration.millis(260), bannerLabel);
            ft.setFromValue(0.3);
            ft.setToValue(1.0);
            ft.play();
        }

        renderPlayersBar();
        renderCenterPiles();
        renderActionLog();
        renderHumanControlsAndHand();
    }

    private void applyThemeForSide() {
        if (controller.getActiveSide() == FlipSide.DARK) {
            mainPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e0536, #2e1065, #090d1f);");
        } else {
            mainPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #11382d, #0f172a);");
        }
    }

    private void renderPlayersBar() {
        playersBar.getChildren().clear();
        Player current = controller.getTurnManager().getCurrentPlayer();
        DoublyNode<Player> node = controller.getTurnManager().getPlayers().getHead();
        int count = controller.getTurnManager().getPlayerCount();
        for (int i = 0; i < count; i++) {
            Player p = node.getData();
            boolean isActive = (p == current);
            VBox pill = new VBox(3);
            pill.setAlignment(Pos.CENTER);
            pill.setPadding(new Insets(8, 16, 8, 16));
            String border = isActive ? "#facc15" : "rgba(255,255,255,0.14)";
            String bg = isActive ? "rgba(250, 204, 21, 0.16)" : "rgba(30, 41, 59, 0.72)";
            pill.setStyle("-fx-background-color: " + bg + "; -fx-border-color: " + border
                    + "; -fx-border-width: " + (isActive ? 2 : 1)
                    + "; -fx-background-radius: 12; -fx-border-radius: 12;");

            String tag = p.isBot() ? " [BOT]" : "";
            Label name = new Label(p.getName() + tag);
            name.setStyle("-fx-text-fill: " + (isActive ? "#facc15" : "white") + "; -fx-font-weight: bold; -fx-font-size: 13px;");

            String unoBadge = p.getHand().size() == 1 ? "  UNO!" : "";
            Label cards = new Label(p.getHand().size() + " cards | " + p.getCurrentGameScore() + " pts" + unoBadge);
            cards.setStyle("-fx-text-fill: " + (p.getHand().size() == 1 ? "#f87171" : "#94a3b8")
                    + "; -fx-font-size: 11px; -fx-font-weight: bold;");

            pill.getChildren().addAll(name, cards);
            playersBar.getChildren().add(pill);
            node = node.getNext();
        }
    }

    private void renderCenterPiles() {
        drawPileHolder.getChildren().clear();
        StackPane back = CardNode.createCardBack(controller.getDeck().getDrawCount(), controller.getActiveSide(), 1.15);
        Player current = controller.getTurnManager().getCurrentPlayer();
        boolean canClickDraw = controller.isRoundActive()
                && current != null
                && !current.isBot()
                && !controller.isWaitingInitialWildColor()
                && controller.getPendingDrawnCard() == null
                && !handHiddenForHandoff;
        if (canClickDraw) {
            back.setOnMouseClicked(e -> handleDrawClick());
        }
        drawPileHolder.getChildren().add(back);

        discardPileHolder.getChildren().clear();
        Card top = controller.getDeck().getTopCard();
        if (top != null) {
            CardNode topNode = new CardNode(top, controller.getActiveSide(), false, false, 1.15);
            ScaleTransition st = new ScaleTransition(Duration.millis(180), topNode);
            st.setFromX(0.88);
            st.setFromY(0.88);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            discardPileHolder.getChildren().add(topNode);
        }

        Color activeColor = controller.getActiveColor();
        activeColorDot.setFill(javafx.scene.paint.Color.web(CardNode.colorToHex(activeColor)));
        activeColorDot.setStroke(javafx.scene.paint.Color.WHITE);
        activeColorDot.setStrokeWidth(2);
        activeColorLabel.setText("ACTIVE COLOR: " + activeColor.name());
    }

    private void renderActionLog() {
        logBox.getChildren().clear();
        DynamicArray<String> logs = controller.getActionLog();
        int start = Math.max(0, logs.size() - 12);
        for (int i = logs.size() - 1; i >= start; i--) {
            Label l = new Label(logs.get(i));
            l.setWrapText(true);
            l.setStyle("-fx-text-fill: " + (i == logs.size() - 1 ? "#f8fafc" : "#94a3b8")
                    + "; -fx-font-size: 11.5px;");
            logBox.getChildren().add(l);
        }
    }

    private void renderHumanControlsAndHand() {
        controlsBar.getChildren().clear();
        handTray.getChildren().clear();

        Player current = controller.getTurnManager().getCurrentPlayer();
        if (current != null && !current.isBot()) {
            if (countHumanPlayers() > 1 && lastHumanShown != null && lastHumanShown != current && !handHiddenForHandoff) {
                handHiddenForHandoff = true;
                showHandoffOverlay(current);
            }
            displayedHuman = current;
            lastHumanShown = current;
        }

        Player viewer = displayedHuman != null ? displayedHuman : findFirstHuman();
        if (viewer == null) {
            handTitleLabel.setText("Spectating Bot Match");
            return;
        }

        boolean isMyTurn = controller.isRoundActive()
                && current == viewer
                && !viewer.isBot()
                && !controller.isWaitingInitialWildColor()
                && !handHiddenForHandoff;

        handTitleLabel.setText(viewer.getName() + "'s Hand (" + viewer.getHand().size() + " cards)"
                + (isMyTurn ? "  - YOUR TURN" : "  - Waiting for " + (current != null ? current.getName() : "")));

        Button sortBtn = new Button("Sort Hand");
        sortBtn.setStyle(SECONDARY_BTN);
        sortBtn.setOnAction(e -> {
            controller.sortPlayerHand(viewer);
            refreshAll();
        });
        controlsBar.getChildren().add(sortBtn);

        if (controller.isRoundActive() && !handHiddenForHandoff) {
            if (isMyTurn && viewer.getHand().size() == 2 && !viewer.hasCalledUno()) {
                Button unoBtn = new Button("CALL UNO!");
                unoBtn.setStyle("-fx-background-color: #eab308; -fx-text-fill: #0f172a; -fx-font-weight: 900; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;");
                unoBtn.setOnAction(e -> {
                    controller.callUno(viewer);
                    refreshAll();
                });
                controlsBar.getChildren().add(unoBtn);
            } else if (viewer.getHand().size() <= 2 && viewer.hasCalledUno()) {
                Label unoDone = new Label("UNO! OK");
                unoDone.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: 900; -fx-padding: 8 14; -fx-background-radius: 8;");
                controlsBar.getChildren().add(unoDone);
            }
        }

        if (isMyTurn) {
            if (controller.getPendingDrawnCard() != null) {
                Button playDrawnBtn = new Button("Play Drawn (" + controller.getPendingDrawnCard().displayLabel(controller.getActiveSide()) + ")");
                playDrawnBtn.setStyle(PRIMARY_BTN);
                playDrawnBtn.setOnAction(e -> handlePlayDrawnCard());

                Button passBtn = new Button("Pass");
                passBtn.setStyle(SECONDARY_BTN);
                passBtn.setOnAction(e -> {
                    controller.passAfterDraw();
                    afterMoveTransition();
                });
                controlsBar.getChildren().addAll(playDrawnBtn, passBtn);
            } else if (controller.hasPendingPenalty()) {
                int pending = controller.peekPendingPenalty();
                Button drawPenaltyBtn = new Button("Draw Penalty (+" + pending + ")");
                drawPenaltyBtn.setStyle(DANGER_BTN);
                drawPenaltyBtn.setOnAction(e -> handleDrawClick());

                Button machineBtn = new Button("Spin Draw Machine");
                machineBtn.setStyle("-fx-background-color: #eab308; -fx-text-fill: #0f172a; -fx-font-weight: 900; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;");
                machineBtn.setOnAction(e -> {
                    sceneManager.showDrawMachineDialog();
                    afterMoveTransition();
                });
                controlsBar.getChildren().addAll(drawPenaltyBtn, machineBtn);
            } else {
                Button drawBtn = new Button("Draw Card");
                drawBtn.setStyle(PRIMARY_BTN);
                drawBtn.setOnAction(e -> handleDrawClick());
                controlsBar.getChildren().add(drawBtn);
            }
        }

        if (handHiddenForHandoff) {
            return;
        }

        FlipSide side = controller.getActiveSide();
        Node<Card> node = viewer.getHand().getHead();
        int idx = 0;
        while (node != null) {
            Card card = node.getData();
            final int cardIdx = idx;
            boolean playable = isMyTurn
                    && controller.getPendingDrawnCard() == null
                    && controller.isCardPlayable(viewer, cardIdx);
            CardNode cardNode = new CardNode(card, side, playable, isMyTurn && controller.getPendingDrawnCard() == null, 1.0);
            if (playable) {
                cardNode.setOnMouseClicked(e -> handleHumanPlayCardClick(card, cardIdx));
            }
            handTray.getChildren().add(cardNode);
            idx++;
            node = node.getNext();
        }
    }

    private void handleHumanPlayCardClick(Card card, int cardIndex) {
        FlipSide side = controller.getActiveSide();
        boolean needsTarget = controller.getRuleManager().requiresTargetPlayer(card, side);
        boolean needsColor = controller.getRuleManager().isWildCard(card, side);
        Player current = controller.getTurnManager().getCurrentPlayer();

        if (current.getHand().size() == 1) {
            Color fallbackColor = controller.getRuleManager().getPlayableColors(side)[0];
            controller.playHumanCard(cardIndex, fallbackColor, null);
            afterMoveTransition();
            return;
        }

        if (needsTarget) {
            showTargetAndColorOverlay(current, (target, color) -> {
                controller.playHumanCard(cardIndex, color, target);
                afterMoveTransition();
            });
        } else if (needsColor) {
            showColorPickerOverlay("Choose Next Active Color", color -> {
                controller.playHumanCard(cardIndex, color, null);
                afterMoveTransition();
            });
        } else {
            controller.playHumanCard(cardIndex, null, null);
            afterMoveTransition();
        }
    }

    private void handlePlayDrawnCard() {
        Card drawn = controller.getPendingDrawnCard();
        if (drawn == null) return;
        FlipSide side = controller.getActiveSide();
        boolean needsTarget = controller.getRuleManager().requiresTargetPlayer(drawn, side);
        boolean needsColor = controller.getRuleManager().isWildCard(drawn, side);
        Player current = controller.getTurnManager().getCurrentPlayer();

        if (needsTarget) {
            showTargetAndColorOverlay(current, (target, color) -> {
                controller.playDrawnCard(color, target);
                afterMoveTransition();
            });
        } else if (needsColor) {
            showColorPickerOverlay("Choose Next Active Color", color -> {
                controller.playDrawnCard(color, null);
                afterMoveTransition();
            });
        } else {
            controller.playDrawnCard(null, null);
            afterMoveTransition();
        }
    }

    private void handleDrawClick() {
        controller.drawHumanCard();
        afterMoveTransition();
    }

    private void afterMoveTransition() {
        if (!controller.isRoundActive() && controller.getLastRoundSummary() != null) {
            handleRoundFinished();
            return;
        }
        refreshAll();
        scheduleNextIfBot();
    }

    private void scheduleNextIfBot() {
        stopBotTimer();
        if (!controller.isRoundActive() || controller.isWaitingInitialWildColor() || handHiddenForHandoff) {
            return;
        }
        Player current = controller.getTurnManager().getCurrentPlayer();
        if (current != null && current.isBot()) {
            String banner = controller.getLastBannerEvent();
            int delayMs = (banner != null && banner.startsWith("FORGOT UNO!")) ? 1600 : 720;
            botTimer = new PauseTransition(Duration.millis(delayMs));
            botTimer.setOnFinished(e -> {
                controller.executeBotTurn();
                afterMoveTransition();
            });
            botTimer.play();
        }
    }

    private void stopBotTimer() {
        if (botTimer != null) {
            botTimer.stop();
            botTimer = null;
        }
    }

    private void handleRoundFinished() {
        if (handlingRoundFinish) {
            return;
        }
        handlingRoundFinish = true;
        stopBotTimer();
        refreshAll();
        RoundSummary summary = controller.getLastRoundSummary();
        if (summary == null) {
            handlingRoundFinish = false;
            return;
        }
        Platform.runLater(() -> {
            try {
                sceneManager.showRoundSummaryDialog(summary);
                if (summary.isGameOver()) {
                    sceneManager.showMainMenu();
                } else {
                    controller.startNextRound();
                    startTurnLoop();
                }
            } finally {
                handlingRoundFinish = false;
            }
        });
    }

    private interface ColorCallback {
        void onSelected(Color color);
    }

    private interface TargetColorCallback {
        void onSelected(Player target, Color color);
    }

    private void showColorPickerOverlay(String prompt, ColorCallback callback) {
        overlayLayer.getChildren().clear();
        VBox box = new VBox(18);
        box.setMaxWidth(420);
        box.setMaxHeight(240);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(26));
        box.setStyle(OVERLAY_CARD_STYLE);

        Label title = new Label(prompt);
        title.setStyle("-fx-text-fill: white; -fx-font-weight: 900; -fx-font-size: 16px;");

        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER);
        Color[] colors = controller.getRuleManager().getPlayableColors(controller.getActiveSide());
        for (Color c : colors) {
            Button b = new Button(c.name());
            b.setPrefSize(84, 54);
            b.setStyle("-fx-background-color: " + CardNode.colorToHex(c)
                    + "; -fx-text-fill: white; -fx-font-weight: 900; -fx-background-radius: 12; -fx-cursor: hand;");
            b.setOnAction(e -> {
                overlayLayer.setVisible(false);
                callback.onSelected(c);
            });
            row.getChildren().add(b);
        }

        box.getChildren().addAll(title, row);
        overlayLayer.getChildren().add(box);
        overlayLayer.setVisible(true);
    }

    private void showTargetAndColorOverlay(Player current, TargetColorCallback callback) {
        overlayLayer.getChildren().clear();
        VBox box = new VBox(16);
        box.setMaxWidth(480);
        box.setMaxHeight(340);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(26));
        box.setStyle(OVERLAY_CARD_STYLE);

        Label title = new Label("LABUBU SWAP HANDS: Pick Target Player");
        title.setStyle("-fx-text-fill: #fde047; -fx-font-weight: 900; -fx-font-size: 16px;");

        VBox targetButtons = new VBox(8);
        targetButtons.setAlignment(Pos.CENTER);
        DoublyNode<Player> node = controller.getTurnManager().getPlayers().getHead();
        for (int i = 0; i < controller.getTurnManager().getPlayerCount(); i++) {
            Player candidate = node.getData();
            if (candidate != current) {
                Button btn = new Button(candidate.getName() + " (" + candidate.getHand().size() + " cards)");
                btn.setMaxWidth(300);
                btn.setStyle(SECONDARY_BTN);
                btn.setOnAction(e -> showColorPickerOverlay("Choose Color After Swapping With " + candidate.getName(),
                        color -> callback.onSelected(candidate, color)));
                targetButtons.getChildren().add(btn);
            }
            node = node.getNext();
        }

        box.getChildren().addAll(title, targetButtons);
        overlayLayer.getChildren().add(box);
        overlayLayer.setVisible(true);
    }

    private void showHandoffOverlay(Player nextHuman) {
        overlayLayer.getChildren().clear();
        VBox box = new VBox(18);
        box.setMaxWidth(420);
        box.setMaxHeight(220);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(28));
        box.setStyle(OVERLAY_CARD_STYLE);

        Label title = new Label("Pass Screen to " + nextHuman.getName());
        title.setStyle("-fx-text-fill: #facc15; -fx-font-weight: 900; -fx-font-size: 18px;");

        Label sub = new Label("Cards are hidden to keep hands private.");
        sub.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");

        Button readyBtn = new Button("I am " + nextHuman.getName() + " - Show My Hand");
        readyBtn.setStyle(PRIMARY_BTN);
        readyBtn.setOnAction(e -> {
            handHiddenForHandoff = false;
            overlayLayer.setVisible(false);
            refreshAll();
        });

        box.getChildren().addAll(title, sub, readyBtn);
        overlayLayer.getChildren().add(box);
        overlayLayer.setVisible(true);
    }

    private Player findFirstHuman() {
        DoublyNode<Player> node = controller.getTurnManager().getPlayers().getHead();
        for (int i = 0; i < controller.getTurnManager().getPlayerCount(); i++) {
            if (!node.getData().isBot()) {
                return node.getData();
            }
            node = node.getNext();
        }
        return null;
    }

    private int countHumanPlayers() {
        int humans = 0;
        DoublyNode<Player> node = controller.getTurnManager().getPlayers().getHead();
        for (int i = 0; i < controller.getTurnManager().getPlayerCount(); i++) {
            if (!node.getData().isBot()) {
                humans++;
            }
            node = node.getNext();
        }
        return humans;
    }
}
