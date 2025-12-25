/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
public class Hero extends Entity {

    private int moveCounter = 0;
    private static final int HERO_MOVE_DELAY = 8;
    private int lives;
    private boolean poweredUp;
    private ScoreManager scoreManager;

    private int powerUpDuration; // in frames or ticks
    private Direction desiredDirection; // stores user input

    private boolean visible = true;
    
    // -----------------------------
    // Constructor
    // -----------------------------
    public Hero(int x, int y, Maze maze) {
        super(x, y, maze); 
        this.lives = 3;
        this.poweredUp = false;
        this.scoreManager = new ScoreManager();
        this.powerUpDuration = 0;
        this.desiredDirection = null;
    }
    
    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    // -----------------------------
    // Abstract Method Implementation
    // -----------------------------
    @Override
    public void resetPosition() {
        this.x = startX;
        this.y = startY;
        this.direction = Direction.NONE;
        this.nextDirection = Direction.NONE;
    }

    // -----------------------------
    // Movement
    // -----------------------------
    public void setDesiredDirection(Direction direction) {
        this.desiredDirection = direction;
        setNextDirection(direction);
    }

    public Direction getDesiredDirection() {
        this.desiredDirection = direction;
    setNextDirection(direction);
        return desiredDirection;
    }
    
    public void moveTo(int x, int y) {
        setPosition(x, y);
    }

    // -----------------------------
    // Lives
    // -----------------------------
    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public void loseLife() {
        lives--;
        poweredUp = false;
        powerUpDuration = 0;
    }

    // -----------------------------
    // Power-up
    // -----------------------------
    public boolean isPoweredUp() {
        return poweredUp;
    }

    public void setPoweredUp(boolean poweredUp, int duration) {
        this.poweredUp = poweredUp;
        this.powerUpDuration = duration;
    }

    public void updatePowerUp() {
        if (poweredUp && powerUpDuration > 0) {
            powerUpDuration--;
        }
        if (powerUpDuration == 0) {
            poweredUp = false;
        }
    }
    
    // FIXED: Implemented actual logic instead of throwing exception
    public void activatePowerMode(int frightDuration) {
        this.poweredUp = true;
        this.powerUpDuration = frightDuration;
    }

    // -----------------------------
    // Scoring
    // -----------------------------
    public void collect(Collectible c) {
        if (c != null) {
            scoreManager.addCollectiblePoints(c);
        }
    }

    public void addScore(int points) {
        scoreManager.addScore(points);
    }

    public int getScore() {
        return scoreManager.getCurrentScore();
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    // -----------------------------
    // Update
    // -----------------------------
    public void update() {
        updatePowerUp();
        moveCounter++;
        if (moveCounter < HERO_MOVE_DELAY) {
            return; 
        }
        moveCounter = 0;
        super.update();
    }
}
