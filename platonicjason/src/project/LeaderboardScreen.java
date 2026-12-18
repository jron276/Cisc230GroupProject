package project;
 
import java.io.IOException;
import java.util.List;
import javafx.geometry.Pos;
import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Text;
 
/** Shows the top ten scores. */
public class LeaderboardScreen {
    private final StackPane root;
    private final Leaderboard leaderboard;
 
    public LeaderboardScreen(StackPane root, Leaderboard leaderboard) {
        this.root = root;
        this.leaderboard = leaderboard;
    }
 
    /** @param onBack what to run when the player presses Back */
    public void show(Runnable onBack) {
        VBox panel = new VBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.getChildren().add(text("LEADERBOARD", 50, Color.CYAN));
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        panel.setStyle("-fx-background-color: rgba(12, 10, 30, 0.91); -fx-background-radius: 20; -fx-padding: 30;");
        HBox filters = new HBox(10);
        filters.setAlignment(Pos.CENTER);
        ToggleGroup group = new ToggleGroup();
        StackPane scores = new StackPane();
        for (String mode : List.of("All", "Rampage", "Heist")) {
            ToggleButton filter = new ToggleButton(mode);
            filter.setFont(Font.font(18));
            filter.setToggleGroup(group);
            filter.setOnAction(event -> {
                filter.setSelected(true);
                try {
                    List<Leaderboard.Entry> entries = leaderboard.top(10, mode);
                    scores.getChildren().setAll(entries.isEmpty()
                            ? text("No scores yet.", 22, Color.WHITE) : table(entries));
                } catch (IOException ex) {
                    scores.getChildren().setAll(text("Could not read the leaderboard file.", 22, Color.WHITE));
                }
            });
            filters.getChildren().add(filter);
            if (mode.equals("All")) filter.fire();
        }
        panel.getChildren().addAll(filters, scores);
        Button back = new Button("Back");
        back.setFont(Font.font(30));
        back.setOnAction(e -> onBack.run());
        panel.getChildren().add(back);
        var actions = new java.util.ArrayList<javafx.scene.Node>(filters.getChildren());
        actions.add(back);
        for (var action : actions) {
            action.setOnMouseMoved(e -> action.requestFocus());
            action.focusedProperty().addListener((obs, old, focused) ->
                    action.setStyle(focused ? "-fx-base: #70c9ff; -fx-text-fill: #101426;"
                            + " -fx-effect: dropshadow(gaussian, #70c9ff, 12, 0.7, 0, 0);" : ""));
        }

        // Catch arrows before JavaFX can move focus or change a toggle on its own.
        EventHandler<KeyEvent> navigate = event -> {
            if (root.isDisabled()) return;
            int index = Math.max(0, actions.indexOf(root.getScene().getFocusOwner()));
            switch (event.getCode()) {
                case LEFT, UP -> index = Math.floorMod(index - 1, actions.size());
                case RIGHT, DOWN -> index = (index + 1) % actions.size();
                case ENTER, SPACE -> {
                    event.consume();
                    ((ButtonBase) actions.get(index)).fire();
                    return;
                }
                default -> { return; }
            }
            event.consume();
            actions.get(index).requestFocus();
        };
        panel.sceneProperty().addListener((obs, previous, current) -> {
            if (previous != null) previous.removeEventFilter(KeyEvent.KEY_PRESSED, navigate);
            if (current != null) current.addEventFilter(KeyEvent.KEY_PRESSED, navigate);
        });

        // Same artwork and corner as the main menu.
        ImageView art = new ImageView(new Image(getClass().getResourceAsStream("/jasonnmandy.png")));
        art.setFitHeight(500);
        art.setFitWidth(500);
        art.setPreserveRatio(true);
 
        // The art goes first so it stays behind the scores and never blocks the Back button.
        root.getChildren().setAll(art, panel);
        StackPane.setAlignment(art, Pos.BOTTOM_RIGHT);
        actions.get(0).requestFocus();
    }
 
    private GridPane table(List<Leaderboard.Entry> entries) {
        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(8);
        grid.setAlignment(Pos.CENTER);
        String[] headers = {"Rank", "Player", "Mode", "Difficulty", "Correct", "Cash kept"};
        for (int i = 0; i < headers.length; i++) grid.add(text(headers[i], 20, Color.CYAN), i, 0);
        for (int i = 0; i < entries.size(); i++) {
            Leaderboard.Entry e = entries.get(i);
            Label name = new Label(e.name());
            name.setMaxWidth(170);
            name.setMinWidth(0);
            name.setTextFill(Color.WHITE);
            name.setFont(Font.font(20));
            grid.addRow(i + 1, text(String.valueOf(i + 1), 20, Color.WHITE), name,
                    text(e.mode(), 20, Color.WHITE), text(e.difficulty().getDisplayName(), 20, Color.WHITE),
                    text(e.correct() == null ? "—" : e.correct().toString(), 20, Color.WHITE),
                    text(String.format(java.util.Locale.US, "$%,d", e.score()), 20, Color.WHITE));
        }
        return grid;
    }
 
    private Text text(String value, double size, Color color) {
        Text text = new Text(value);
        text.setFont(Font.font(size));
        text.setFill(color);
        text.setStroke(Color.BLACK);
        text.setStrokeType(StrokeType.OUTSIDE);
        return text;
    }
}