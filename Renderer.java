/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

public class Renderer {

    private Canvas canvas;
    private GraphicsContext gc;
    private Maze maze;
    private Hero hero;
    private Ghost[] ghosts;
    private Image pacmanRight, pacmanLeft,pacmanupright,pacmanupleft,pacmandownright,pacmandownleft;
    private Image ghostRed, ghostScared, ghostEyes;

    private static final int TILE_SIZE = 32;
    
    // 1. DEFINE IMAGE VARIABLES
    private Image yassinRight, yassinLeft, yassinUp, yassinDown;
    private Image heartImage;

    public Renderer(Canvas canvas, Maze maze, Hero hero, Ghost[] ghosts) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.maze = maze;
        this.hero = hero;
        this.ghosts = ghosts;
        
        
    }
    

    // -----------------------------
    // Main Render Method
    // -----------------------------
    public void render() {
        clear();
        drawMaze();
        drawHero();
        drawGhosts();
    }

    public void clear() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    public GraphicsContext getGraphicsContext() {
        return gc;
    }

    // -----------------------------
    // Internal Drawing Helpers
    // -----------------------------
    private void drawMaze() {
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Tile tile = maze.getTile(x, y);
                
                // 1. Draw Wall
                if (tile.isWall()) {
                    gc.setFill(Color.BLUE);
                    gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    
                    // "Hollow" wall effect
                    gc.setFill(Color.BLACK);
                    gc.fillRect(x * TILE_SIZE + 4, y * TILE_SIZE + 4, TILE_SIZE - 8, TILE_SIZE - 8);
                } 
                
                // 2. Draw Collectibles (Pellets)
                else if (tile.getCollectible() != null) {
                    gc.setFill(Color.WHITE); // Default color for normal pellets
                    int dotSize = 6;         // Default size
                    
                    // --- CUSTOM POWER PELLET LOOK ---
                    if (tile.getCollectible() instanceof PowerPellet) {
                        dotSize = 20; // Make it significantly larger
                        
                        
                        // BLINKING EFFECT: Toggle colors every 200 milliseconds
                        long time = System.currentTimeMillis();
                        if ((time / 200) % 2 == 0) {
                            gc.setFill(Color.LIGHTPINK); 
                        } else {
                            gc.setFill(Color.RED); // Flash darker to create a pulsing effect
                        }
                    }
                    // --------------------------------

                    // Draw centered dot
                    gc.fillOval(
                        (x * TILE_SIZE) + (TILE_SIZE - dotSize) / 2, 
                        (y * TILE_SIZE) + (TILE_SIZE - dotSize) / 2, 
                        dotSize, dotSize
                    );
                }
            }
        }
    }

    private void drawHero() {
        if (hero.getLives() <= 0) return; // Don't draw if dead
        //checks visibilty
        if (!hero.isVisible()) return;
        
        gc.setFill(Color.YELLOW);
        
        // Convert grid coordinates to pixel coordinates
        int px = hero.getX() * TILE_SIZE; 
        int py = hero.getY() * TILE_SIZE;
        
        // Draw Pac-Man
        gc.fillOval(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4);
    }

    private void drawGhosts() {
        for (Ghost g : ghosts) {
            
            //If respawning, draw nothing and skip to next ghost
            if (g.getState() == GhostState.RESPAWNING) {
                continue;
            }
            
            Color ghostColor;

            // Determine Color based on State
            if (g.getState() == GhostState.FRIGHTENED) {
                ghostColor = Color.BLUEVIOLET;
            } else if (g.getState() == GhostState.EATEN) {
                ghostColor = Color.TRANSPARENT; // Only draw eyes
            } else {
                ghostColor = Color.RED; // Default Chase/Scatter color
            }

            int px = g.getX() * TILE_SIZE;
            int py = g.getY() * TILE_SIZE;

            // Draw Body (skip if EATEN/Transparent)
            if (g.getState() != GhostState.EATEN) {
                gc.setFill(ghostColor);
                gc.fillOval(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4);
            } else {
                // Optional: Outline for invisible ghost returning home
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1);
                gc.strokeOval(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4);
            }
            
            // Draw Eyes (White Sclera)
            gc.setFill(Color.WHITE);
            gc.fillOval(px + 8, py + 8, 6, 6);
            gc.fillOval(px + 18, py + 8, 6, 6);
            
            // Draw Pupils (Black)
            gc.setFill(Color.BLACK);
            // Basic logic: Pupils could move based on Direction, simplified here:
            gc.fillOval(px + 10, py + 10, 2, 2);
            gc.fillOval(px + 20, py + 10, 2, 2);
        }
    }
}