package project;

import java.util.ArrayList;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.io.IOException;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 * Timed Heist screens: Myles Pacyga
 */

/**
 * JavaFX screens for Timed Heist: setup (name + hacker), play and results.
 *
 * The game rules live in HeistGame. This class only shows the game and passes
 * clicks and timer ticks to it. Aaron can restyle this or move the play screen
 * into the shared question screen later.
 */
public class HeistScreen {
    /** How long right/wrong feedback stays up before the next question. The clock keeps running. */
    private static final Duration FEEDBACK_TIME = Duration.seconds(1.2);
    /** The timer turns red at this many seconds left. */
    private static final int WARNING_SECONDS = 10;

    private static final String PANEL_STYLE =
            "-fx-background-color: rgba(10, 20, 30, 0.82); -fx-background-radius: 18;";
    private static final String BUTTON_STYLE =
            "-fx-background-color: #1f7a4d; -fx-text-fill: white; -fx-background-radius: 10;";
    private static final String CORRECT_STYLE =
            "-fx-background-color: #2e9e5b; -fx-text-fill: white; -fx-background-radius: 10; -fx-opacity: 1;";
    private static final String WRONG_STYLE =
            "-fx-background-color: #b23a3a; -fx-text-fill: white; -fx-background-radius: 10; -fx-opacity: 1;";

    private final StackPane root;
    private final Runnable backToMenu;
    private final Leaderboard scores = new Leaderboard();
    private final LeaderboardScreen leaderboardScreen;
    private final Runnable backToModes;
    private Runnable escapeAction;

    private HeistGame game;
    private Timeline countdown;
    private PauseTransition feedbackPause;
    private Runnable continueFeedback;

    // Remembered so "Play Again" can restart with the same player and hacker.
    private String lastName = "";
    private DifficultyLevel lastDifficulty = DifficultyLevel.MEDIUM;

    // Play screen controls that change during the game.
    private Label timerLabel;
    private Label lootLabel;
    private Label progressLabel;
    private Label targetLabel;
    private Label questionLabel;
    private Label feedbackLabel;
    private VBox answerBox;
    private final ArrayList<Button> answerButtons = new ArrayList<>();

    /**
     * @param root       the StackPane the main window shows; screens are swapped inside it
     * @param backToMenu what to run when the player returns to the main menu
     */
    public HeistScreen(StackPane root, Runnable backToMenu) {
        this(root, backToMenu, backToMenu);
    }

    public HeistScreen(StackPane root, Runnable backToMenu, Runnable backToModes) {
        this.root = root;
        this.backToMenu = backToMenu;
        leaderboardScreen = new LeaderboardScreen(root, scores);
        this.backToModes = backToModes;
    }

    // =====================================================================
    // Setup screen: player name and hacker (difficulty)
    // =====================================================================

