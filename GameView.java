/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GameView {

    private static final int TILE_SIZE = 32;
    private Maze maze;
    private Hero hero;
    private Ghost[] ghosts;
    private GameController controller;
    private Renderer renderer;
    private Canvas canvas;
    private Label scoreLabel;
    private Label livesLabel;
    private AnimationTimer gameLoop;
    private boolean isGameOver = false;
    private Main mainApp;

    public GameView(Maze maze, Hero hero, Ghost[] ghosts) {
        this.maze = maze;
        this.hero = hero;
        this.ghosts = ghosts;
    }
    
    public void setMainApp(Main main) {
    this.mainApp = main;
}

    public Scene createScene() {
        int widthPx = maze.getWidth() * TILE_SIZE;
        int heightPx = maze.getHeight() * TILE_SIZE;

        canvas = new Canvas(widthPx, heightPx);
        renderer = new Renderer(canvas, maze, hero, ghosts);
        controller = new GameController(maze, hero, ghosts);

        scoreLabel = new Label("Score: 0");
        scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: yellow; -fx-font-family: 'Arial';");

        livesLabel = new Label("Lives: " + hero.getLives());
        livesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: red; -fx-font-family: 'Arial';");

        StackPane topBar = new StackPane();
        topBar.getChildren().addAll(scoreLabel, livesLabel);
        StackPane.setAlignment(scoreLabel, Pos.CENTER_LEFT);
        StackPane.setAlignment(livesLabel, Pos.CENTER_RIGHT);
        topBar.setStyle("-fx-background-color: #202020; -fx-padding: 10px;");

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(canvas);
        root.setStyle("-fx-background-color: black;");

        Scene scene = new Scene(root, widthPx, heightPx + 50);
        initControls(scene);
        initGameLoop();

        return scene;
    }

    private void initControls(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if (isGameOver) return; 
            switch (e.getCode()) {
                case UP, W -> controller.setHeroDirection(Direction.UP);
                case DOWN, S -> controller.setHeroDirection(Direction.DOWN);
                case LEFT, A -> controller.setHeroDirection(Direction.LEFT);
                case RIGHT, D -> controller.setHeroDirection(Direction.RIGHT);
            }
        });
    }

   private void initGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isGameOver) return;
                
                controller.update();
                updateUI();
                renderer.render();
                
                checkGameOver(); // Checks for lives
                checkGameWon();  // ADD THIS
            }
        };
    }

    
    private void checkGameWon() {
        if (controller.isGameWon()) {
            isGameOver = true;
            stopGame();
            if (mainApp != null) {
                // PASS THE SCORE
                mainApp.showGameWon(hero.getScore());
            }
        }
    }

    public void startGame() { if (gameLoop != null) gameLoop.start(); }
    public void stopGame() { if (gameLoop != null) gameLoop.stop(); }

    private void updateUI() {
        scoreLabel.setText("Score: " + hero.getScore());
        livesLabel.setText("Lives: " + hero.getLives());
    }

    private void checkGameOver() {
        if (hero.getLives() <= 0) {
            isGameOver = true;
            stopGame();
            drawGameOver();
            if (mainApp != null) {
                // PASS THE SCORE
                mainApp.showGameOver(hero.getScore());
            }
        }
    }

    private void drawGameOver() {
        renderer.getGraphicsContext().setFill(Color.rgb(0, 0, 0, 0.7));
        renderer.getGraphicsContext().fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        renderer.getGraphicsContext().setFill(Color.RED);
        renderer.getGraphicsContext().setFont(Font.font("Arial", FontWeight.BOLD, 50));
        renderer.getGraphicsContext().fillText("GAME OVER", (canvas.getWidth() / 2) - 150, canvas.getHeight() / 2);
        // Inside GameView.java

    }
}
