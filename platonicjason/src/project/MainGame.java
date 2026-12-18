package project;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class MainGame extends Application{
	
	private StackPane backGround;
	private VBox mainMenu;
	private VBox gameOptions;
	private VBox aboutScreen;
	private MediaPlayer mediaPlayer;
	private ImageView imgView1;
	private ImageView imgView2;
    private GameWindow windowControls;
	
	@Override
	public void start(Stage primaryStage) {
		music();
		Image img = new Image(getClass().getResourceAsStream("/1647573-2662469178.png"));
		BackgroundImage bgImage = new BackgroundImage(
	            img,
	            BackgroundRepeat.NO_REPEAT,
	            BackgroundRepeat.NO_REPEAT,
	            BackgroundPosition.CENTER,
	            new BackgroundSize(100, 100, true, true, false, true)
	    );
		
		Image jasonmandy = new Image(getClass().getResourceAsStream("/jasonnmandy.png"));
		imgView1 = new ImageView();
		imgView1.setImage(jasonmandy);
		imgView1.setFitHeight(500);
		imgView1.setFitWidth(500);
		imgView1.setPreserveRatio(true);
		
		Text gameTitle = new Text("GTA VI: THE BALLAD OF PLATONIC JASON\nA ST. THOMAS SUSTAINABILITY PROJECT");
		gameTitle.setFill(Color.CYAN);
		gameTitle.setStroke(Color.BLACK);
		gameTitle.setFont(Font.font(50));
		
		Button start = new Button("Start Game");
		start.setFont(Font.font(50));
		start.setOnAction(this :: startGame);
		
		Button leaderboard = new Button("Leaderboard");
		leaderboard.setFont(Font.font(50));
		leaderboard.setOnAction(e -> {
            windowControls.setEscapeAction(this::showMainMenu);
            new LeaderboardScreen(backGround, new Leaderboard()).show(this::showMainMenu);
        });
		
		Button about = new Button("About Sustainability");
		about.setFont(Font.font(50));
		about.setOnAction(this :: sustainScreen);
		
		Button quit = new Button("Quit Game");
		quit.setFont(Font.font(50));
		quit.setOnAction(e -> windowControls.showQuit());
		
		mainMenu = new VBox(20, gameTitle, start, leaderboard, about, quit);
		mainMenu.setAlignment(Pos.CENTER);
		
		backGround = new StackPane(mainMenu, imgView1);
		StackPane.setAlignment(imgView1, Pos.BOTTOM_RIGHT);
		backGround.setBackground(new Background(bgImage));
		
		StackPane windowRoot = new StackPane(backGround);
        Scene scene = new Scene(windowRoot, 1000, 850);
        windowControls = new GameWindow(primaryStage, scene, windowRoot, backGround);
		primaryStage.setTitle("Platonic Jason");
        primaryStage.setScene(scene);
        primaryStage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
        primaryStage.setFullScreen(false);
        primaryStage.show();
	}
	
	private void showMainMenu() {
        windowControls.setEscapeAction(windowControls::showQuit);
        windowControls.setRunControls(() -> {}, () -> {}, () -> {});
	    backGround.getChildren().setAll(mainMenu, imgView1);
	}
	
	public void startGame (ActionEvent event) {
        windowControls.setEscapeAction(this::showMainMenu);
        windowControls.setRunControls(() -> {}, () -> {}, () -> {});
		Image jacket = new Image(getClass().getResourceAsStream("/jacket.png"));
		imgView2 = new ImageView();
		imgView2.setImage(jacket);
		imgView2.setFitHeight(500);
		imgView2.setFitWidth(500);
		imgView2.setPreserveRatio(true);
		
		Text select = new Text("CHOOSE YOUR MODE");
        select.setFill(Color.CYAN);
        select.setFont(Font.font(50));

        Button single = new Button("Single Player Rampage Mode");
        single.setFont(Font.font(30));
        single.setOnAction(e -> {
            RampageView view = new RampageView();
            view.getStylesheets().add(getClass().getResource("rampage.css").toExternalForm());
            backGround.getChildren().setAll(view);
            windowControls.setRunControls(view::pauseTimers, view::resumeTimers, view::stopTimer);
            windowControls.setEscapeAction(view::handleEscape);
            new RampageScreen(view, this::showMainMenu, () -> startGame(null)).start();
        });
        Button time = new Button("Time-Based Heist Mode");
        time.setFont(Font.font(30));
        // Timed Heist mode (Myles): HeistScreen swaps its own screens into backGround.
        time.setOnAction(e -> {
            HeistScreen heist = new HeistScreen(backGround, this::showMainMenu, () -> startGame(null));
            windowControls.setRunControls(heist::pauseTimers, heist::resumeTimers, heist::stopTimers);
            windowControls.setEscapeAction(heist::handleEscape);
            heist.showSetup();
        });
        Button back = new Button("Back");
        back.setFont(Font.font(30));
        back.setOnAction(e -> showMainMenu());

        gameOptions = new VBox(10, select, single, time, back);
        gameOptions.setAlignment(Pos.CENTER);

        backGround.getChildren().setAll(gameOptions, imgView2);
        StackPane.setAlignment(imgView2, Pos.BOTTOM_LEFT);
    }
	
	public void sustainScreen (ActionEvent event) {
        windowControls.setEscapeAction(this::showMainMenu);
		Text text1 = new Text("The Student Sustainability Leadership Program (SSLP),"
		+ "part of the University of St. Thomas Office of Sustainability Initiatives (OSI),\n"
		+ "increases sustainability knowledge and engagement through peer education,"
		+ "campus activities, events, and interactive games.");
		text1.setFont(Font.font(20));
		Text text2 = new Text("The Office of Sustainability Initiatives (OSI) collaborates with campus and community partners to create a culture of sustainability\n"
		+ "on campus that prepares students to be sustainability leaders and collaborators during their university years and beyond.\n"
		+ "We envision sustainability as fostering interconnected human and environmental well-being now and for future generations.\n"
		+ "Each individual and every field of study has something unique and important to offer to this effort. Through interdisciplinary\n"
		+ "education and engagement initiatives, OSI creates multiple pathways for students, faculty, and staff to engage with sustainability\n"
		+ "to enrich learning, teaching, research, and daily life on campus and in the community.\r\n"
		+ "OSI also leads the University’s comprehensive sustainability reporting, convenes the University’s Sustainability Council,\n"
		+ "and collaborates with units across campus to achieve university-wide goals for sustainability at St. Thomas.");
		text2.setFont(Font.font(20));
		Button back = new Button("Back");
        back.setFont(Font.font(30));
        back.setOnAction(e -> showMainMenu());
        
        aboutScreen = new VBox(10, text1, text2, back);
        aboutScreen.setAlignment(Pos.CENTER);
        
        backGround.getChildren().setAll(aboutScreen);
	}

	public void music() {
		Media h = new Media(getClass().getResource("/Daisuke.mp3").toExternalForm());
		mediaPlayer = new MediaPlayer(h);
		mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
		mediaPlayer.setVolume(0.5);
		mediaPlayer.play();
	}
	
    @Override
    public void stop() {
        if (windowControls != null) windowControls.stopRun();
        if (mediaPlayer != null) mediaPlayer.dispose();
    }

    public static void main(String[] args) {
    	launch(args);
    }
} 