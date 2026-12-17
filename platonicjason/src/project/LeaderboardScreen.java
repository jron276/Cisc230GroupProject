package project;
 
import java.io.IOException;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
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
        try {
            List<Leaderboard.Entry> entries = leaderboard.top(10);
            if (entries.isEmpty()) {
                panel.getChildren().add(text("No scores yet. Finish a heist to get on the board.", 30, Color.WHITE));
            } else {
                panel.getChildren().add(table(entries));
            }
        } catch (IOException ex) {
            panel.getChildren().add(text("Could not read the leaderboard file.", 30, Color.WHITE));
        }
 
        Button back = new Button("Back");
        back.setFont(Font.font(30));
        back.setOnAction(e -> onBack.run());
        panel.getChildren().add(back);
 
        // Same artwork and corner as the main menu.
        ImageView art = new ImageView(new Image(getClass().getResourceAsStream("/jasonnmandy.png")));
        art.setFitHeight(500);
        art.setFitWidth(500);
        art.setPreserveRatio(true);
 
        // The art goes first so it stays behind the scores and never blocks the Back button.
        root.getChildren().setAll(art, panel);
        StackPane.setAlignment(art, Pos.BOTTOM_RIGHT);
    }
 
    private GridPane table(List<Leaderboard.Entry> entries) {
        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(8);
        grid.setAlignment(Pos.CENTER);
        grid.addRow(0, text("Rank", 30, Color.CYAN), text("Player", 30, Color.CYAN),
                text("Difficulty", 30, Color.CYAN), text("Cash kept", 30, Color.CYAN));
 
        for (int i = 0; i < entries.size(); i++) {
            Leaderboard.Entry e = entries.get(i);
            grid.addRow(i + 1, text(String.valueOf(i + 1), 30, Color.WHITE),
                    text(e.name, 30, Color.WHITE),
                    text(e.difficulty.getDisplayName(), 30, Color.WHITE),
                    text("$" + e.score, 30, Color.WHITE));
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