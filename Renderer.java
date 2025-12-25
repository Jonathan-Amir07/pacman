package bgrab;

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
    
    private static final int TILE_SIZE = 32;

    // --- IMAGES ---
    // Hero
    private Image pacmanRight, pacmanLeft, pacmanUp, pacmanDown;
    // Ghosts
    private Image ghostNormal, ghostFrightened;
    // Collectibles (NEW)
    private Image pelletImage, powerUpImage;

    public Renderer(Canvas canvas, Maze maze, Hero hero, Ghost[] ghosts) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.maze = maze;
        this.hero = hero;
        this.ghosts = ghosts;
        
        try {
            // 1. Load Hero Images
            pacmanRight = new Image(getClass().getResourceAsStream("/right.png"));
            pacmanLeft  = new Image(getClass().getResourceAsStream("/left.png"));
            // Mapping UP/DOWN to the 'right' variations by default
            pacmanUp    = new Image(getClass().getResourceAsStream("/upright.png")); 
            pacmanDown  = new Image(getClass().getResourceAsStream("/downright.png"));
            
            // 2. Load Ghost Images
            ghostNormal = new Image(getClass().getResourceAsStream("/ghost.png"));
            ghostFrightened = new Image(getClass().getResourceAsStream("/ghostfrieghtened.png"));
            
            // 3. Load Collectible Images (NEW)
            //
            pelletImage = new Image(getClass().getResourceAsStream("/pellet.png"));
            
            //
            powerUpImage = new Image(getClass().getResourceAsStream("/powerup.png"));
            
        } catch (Exception e) {
            System.err.println("ERROR: Could not load images. Check exact filenames in 'src' folder!");
            e.printStackTrace();
        }
    }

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

    // ================= INTERNAL DRAWING METHODS =================

    private void drawMaze() {
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Tile tile = maze.getTile(x, y);
                
                // 1. Draw Walls
                if (tile.isWall()) {
                    gc.setFill(Color.BLUE);
                    gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    gc.setFill(Color.BLACK);
                    gc.fillRect(x * TILE_SIZE + 4, y * TILE_SIZE + 4, TILE_SIZE - 8, TILE_SIZE - 8);
                } 
                // 2. Draw Collectibles (Images)
                else if (tile.getCollectible() != null) {
                    
                    Image itemImage = pelletImage; // Default to normal pellet
                    double size = 35; // Default size for normal pellet
                    
                    // Check if it is a Power Pellet (Corn Dog)
                    if (tile.getCollectible() instanceof PowerPellet) {
                        itemImage = powerUpImage;
                        size = 28; // Make the corn dog larger
                    }

                    // Centering Logic
                    double offset = (TILE_SIZE - size) / 2;
                    
                    if (itemImage != null && !itemImage.isError()) {
                        gc.drawImage(
                            itemImage, 
                            (x * TILE_SIZE) + offset, 
                            (y * TILE_SIZE) + offset, 
                            size, size
                        );
                    } else {
                        // Fallback to simple circles if images fail
                        gc.setFill(Color.WHITE);
                        gc.fillOval((x * TILE_SIZE) + offset, (y * TILE_SIZE) + offset, size, size);
                    }
                }
            }
        }
    }

    private void drawHero() {
        if (hero.getLives() <= 0) return;
        if (!hero.isVisible()) return;
        
        double px = hero.getX() * TILE_SIZE; 
        double py = hero.getY() * TILE_SIZE;
        
        Image imageToDraw = pacmanRight; 

        switch (hero.getDirection()) {
            case UP:    imageToDraw = pacmanUp; break;
            case DOWN:  imageToDraw = pacmanDown; break;
            case LEFT:  imageToDraw = pacmanLeft; break;
            case RIGHT: imageToDraw = pacmanRight; break;
        }

        if (imageToDraw != null && !imageToDraw.isError()) {
            double scale = 3.2; 
            double drawSize = TILE_SIZE * scale;
            double offset = (drawSize - TILE_SIZE) / 2;
            
            gc.drawImage(imageToDraw, px - offset, py - offset, drawSize, drawSize);
        } else {
            gc.setFill(Color.YELLOW);
            gc.fillOval(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4);
        }
    }

    private void drawGhosts() {
        for (Ghost g : ghosts) {
            if (g.getState() == GhostState.RESPAWNING) continue;
            
            double px = g.getX() * TILE_SIZE;
            double py = g.getY() * TILE_SIZE;

            if (g.getState() == GhostState.EATEN) {
                // Eyes Only (Standard Drawing)
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1);
                gc.strokeOval(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4);
                gc.setFill(Color.WHITE);
                gc.fillOval(px + 8, py + 8, 6, 6);
                gc.fillOval(px + 18, py + 8, 6, 6);
                gc.setFill(Color.BLACK);
                gc.fillOval(px + 10, py + 10, 2, 2);
                gc.fillOval(px + 20, py + 10, 2, 2);
                continue;
            }

            Image ghostImage = ghostNormal; 
            if (g.getState() == GhostState.FRIGHTENED) {
                ghostImage = ghostFrightened;
            }

            if (ghostImage != null && !ghostImage.isError()) {
                double scale = 1.6;
                double drawSize = TILE_SIZE * scale;
                double offset = (drawSize - TILE_SIZE) / 2;
                gc.drawImage(ghostImage, px - offset, py - offset, drawSize, drawSize);
            } else {
                gc.setFill(g.getState() == GhostState.FRIGHTENED ? Color.BLUEVIOLET : Color.RED);
                gc.fillOval(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4);
            }
        }
    }
}