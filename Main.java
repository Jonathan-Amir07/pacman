package bgrab;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;
import java.util.ArrayList;
import static javafx.application.Application.launch;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Main extends Application {

    private Stage primaryStage;
    private String currentLevel = "level1.txt"; 

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Pac-Man JavaFX");
        
        // 1. ADD FULL SCREEN HERE
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("Press ESC to exit Full Screen");
        
        showMainMenu();
        primaryStage.show();
    }

    private void showMainMenu() {
        StartMenu menu = new StartMenu(primaryStage, (selectedLevel) -> {
            this.currentLevel = selectedLevel; 
            startNewGame();                    
        });
        
        primaryStage.setScene(menu.createScene());
        
        // 2. RE-APPLY FULL SCREEN (Changing scenes can reset it)
        primaryStage.setFullScreen(true); 
    }

    private void startNewGame() {
        Maze maze = new Maze(currentLevel);
        Hero hero = new Hero(1, 1, maze);
        
        List<int[]> spawns = maze.getGhostSpawns();
        List<Ghost> ghostList = new ArrayList<>();
        
        if (spawns != null && !spawns.isEmpty()) {
            for (int[] point : spawns) {
                ghostList.add(new Ghost(point[0], point[1], maze));
            }
        } else {
            int cx = maze.getWidth() / 2;
            int cy = maze.getHeight() / 2;
            ghostList.add(new Ghost(cx, cy, maze));
            ghostList.add(new Ghost(cx - 1, cy, maze));
            ghostList.add(new Ghost(cx + 1, cy, maze));
        }
        
        Ghost[] ghosts = ghostList.toArray(new Ghost[0]);

        GameView gameView = new GameView(maze, hero, ghosts);
        gameView.setMainApp(this);
        
        Scene gameScene = gameView.createScene();
        
        // Optional: Add ESC key to go back to menu from game
        gameScene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                showMainMenu();
            }
        });

        primaryStage.setScene(gameScene);
        
        // 3. RE-APPLY FULL SCREEN
        primaryStage.setFullScreen(true); 
        
        gameScene.getRoot().requestFocus();
        gameView.startGame();
    }

    public void showGameOver(int finalScore) {
        LeaderboardManager.addScore(finalScore);
        LastScoreManager.saveScore(finalScore);
        HighScoreManager.saveScore(finalScore);

        Platform.runLater(() -> {
            Label gameOverLabel = new Label("GAME OVER");
            gameOverLabel.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: red;");
            
            Label scoreLabel = new Label("Final Score: " + finalScore);
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");

            Button retryButton = new Button("Retry Level");
            styleButton(retryButton);
            retryButton.setOnAction(e -> startNewGame());

            Button menuButton = new Button("Main Menu");
            styleButton(menuButton);
            menuButton.setOnAction(e -> showMainMenu());

            VBox layout = new VBox(20);
            layout.setAlignment(Pos.CENTER);
            layout.setStyle("-fx-background-color: black;");
            layout.getChildren().addAll(gameOverLabel, scoreLabel, retryButton, menuButton);

            Scene gameOverScene = new Scene(layout, 500, 500);
            primaryStage.setScene(gameOverScene);
            
            // 4. RE-APPLY FULL SCREEN
            primaryStage.setFullScreen(true); 
        });
    }
    
    public void showGameWon(int finalScore) {
        LeaderboardManager.addScore(finalScore);
        LastScoreManager.saveScore(finalScore);
        HighScoreManager.saveScore(finalScore);

        Platform.runLater(() -> {
            Label winLabel = new Label("YOU WON!");
            winLabel.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: lightgreen;");

            Label scoreLabel = new Label("Final Score: " + finalScore);
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");

            Button menuButton = new Button("Main Menu");
            styleButton(menuButton);
            menuButton.setOnAction(e -> showMainMenu());

            VBox layout = new VBox(20);
            layout.setAlignment(Pos.CENTER);
            layout.setStyle("-fx-background-color: black;");
            layout.getChildren().addAll(winLabel, scoreLabel, menuButton);

            Scene winScene = new Scene(layout, 500, 500);
            primaryStage.setScene(winScene);
            
            // 5. RE-APPLY FULL SCREEN
            primaryStage.setFullScreen(true); 
        });
    }
    
    private void styleButton(Button btn) {
        btn.setStyle("-fx-background-color: darkblue; -fx-text-fill: white; -fx-font-size: 16px; -fx-border-color: white; -fx-border-width: 2px;");
        btn.setMinWidth(150);
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: blue; -fx-text-fill: white; -fx-font-size: 16px; -fx-border-color: yellow; -fx-border-width: 2px;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: darkblue; -fx-text-fill: white; -fx-font-size: 16px; -fx-border-color: white; -fx-border-width: 2px;"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}