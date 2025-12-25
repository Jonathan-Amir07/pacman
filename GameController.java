package bgrab;

public class GameController {

    private Maze maze;
    private Hero hero;
    private Ghost[] ghosts;
    private long respawnTime = 0;
    
    // 1. ADD SOUND MANAGER
    private SoundManager soundManager;

    public GameController(Maze maze, Hero hero, Ghost[] ghosts) {
        this.maze = maze;
        this.hero = hero;
        this.ghosts = ghosts;
        
        // 2. INITIALIZE SOUND MANAGER
        this.soundManager = new SoundManager();
        // Optional: Start background music immediately
        this.soundManager.playIntro();
    }
    
    public SoundManager getSoundManager() {
        return soundManager;
    }

    public void update() {
        long now = System.currentTimeMillis();

        if (!hero.isVisible() && now > respawnTime) {
            hero.setVisible(true);
            hero.resetPosition();
            for (Ghost g : ghosts) g.respawn(); 
        }

        if (hero.isVisible()) {
            hero.update();
            checkGhostCollision();
        }

        for (Ghost g : ghosts) {
            g.tick();
        }

        if (hero.isVisible()) {
            checkGhostCollision();
            checkHeroCollectible();
        }
    }

    private void checkHeroCollectible() {
        int x = hero.getX();
        int y = hero.getY();
        Tile tile = maze.getTile(x, y);

        if (tile != null && tile.getCollectible() != null) {
            if (tile.getCollectible() instanceof PowerPellet) {
                for (Ghost ghost : ghosts) {
                    ghost.setFrightened(true);
                }
            }
            
            // 3. PLAY CHOMP SOUND
            soundManager.playChomp();
            
            tile.getCollectible().onCollect(hero);
            tile.setCollectible(null); 
            maze.consumePellet();
        }
    }
    
    public boolean isGameWon() {
        return maze.isCleared();
    }
    
    // Helper to stop music when game ends
    public void stopMusic() {
        soundManager.stopIntro();
    }

    public boolean isGameOver() {
        return hero.getLives() <= 0;
    }
    
    public Hero getHero() { return hero; }
    public Maze getMaze() { return maze; }
    public Ghost[] getGhosts() { return ghosts; }
    public ScoreManager getScoreManager() { return hero.getScoreManager(); }

    private void checkGhostCollision() {
        for (Ghost g : ghosts) {
            if (g.getX() == hero.getX() && g.getY() == hero.getY()) {
                handleCollision(g);
            }
        }
    }

    private void handleCollision(Ghost g) {
        if (g.getState() == GhostState.FRIGHTENED) {
            g.setState(GhostState.EATEN);
            hero.addScore(100); 
            
            // 4. PLAY EAT GHOST SOUND
            soundManager.playEatGhost();
            
        } else if (g.getState() != GhostState.EATEN) {
            hero.loseLife();
            
            // 5. PLAY DEATH SOUND
            soundManager.playDeath();
            
            if (hero.getLives() > 0) {
                triggerRespawnSequence();
            } else {
                HighScoreManager.saveScore(hero.getScore());
                LeaderboardManager.addScore(hero.getScore());
                LastScoreManager.saveScore(hero.getScore());
                stopMusic(); // Stop music on Game Over
            }
        }
    }

    private void triggerRespawnSequence() {
        hero.setVisible(false);
        respawnTime = System.currentTimeMillis() + 3000;
        for (Ghost g : ghosts) {
            g.respawn();
        }
    }

    public void setHeroDirection(Direction direction) {
        if (hero.isVisible()) {
            hero.setDesiredDirection(direction);
        }
    }
}