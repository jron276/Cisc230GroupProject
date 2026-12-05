package project;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainGame extends Application{
	public void start(Stage primaryStage) {
		
		Scene scene = new Scene(root, 800, 800);
		primaryStage.setTitle("Platonic Jason");
        primaryStage.setScene(scene);
        primaryStage.show();
	}
    public static void main(String[] args) {
    	launch(args);
    }
} 