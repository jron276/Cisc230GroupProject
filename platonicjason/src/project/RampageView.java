package project;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Displays one Rampage screen at a time. The caller supplies the game state,
 * checks answers, and decides what to show when a button or timer fires.
 */
public final class RampageView extends VBox {
    private final Label health = label("", "body");
    private final Label cash = label("", "eyebrow");
    private final Label payout = label("", "accent");
    private final Label clock = label("", "accent");
    private final ProgressBar timeBar = new ProgressBar();
    private final ProgressBar healthBar = new ProgressBar();
    private final Timeline timer = new Timeline();
    private long startNanos;
    private boolean waiting;
    private DoubleConsumer onTick;
    private Runnable confirm;
    private Runnable feedbackNext;
    private final Map<KeyCode, Button> answerKeys = new HashMap<>();
    private long pausedNanos;
    private Runnable exitAction;

    public RampageView() {
        getStyleClass().add("panel");
        setFocusTraversable(true);
        setMaxWidth(650);
        setMaxHeight(Region.USE_PREF_SIZE);
        timeBar.setMaxWidth(Double.MAX_VALUE);
        healthBar.setPrefWidth(90);
        healthBar.getStyleClass().add("health");
        timer.setCycleCount(Timeline.INDEFINITE);
        // Consume shortcuts before a focused control can process the same press.
        addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            Button answer = answerKeys.get(event.getCode());
            if (answer != null) {
                event.consume();
                answer.fire();
                return;
            }
            Runnable action = event.getCode() == KeyCode.ENTER ? confirm
                    : event.getCode() == KeyCode.SPACE ? feedbackNext : null;
            if (action != null) {
                event.consume();
                action.run();
            }
        });

        // A hidden question must never send a late timeout to a new screen.
        sceneProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                stopTimer();
            }
        });
    }

    public void setExitAction(Runnable action) {
        exitAction = action;
    }

    public void handleEscape() {
        if (exitAction != null) exitAction.run();
    }

    static Label label(String text, String style) {
        Label item = new Label(text);
        item.getStyleClass().add(style);
        item.setWrapText(true);
        item.setMaxWidth(Double.MAX_VALUE);
        item.setMinHeight(Region.USE_PREF_SIZE);
        return item;
    }

    static Button button(String text, String style) {
        Button item = new Button(text);
        item.getStyleClass().add(style);
        item.setMaxWidth(Double.MAX_VALUE);
        item.setMinHeight(Region.USE_PREF_SIZE);
        item.setWrapText(true);
        return item;
    }

    private HBox row(Region left, Region right) {
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox line = new HBox(8, left, gap, right);
        line.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return line;
    }

    private void clearScreen() {
        stopTimer();
        confirm = null;
        feedbackNext = null;
        answerKeys.clear();
        getChildren().clear();
        requestFocus();
    }

    /** Sends a trimmed, nonempty name to the caller when the player starts. */
    public void showSetup(String description, Consumer<String> start, Runnable back) {
        showSetup(description, (name, difficulty) -> start.accept(name), back);
    }

    public void showSetup(String description, BiConsumer<String, Round.Difficulty> start, Runnable back) {
        clearScreen();
        TextField name = new TextField();
        name.setPromptText("Player name");
        name.setAccessibleText("Player name");
        ToggleGroup difficulties = new ToggleGroup();
        VBox choices = new VBox(8);
        for (Round.Difficulty difficulty : Round.Difficulty.values()) {
            int stars = Round.forQuestion(1, difficulty).getStars();
            RadioButton choice = new RadioButton(difficulty + "  " + starsText(stars));
            choice.setStyle("-fx-text-fill: white;");
            choice.setToggleGroup(difficulties);
            choice.setUserData(difficulty);
            choice.setSelected(difficulty == Round.Difficulty.EASY);
            choices.getChildren().add(choice);
        }
        Button begin = button("Start Rampage", "primary");
        begin.setDisable(true);
        name.textProperty().addListener((obs, oldName, newName) ->
                begin.setDisable(newName.trim().isEmpty()));
        begin.setOnAction(e -> start.accept(name.getText().trim(), (Round.Difficulty) difficulties.getSelectedToggle().getUserData()));
        Button cancel = button("Back", "secondary");
        cancel.setOnAction(e -> back.run());

        // Keep arrow navigation in screen order, including both ends of the radio group.
        var controls = new java.util.ArrayList<javafx.scene.Node>();
        controls.add(name);
        controls.addAll(choices.getChildren());
        controls.add(begin);
        controls.add(cancel);
        for (var control : controls) {
            control.getStyleClass().add("setup-control");
            control.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                KeyCode key = event.getCode();
                if (key == KeyCode.ENTER) {
                    event.consume();
                    if (control == name) {
                        if (!begin.isDisabled()) {
                            ((RadioButton) difficulties.getSelectedToggle()).requestFocus();
                        }
                    } else if (control instanceof RadioButton choice) {
                        choice.setSelected(true);
                        if (begin.isDisabled()) name.requestFocus();
                        else begin.requestFocus();
                    } else if (control instanceof Button button) {
                        button.fire();
                    }
                    return;
                }

                // Leave Left and Right available for editing the player's name.
                if (control == name && (key == KeyCode.LEFT || key == KeyCode.RIGHT)) return;
                int step = switch (key) {
                    case UP, LEFT -> -1;
                    case DOWN, RIGHT -> 1;
                    default -> 0;
                };
                if (step == 0) return;
                event.consume();
                int index = controls.indexOf(control);
                do {
                    index = Math.floorMod(index + step, controls.size());
                } while (controls.get(index).isDisabled());
                var next = controls.get(index);
                if (next instanceof RadioButton choice) choice.setSelected(true);
                next.requestFocus();
            });
        }
        getChildren().addAll(label("SINGLE PLAYER   /   RAMPAGE", "eyebrow"),
                label("Ready to play?", "heading"), label(description, "body"),
                name, label("Choose difficulty", "eyebrow"), choices, begin, cancel);
        name.requestFocus();
    }

    /** Shows the incoming wave. Enter, a click, or the countdown advances once. */
    public void showWave(int stars, String difficulty, String details, int seconds, Runnable next) {
        clearScreen();
        Button skip = button("Continue   /   Enter", "primary");
        skip.setDefaultButton(true);
        confirm = skip::fire;
        skip.setOnAction(e -> {
            if (skip.getParent() == this) {
                finish(next);
            }
        });
        getChildren().addAll(row(label("RAMPAGE   /   " + difficulty, "eyebrow"), clock),
                label("Wave " + stars + "     " + starsText(stars), "heading"),
                label(details, "body"), timeBar, skip);
        startTimer(seconds, next);
    }

    private String starsText(int stars) {
        return "★".repeat(stars) + "☆".repeat(6 - stars);
    }

    /** Refreshes the displayed values without changing the player's balance or health. */
    public void updateStats(int hp, double balance) {
        health.setText(hp + " HP");
        healthBar.setProgress(hp / 100.0);
        cash.setText(String.format(java.util.Locale.US, "$%,.0f", balance));
    }

    /** The scoring code can refresh the offer while the question is visible. */
    public void setPayout(String text) {
        payout.setText(text);
    }

    /** Optional callback for updating the displayed offer during the current question. */
    public void setOnTick(DoubleConsumer onTick) {
        this.onTick = onTick;
    }

    /**
     * Displays two or four answers. onChoice receives the zero-based option
     * and elapsed seconds. An expired clock calls only onTimeout.
     */
    public void showQuestion(int stars, String progress, String topic, String prompt,
            String[] choices, int seconds, BiConsumer<Integer, Double> onChoice,
            Runnable onTimeout) {
        clearScreen();
        HBox stats = new HBox(10, healthBar, health, cash);
        stats.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        getChildren().addAll(row(label(starsText(stars), "stars"), stats),
                row(label(progress, "eyebrow"), clock), timeBar,
                row(label(topic, "muted"), payout), label(prompt, "question"));
        for (int i = 0; i < choices.length; i++) {
            int index = i;
            boolean trueFalse = choices.length == 2
                    && (choices[i].equalsIgnoreCase("True") || choices[i].equalsIgnoreCase("False"));
            String shortcut = trueFalse ? choices[i].substring(0, 1).toUpperCase(java.util.Locale.ROOT)
                    : String.valueOf((char) ('A' + i));
            Button choice = button(shortcut + "     " + choices[i], "answer");
            answerKeys.put(KeyCode.valueOf(shortcut), choice);
            choice.setOnAction(e -> {
                if (choice.getParent() != this || !waiting) {
                    return;
                }
                double elapsed = elapsedSeconds();
                if (elapsed >= seconds) {
                    finish(onTimeout);
                } else {
                    finish(() -> onChoice.accept(index, elapsed));
                }
            });
            getChildren().add(choice);
        }
        startTimer(seconds, onTimeout);
    }

    /** Displays the feedback supplied by the answer checker. */
    public void showFeedback(String title, String message, String summary, Runnable next) {
        // Loading errors stay visible until acknowledged.
        showFeedback(title, message, summary, 0, next);
    }

    public void showFeedback(String title, String message, String summary, int seconds, Runnable next) {
        clearScreen();
        Button proceed = button("Continue   /   Enter or Space", "primary");
        confirm = proceed::fire;
        feedbackNext = proceed::fire;
        proceed.setDefaultButton(true);
        proceed.setOnAction(e -> {
            if (proceed.getParent() != this) return;
            if (seconds > 0) finish(next);
            else next.run();
        });
        Label heading = label("RAMPAGE   /   FEEDBACK", "eyebrow");
        if (seconds > 0) {
            getChildren().addAll(row(heading, clock), timeBar);
            startTimer(seconds, next);
        } else {
            getChildren().add(heading);
        }
        getChildren().addAll(label(title, "heading"), label(message, "body"),
                label(summary, "accent"), proceed);
    }

    /** Displays the supplied outcome and breakdown. This view never saves a result. */
    public void showResult(String outcome, String player, String breakdown, String total,
            Runnable replay, Runnable difficulty, Runnable modes, Runnable back, Leaderboard scores) {
        clearScreen();
        Button again = button("Play Again", "primary");
        again.setOnAction(e -> replay.run());
        exitAction = modes;
        Button changeDifficulty = button("Change Difficulty", "secondary");
        changeDifficulty.setOnAction(e -> difficulty.run());
        Button changeModes = button("Change Modes", "secondary");
        changeModes.setOnAction(e -> modes.run());
        Button leaderboard = button("View Leaderboard", "secondary");
        leaderboard.setOnAction(e -> {
            var root = (javafx.scene.layout.StackPane) getParent();
            exitAction = back;
            new LeaderboardScreen(root, scores).show(() -> {
                exitAction = modes;
                root.getChildren().setAll(this);
                leaderboard.requestFocus();
            });
        });
        Button menu = button("Main Menu", "secondary");
        menu.setOnAction(e -> back.run());
        getChildren().addAll(label(player, "eyebrow"), label(outcome, "heading"),
                label(breakdown, "body"), label(total, "question"), again, changeDifficulty, changeModes, leaderboard, menu);
        // Follow the displayed order.
        var options = java.util.List.of(again, changeDifficulty, changeModes, leaderboard, menu);
        for (Button option : options) {
            option.setOnMouseEntered(e -> option.requestFocus());
            option.focusedProperty().addListener((obs, old, focused) ->
                    option.setStyle(focused ? "-fx-border-color: #70c9ff; -fx-border-width: 2;"
                            + " -fx-background-color: #51416e; -fx-text-fill: white;" : ""));
            option.setOnKeyPressed(event -> {
                int step = switch (event.getCode()) {
                    case UP, LEFT -> -1;
                    case DOWN, RIGHT -> 1;
                    default -> 0;
                };
                if (step == 0) return;
                event.consume();
                int index = options.indexOf(option);
                do {
                    index = Math.floorMod(index + step, options.size());
                } while (options.get(index).isDisabled());
                options.get(index).requestFocus();
            });
        }
        confirm = () -> {
            if (getScene() != null && getScene().getFocusOwner() instanceof Button selected
                    && options.contains(selected)) selected.fire();
            else again.fire();
        };
        feedbackNext = confirm;
        again.requestFocus();
    }

    /** A run ended with Escape stays WASTED until the player continues. */
    public void showExit(String details, Runnable modes, Runnable mainMenu) {
        clearScreen();
        exitAction = modes;
        Button choose = button("Choose Mode", "secondary");
        Button menu = button("Main Menu", "secondary");
        choose.setOnAction(e -> modes.run());
        menu.setOnAction(e -> mainMenu.run());
        HBox actions = new HBox(12, choose, menu);
        for (Button action : new Button[]{choose, menu}) {
            action.setPrefWidth(0);
            HBox.setHgrow(action, Priority.ALWAYS);
            action.setOnMouseEntered(e -> action.requestFocus());
            action.focusedProperty().addListener((obs, old, focused) ->
                    action.setStyle(focused ? "-fx-background-color: #51416e;" : ""));
        }
        actions.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.RIGHT) {
                event.consume();
                (event.getTarget() == choose ? menu : choose).requestFocus();
            }
        });
        confirm = () -> {
            if (getScene().getFocusOwner() == menu) menu.fire();
            else choose.fire();
        };
        feedbackNext = confirm;
        getChildren().addAll(label("WASTED", "heading"), label(details, "body"), actions);
        choose.requestFocus();
    }

    /** Keep the payout clock frozen while the quit confirmation is open. */
    public void pauseTimers() {
        if (timer.getStatus() == javafx.animation.Animation.Status.RUNNING) {
            pausedNanos = System.nanoTime();
            timer.pause();
        }
    }

    public void resumeTimers() {
        if (timer.getStatus() == javafx.animation.Animation.Status.PAUSED) {
            startNanos += System.nanoTime() - pausedNanos;
            timer.play();
        }
    }

    // Read the actual elapsed time so a slow JavaFX pulse doesn't extend a question.
    private double elapsedSeconds() {
        return (System.nanoTime() - startNanos) / 1_000_000_000.0;
    }

    private void startTimer(int seconds, Runnable expired) {
        waiting = true;
        timeBar.setProgress(1);
        clock.setText(seconds + " s");
        timer.getKeyFrames().setAll(new KeyFrame(Duration.millis(50), e -> {
            double elapsed = elapsedSeconds();
            double left = Math.max(0, seconds - elapsed);
            clock.setText((int) Math.ceil(left) + " s");
            timeBar.setProgress(left / seconds);
            if (left == 0) {
                finish(expired);
            } else if (onTick != null) {
                onTick.accept(elapsed);
            }
        }));
        startNanos = System.nanoTime();
        timer.playFromStart();
    }

    public void stopTimer() {
        waiting = false;
        onTick = null;
        timer.stop();
    }

    private void finish(Runnable action) {
        if (waiting) {
            stopTimer();
            action.run();
        }
    }
}
