package pkgpacman;

public class GameController {

    private Maze maze;
    private Hero hero;
    private Ghost[] ghosts;
    private long respawnTime = 0; // Timer for reappearing after death

    public GameController(Maze maze, Hero hero, Ghost[] ghosts) {
        this.maze = maze;
        this.hero = hero;
        this.ghosts = ghosts;
    }

    public void update() {
        long now = System.currentTimeMillis();

        // 1. HANDLE RESPAWN LOGIC (Invisibility Timer)
        // If the 3-second wait time is over and hero is still invisible, bring them back!
        if (!hero.isVisible() && now > respawnTime) {
            hero.setVisible(true);
            hero.resetPosition(); // Put hero back at start
            
            // Reset ghosts again so they aren't standing on the player
            for (Ghost g : ghosts) g.respawn(); 
        }

        // 2. UPDATE ENTITIES
        // Only move/check Hero if they are actually visible
        if (hero.isVisible()) {
            hero.update();
            checkGhostCollision(); // Check collision immediately after move
        }

        // Always move Ghosts (The game is NOT frozen, ghosts wander while hero is dead)
        for (Ghost g : ghosts) {
            g.tick();
        }

        // Check collision again (only if hero is visible)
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
            // Trigger Frightened Mode if PowerPellet
            if (tile.getCollectible() instanceof PowerPellet) {
                for (Ghost ghost : ghosts) {
                    ghost.setFrightened(true);
                }
            }
            
            // Collect the item (adds score inside the item class)
            tile.getCollectible().onCollect(hero);
            
            // Remove item from map
            tile.setCollectible(null); 
            maze.consumePellet();
        }
    }
    
    public boolean isGameWon() {
        return maze.isCleared();
    }

    private void checkGhostCollision() {
        for (Ghost g : ghosts) {
            if (g.getX() == hero.getX() && g.getY() == hero.getY()) {
                handleCollision(g);
            }
        }
    }

    private void handleCollision(Ghost g) {
        if (g.getState() == GhostState.FRIGHTENED) {
            // --- SCENARIO 1: Hero Eats Ghost ---
            g.setState(GhostState.EATEN);
            
            // Updated Score: 100 points
            hero.addScore(100); 
            
            
            
        } else if (g.getState() != GhostState.EATEN) {
            // --- SCENARIO 2: Ghost Kills Hero ---
            hero.loseLife();
            
            
            if (hero.getLives() > 0) {
                // If lives remain, vanish for 3 seconds
                triggerRespawnSequence();
            } else {
                // GAME OVER Logic
                // Save all scores before the view handles the transition
                HighScoreManager.saveScore(hero.getScore());
                LeaderboardManager.addScore(hero.getScore());
                LastScoreManager.saveScore(hero.getScore());
            }
        }
    }

    /**
     * Handles the 3-second disappearance mechanic.
     */
    private void triggerRespawnSequence() {
        hero.setVisible(false); // Make hero vanish
        respawnTime = System.currentTimeMillis() + 3000; // Set timer for 3 seconds later
        
        // Reset Ghosts immediately so they don't swarm the death spot
        for (Ghost g : ghosts) {
            g.respawn();
        }
    }

    public void setHeroDirection(Direction direction) {
        // Only allow input if hero is visible (alive)
        if (hero.isVisible()) {
            hero.setDesiredDirection(direction);
        }
    }
}