package project;

import java.util.HashSet;
import java.util.Set;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Shared window controls keep quitting separate from either mode's scoring. */
final class GameWindow {
    private final Stage stage;
    private final Scene scene;
    private final StackPane root;
    private final Node gameContent;
    private final VBox quitScreen;
    private final Set<KeyCode> held = new HashSet<>();
    private Runnable pause = () -> {};
    private Runnable resume = () -> {};
    private Runnable stop = () -> {};
    private Node previousFocus;
    private boolean confirming;
    private Runnable escapeAction = this::showQuit;

    GameWindow(Stage stage, Scene scene, StackPane root, Node gameContent) {
        this.stage = stage;
        this.scene = scene;
        this.root = root;
        this.gameContent = gameContent;
        Label title = new Label("QUIT GAME?");
        title.setStyle("-fx-font-family: 'System'; -fx-font-size: 52px;"
                + "-fx-font-weight: bold; -fx-text-fill: white;");
        Label message = new Label("Are you sure you want to quit?");
        message.setStyle("-fx-font-family: 'System'; -fx-font-size: 22px; -fx-text-fill: white;");
        Button yes = quitButton("Yes");
        yes.setOnAction(e -> quit());
        Button no = quitButton("No");
        no.setOnAction(e -> cancelQuit());
        HBox buttons = new HBox(12, yes, no);
        buttons.setAlignment(Pos.CENTER);
        quitScreen = new VBox(28, title, message, buttons);
        quitScreen.setAlignment(Pos.CENTER);
        quitScreen.setStyle("-fx-background-color: black;");
        quitScreen.setFocusTraversable(true);

        // Scene filters take precedence over all mode-specific controls.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            KeyCode key = e.getCode();
            boolean controlled = key == KeyCode.ESCAPE || key == KeyCode.F11
                    || (confirming && (key == KeyCode.ENTER || key == KeyCode.SPACE));
            if (!controlled && !held.contains(key)) return;
            e.consume();
            if (!held.add(key)) return;
            if (key == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
            } else if (key == KeyCode.ESCAPE) {
                if (confirming) cancelQuit(); else escapeAction.run();
            } else if (confirming) {
                quit();
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            if (held.remove(e.getCode())) e.consume();
        });
        stage.focusedProperty().addListener((obs, oldValue, focused) -> {
            if (!focused) held.clear();
        });
        stage.setOnCloseRequest(e -> {
            e.consume();
            showQuit();
        });
        stage.setFullScreenExitHint("Press F11 to return to a window.");
    }

    private Button quitButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(140);
        button.setStyle("-fx-font-family: 'System'; -fx-font-size: 24px; -fx-font-weight: bold;"
                + "-fx-text-fill: white; -fx-background-color: #242424;"
                + "-fx-border-color: white; -fx-border-width: 1; -fx-cursor: hand;");
        return button;
    }

    void setEscapeAction(Runnable action) {
        escapeAction = action;
    }

    void setRunControls(Runnable pause, Runnable resume, Runnable stop) {
        this.pause = pause;
        this.resume = resume;
        this.stop = stop;
    }

    void showQuit() {
        if (confirming) return;
        confirming = true;
        previousFocus = scene.getFocusOwner();
        pause.run();
        // Keep the underlying mode attached so No can resume the exact same run.
        gameContent.setDisable(true);
        root.getChildren().add(quitScreen);
        quitScreen.requestFocus();
    }

    private void cancelQuit() {
        root.getChildren().remove(quitScreen);
        gameContent.setDisable(false);
        confirming = false;
        resume.run();
        if (previousFocus != null) previousFocus.requestFocus();
        else gameContent.requestFocus();
    }

    void stopRun() {
        stop.run();
    }

    private void quit() {
        stopRun();
        stage.hide();
        Platform.exit();
    }
}
