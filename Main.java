package pkgpacman;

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

public class Main extends Application {

    private Stage primaryStage;
    
    // Store the selected level filename (Default to Easy)
    private String currentLevel = "level1.txt"; 

    @Override
    public void start(Stage primaryStage) {
        // 1. NEW: Load Sounds immediately when the app starts
        
        
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Pac-Man JavaFX");
        primaryStage.setResizable(false);
        
        showMainMenu();
        
        primaryStage.show();
    }

    /**
     * SCREEN 1: Main Menu
     */
    private void showMainMenu() {
        // Pass a callback to StartMenu: When a level is clicked, update currentLevel and start
        StartMenu menu = new StartMenu(primaryStage, (selectedLevel) -> {
            this.currentLevel = selectedLevel; 
            startNewGame();                    
        });
        
        primaryStage.setScene(menu.createScene());
    }

    /**
     * SCREEN 2: The Game Loop
     */
    private void startNewGame() {
        // 1. Initialize Model using the SELECTED LEVEL
        Maze maze = new Maze(currentLevel);
        
        // Spawn Hero at (1, 1) - Ensure map has a safe spot here!
        Hero hero = new Hero(1, 1, maze);
        
        // 2. Initialize Ghosts (Dynamic Spawning Logic)
        List<int[]> spawns = maze.getGhostSpawns();
        List<Ghost> ghostList = new ArrayList<>();
        
        if (spawns != null && !spawns.isEmpty()) {
            // Option A: Use '3's from the file
            for (int[] point : spawns) {
                ghostList.add(new Ghost(point[0], point[1], maze));
            }
        } else {
            // Option B: Fallback (Center of Map) if no '3's exist
            int cx = maze.getWidth() / 2;
            int cy = maze.getHeight() / 2;
            ghostList.add(new Ghost(cx, cy, maze));
            ghostList.add(new Ghost(cx - 1, cy, maze));
            ghostList.add(new Ghost(cx + 1, cy, maze));
        }
        
        // Convert List to Array
        Ghost[] ghosts = ghostList.toArray(new Ghost[0]);

        // 3. Initialize View
        GameView gameView = new GameView(maze, hero, ghosts);
        
        // Connect Main to View so we can handle Game Over / Win
        gameView.setMainApp(this);
        
        Scene gameScene = gameView.createScene();
        primaryStage.setScene(gameScene);
        
        // Ensure keyboard focus
        gameScene.getRoot().requestFocus();
        
        gameView.startGame();
    }

    /**
     * SCREEN 3: Game Over
     */
    public void showGameOver(int finalScore) {
        // 1. SAVE ALL SCORES
        LeaderboardManager.addScore(finalScore); // Update Top 5 Leaderboard
        LastScoreManager.saveScore(finalScore);  // Update "Last Score" display
        HighScoreManager.saveScore(finalScore);  // Update High Score (Redundant safety)

        Platform.runLater(() -> {
            Label gameOverLabel = new Label("GAME OVER");
            gameOverLabel.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: red;");
            
            Label scoreLabel = new Label("Final Score: " + finalScore);
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");

            // Buttons
            Button retryButton = new Button("Retry Level");
            styleButton(retryButton);
            retryButton.setOnAction(e -> startNewGame()); // Restarts currentLevel

            Button menuButton = new Button("Main Menu");
            styleButton(menuButton);
            menuButton.setOnAction(e -> showMainMenu());

            VBox layout = new VBox(20);
            layout.setAlignment(Pos.CENTER);
            layout.setStyle("-fx-background-color: black;");
            layout.getChildren().addAll(gameOverLabel, scoreLabel, retryButton, menuButton);

            Scene gameOverScene = new Scene(layout, 500, 500);
            primaryStage.setScene(gameOverScene);
        });
    }
    
    /**
     * SCREEN 4: Game Won
     */
    public void showGameWon(int finalScore) {
        // 1. SAVE ALL SCORES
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