    public void showSetup() {
        escapeAction = backToModes;
        stopTimers();

        Label title = heading("TIMED HEIST", 46);
        Label intro = text("Answer as many sustainability questions as you can before the clock hits zero. "
                + "Correct answers add loot; wrong answers leave it behind. Your hacker sets the "
                + "difficulty: a better hacker gets you more time but takes a bigger cut.", 18);

        TextField nameField = new TextField(lastName);
        nameField.setPromptText("Enter your name");
        nameField.setFont(Font.font(20));
        nameField.setMaxWidth(420);

        Label hackerPrompt = text("Choose your hacker:", 20);
        ToggleGroup hackerGroup = new ToggleGroup();
        VBox hackerChoices = new VBox(8);
        for (DifficultyLevel level : DifficultyLevel.values()) {
            RadioButton choice = new RadioButton(HeistGame.hackerNameFor(level) + " hacker  ("
                    + level.getDisplayName() + ")  -  " + HeistGame.timeLimitFor(level)
                    + " seconds, takes " + HeistGame.cutPercentFor(level) + "% of the loot");
            choice.setUserData(level);
            choice.setToggleGroup(hackerGroup);
            choice.setFont(Font.font(18));
            choice.setStyle("-fx-text-fill: white;");
            if (level == lastDifficulty) {
                choice.setSelected(true);
            }
            hackerChoices.getChildren().add(choice);
        }
        hackerChoices.setAlignment(Pos.CENTER_LEFT);
        hackerChoices.setMaxWidth(Region.USE_PREF_SIZE);

        Label error = text("", 18);
        error.setStyle("-fx-text-fill: #ff8080;");

        Button start = button("Start Heist");
        start.setDefaultButton(true);
        start.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                error.setText("Please enter your name.");
                nameField.requestFocus();
                return;
            }
            if (hackerGroup.getSelectedToggle() == null) {
                error.setText("Please choose a hacker.");
                return;
            }
            DifficultyLevel level = (DifficultyLevel) hackerGroup.getSelectedToggle().getUserData();
            try {
                startGame(name, level);
            } catch (IllegalArgumentException ex) {
                // For example, the question bank is empty.
                error.setText(ex.getMessage());
            }
        });

        Button back = button("Back");
        back.setOnAction(e -> leaveToMenu());

        HBox buttons = new HBox(16, start, back);
        buttons.setAlignment(Pos.CENTER);

        show(panel(title, intro, nameField, hackerPrompt, hackerChoices, error, buttons));
        nameField.requestFocus();
    }

    // =====================================================================
    // Play screen
    // =====================================================================

    private void startGame(String name, DifficultyLevel difficulty) {
        stopTimers();
        game = new HeistGame(name, difficulty, QuestionBank.loadQuestions("Questions.txt"));
        escapeAction = this::endRun;
        lastName = name;
        lastDifficulty = difficulty;

        buildPlayScreen();
        showQuestion();

        // A Timeline runs on the JavaFX thread, so it can update labels safely.
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> onTick()));
        countdown.setCycleCount(Animation.INDEFINITE);
        countdown.play();
    }

    private void buildPlayScreen() {
        timerLabel = heading("", 34);
        lootLabel = heading("", 28);
        progressLabel = text("", 18);
        Label difficultyLabel = text("Difficulty: " + game.getDifficulty().getDisplayName()
                + "  (" + game.getHackerName() + " hacker, " + game.getCutPercent() + "% cut)", 18);
        Label playerLabel = text("Player: " + game.getPlayerName(), 18);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox statusBar = new HBox(24, new VBox(4, timerLabel, progressLabel), spacer,
                new VBox(4, lootLabel, difficultyLabel, playerLabel));
        statusBar.setAlignment(Pos.CENTER_LEFT);

        targetLabel = heading("", 22);
        targetLabel.setStyle("-fx-text-fill: gold;");

        questionLabel = text("", 26);
        questionLabel.setMinHeight(Region.USE_PREF_SIZE);

        answerBox = new VBox(12);
        answerBox.setAlignment(Pos.CENTER);

        feedbackLabel = text("", 20);
        feedbackLabel.setMinHeight(Region.USE_PREF_SIZE);

        Button quit = button("Quit to Menu");
        quit.setFont(Font.font(16));
        quit.setOnAction(e -> leaveToMenu());

        VBox content = panel(statusBar, targetLabel, questionLabel, answerBox, feedbackLabel, quit);
        // Use the same buttons and scoring for mouse and keyboard answers.
        content.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (continueFeedback == null && !game.isOver()) {
                for (Button choice : answerButtons) {
                    if (event.getCode() == choice.getUserData()
                            || (event.getCode() == KeyCode.ENTER && event.getTarget() == choice)) {
                        event.consume();
                        choice.fire();
                        return;
                    }
                }
            }
        });
        content.setMaxWidth(1000);
        show(content);
    }

    /** Shows the current question. QuestionType decides 4 lettered buttons or True/False. */
    private void showQuestion() {
        continueFeedback = null;
        Question question = game.getCurrentQuestion();
        if (question == null) {
            return;
        }
        questionLabel.setText(question.getText());
        feedbackLabel.setText("");

        if (game.isSpecialTarget()) {
            targetLabel.setText("SPECIAL TARGET: +$" + HeistGame.SPECIAL_TARGET_BONUS + " if you get it right!");
        } else {
            targetLabel.setText("");
        }

        answerButtons.clear();
        answerBox.getChildren().clear();
        ArrayList<String> options = question.getOptions();
        for (int i = 0; i < options.size(); i++) {
            String label;
            switch (question.getType()) {
                case MULTIPLE_CHOICE:
                    label = (char) ('A' + i) + ".  " + options.get(i);
                    break;
                case TRUE_FALSE:
                default:
                    label = (options.get(i).trim().equalsIgnoreCase("True") ? "T.  " : "F.  ") + options.get(i);
                    break;
            }
            Button choice = button(label);
            choice.setUserData(KeyCode.valueOf(label.substring(0, 1)));
            choice.setMaxWidth(800);
            choice.setWrapText(true);
            final int index = i;
            choice.setOnAction(e -> onAnswer(index));
            answerButtons.add(choice);
            answerBox.getChildren().add(choice);
        }
        updateStatus();
    }

    private void onAnswer(int selectedIndex) {
        if (game == null || game.isOver()) {
            return;
        }
        int value = game.getCurrentLootValue();
        Answer answer = game.submitAnswer(selectedIndex);

        // Lock the buttons so a second click cannot answer the next question.
        for (Button b : answerButtons) {
            b.setDisable(true);
        }
        answerButtons.get(answer.getQuestion().getCorrectIndex()).setStyle(CORRECT_STYLE);

        String message;
        if (answer.isCorrect()) {
            message = "Correct!  +$" + value;
            feedbackLabel.setStyle("-fx-text-fill: #7dff9b;");
        } else {
            answerButtons.get(selectedIndex).setStyle(WRONG_STYLE);
            message = "Wrong - that loot was left behind. Answer: "
                    + answer.getQuestion().getCorrectAnswerText();
            feedbackLabel.setStyle("-fx-text-fill: #ff8080;");
        }
        if (answer.getQuestion().hasExplanation()) {
            message += "\n" + answer.getQuestion().getExplanation();
        }
        feedbackLabel.setText(message + "\nPress Enter or Space to continue.");
        updateStatus();

        if (game.isOver()) {
            // Vault cleared: stop the clock, let the feedback show, then go to results.
            countdown.stop();
        }
        feedbackPause = new PauseTransition(FEEDBACK_TIME);
        continueFeedback = () -> {
            feedbackPause.stop();
            continueFeedback = null;
            if (game.isOver()) {
                showResults();
            } else {
                showQuestion();
            }
        };
        feedbackPause.setOnFinished(e -> continueFeedback.run());
        feedbackPause.play();
    }

    /** Runs once per second while the heist is going. */
    private void onTick() {
        game.tick();
        updateStatus();
        if (game.isOver()) {
            showResults();
        }
    }

    private void updateStatus() {
        int seconds = game.getSecondsLeft();
        timerLabel.setText(String.format("Time: %d:%02d", seconds / 60, seconds % 60));
        if (seconds <= WARNING_SECONDS) {
            timerLabel.setStyle("-fx-text-fill: #ff6b6b;");
        } else {
            timerLabel.setStyle("-fx-text-fill: white;");
        }
        lootLabel.setText("Loot: $" + game.getLoot());

        int shown = Math.min(game.getQuestionNumber(), game.getTotalQuestions());
        progressLabel.setText("Question " + shown + " of " + game.getTotalQuestions()
                + "   |   Correct: " + game.getCorrectCount());
    }

    // =====================================================================
    // Results screen
    // =====================================================================

    private void showResults() {
        escapeAction = backToModes;
        stopTimers();

        String headline = game.isVaultCleared() ? "VAULT CLEARED!"
                : game.getSecondsLeft() > 0 ? "YOU ESCAPED!" : "TIME'S UP - YOU ESCAPED!";
        Label title = heading(headline, 44);

        GridPane table = new GridPane();
        table.setHgap(40);
        table.setVgap(8);
        table.setAlignment(Pos.CENTER);
        int row = 0;
        addRow(table, row++, "Player", game.getPlayerName());
        addRow(table, row++, "Mode", game.getModeName());
        addRow(table, row++, "Difficulty", game.getDifficulty().getDisplayName()
                + " (" + game.getHackerName() + " hacker)");
        addRow(table, row++, "Correct answers", game.getCorrectCount() + " / " + game.getAnsweredCount());
        addRow(table, row++, "Special targets secured", String.valueOf(game.getSpecialTargetsSecured()));
        if (game.earnedVaultBonus()) {
            addRow(table, row++, "Vault cleared bonus", "$" + HeistGame.VAULT_CLEARED_BONUS);
        } else if (game.isVaultCleared()) {
            addRow(table, row++, "Vault cleared bonus", "$0 (needs " + HeistGame.VAULT_BONUS_MIN_PERCENT + "% correct)");
        }
        addRow(table, row++, "Loot collected", "$" + game.getLoot());
        addRow(table, row++, "Hacker's cut (" + game.getCutPercent() + "%)", "-$" + game.getHackerCut());

        Label finalScore = heading("CASH YOU KEEP: $" + game.getFinalScore(), 34);
        finalScore.setStyle("-fx-text-fill: #7dff9b;");

        try {
            scores.addResult(game);
        } catch (IOException ex) {
            System.err.println("Could not save score: " + ex.getMessage());
        }

        Button playAgain = button("Play Again");
        playAgain.setOnAction(e -> startGame(lastName, lastDifficulty));
        Button changeHacker = button("Change Hacker");
        changeHacker.setOnAction(e -> showSetup());
        Button leaderboard = button("View Leaderboard");
        Button menu = button("Main Menu");
        menu.setOnAction(e -> leaveToMenu());

        HBox buttons = new HBox(14, playAgain, changeHacker, leaderboard, menu);
        buttons.setAlignment(Pos.CENTER);

        VBox results = panel(title, table, finalScore, buttons);
        // Both early exits and cleared vaults use the same results controls.
        var options = java.util.List.of(playAgain, changeHacker, leaderboard, menu);
        for (Button option : options) {
            option.setOnMouseMoved(e -> option.requestFocus());
            option.focusedProperty().addListener((obs, old, focused) ->
                    option.setStyle(focused ? BUTTON_STYLE + "-fx-background-color: #289664;"
                            + "-fx-effect: dropshadow(gaussian, #70c9ff, 12, 0.8, 0, 0);" : BUTTON_STYLE));
        }
        results.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            int index = Math.max(0, options.indexOf(results.getScene().getFocusOwner()));
            switch (event.getCode()) {
                case LEFT, UP -> index = Math.floorMod(index - 1, options.size());
                case RIGHT, DOWN -> index = (index + 1) % options.size();
                case ENTER, SPACE -> {
                    event.consume();
                    options.get(index).fire();
                    return;
                }
                default -> { return; }
            }
            event.consume();
            options.get(index).requestFocus();
        });
        leaderboard.setOnAction(e -> {
            escapeAction = backToMenu;
            leaderboardScreen.show(() -> {
                escapeAction = backToModes;
                root.getChildren().setAll(results);
                leaderboard.requestFocus();
            });
        });
        show(results);
        playAgain.requestFocus();
    }

    private void addRow(GridPane table, int row, String name, String value) {
        Label left = text(name, 20);
        Label right = heading(value, 20);
        table.add(left, 0, row);
        table.add(right, 1, row);
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Stop every timer so an old game can never tick or advance after leaving the screen. */
    public void stopTimers() {
        continueFeedback = null;
        if (countdown != null) {
            countdown.stop();
        }
        if (feedbackPause != null) {
            feedbackPause.stop();
        }
    }

    public void handleEscape() {
        if (escapeAction != null) escapeAction.run();
    }

    private void endRun() {
        game.endRun();
        showResults();
    }

    /** Pause both clocks without losing the current question or feedback. */
    public void pauseTimers() {
        if (countdown != null) countdown.pause();
        if (feedbackPause != null) feedbackPause.pause();
    }

    public void resumeTimers() {
        if (countdown != null && countdown.getStatus() == Animation.Status.PAUSED) countdown.play();
        if (feedbackPause != null && feedbackPause.getStatus() == Animation.Status.PAUSED) feedbackPause.play();
    }

    private void leaveToMenu() {
        stopTimers();
        backToMenu.run();
    }

    private void show(VBox content) {
        StackPane.setAlignment(content, Pos.CENTER);
        // Shortcuts belong to the current panel, so no old handler survives navigation.
        content.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!event.isConsumed() && (event.getCode() == KeyCode.SPACE || event.getCode() == KeyCode.ENTER)
                    && continueFeedback != null) {
                event.consume();
                continueFeedback.run();
            }
        });
        content.sceneProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                stopTimers();
            }
        });
        root.getChildren().setAll(content);
        content.setFocusTraversable(true);
        content.requestFocus();
    }

    private VBox panel(javafx.scene.Node... children) {
        VBox box = new VBox(18, children);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30, 40, 30, 40));
        box.setStyle(PANEL_STYLE);
        box.setMaxWidth(1000);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        return box;
    }

    private Label heading(String value, double size) {
        Label label = new Label(value);
        label.setFont(Font.font("System", FontWeight.BOLD, size));
        label.setStyle("-fx-text-fill: white;");
        label.setWrapText(true);
        return label;
    }

    private Label text(String value, double size) {
        Label label = new Label(value);
        label.setFont(Font.font(size));
        label.setStyle("-fx-text-fill: white;");
        label.setWrapText(true);
        return label;
    }

    private Button button(String value) {
        Button b = new Button(value);
        b.setFont(Font.font(22));
        b.setStyle(BUTTON_STYLE);
        return b;
    }
}
