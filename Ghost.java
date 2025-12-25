/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Ghost extends Entity {
    
    // FIX: MOVE_DELAY controls speed. Higher = Slower.
    // REMOVE or COMMENT OUT this line:
    // private static final int MOVE_DELAY = 8; 


    private static final int NORMAL_MOVE_DELAY = 10;      // Standard speed
    private static final int FRIGHTENED_MOVE_DELAY = 12; // Higher number = Slower speed
    private static final int EATEN_MOVE_DELAY = 2;       // Optional: Very fast when eaten (returning home)
    
    // FIX: This must be a class member, not local to tick()
    private int tickCounter = 0; 

    private GhostState state;
    private int homeX;
    private int homeY;

    private long frightenedEndTime;
    private static final int FRIGHTENED_DURATION = 10000; // 6 seconds
    private long respawnEndTime;

    private Random random;
    boolean isFrightened;

    // -----------------------------
    // Constructor
    // -----------------------------
    public Ghost(int x, int y, Maze maze) {
        super(x, y, maze);
        this.homeX = x;
        this.homeY = y;
        this.state = GhostState.SCATTER;
        this.random = new Random();
        this.direction = Direction.LEFT;
        this.tickCounter = 0;
    }

    // -----------------------------
    // Abstract Method Implementation
    // -----------------------------
    @Override
    public void resetPosition() {
        this.x = homeX;
        this.y = homeY;
        this.state = GhostState.SCATTER;
        this.direction = Direction.LEFT; // or random
        this.nextDirection = Direction.NONE;
        this.tickCounter = 0;
    }

    /**
     * Called when the ghost is eaten or needs to fully reset.
     */
    public void respawn() {
        
        this.state = GhostState.SCATTER;
        
        // Pick a valid direction to ensure they don't get stuck
        this.direction = Direction.LEFT; 
        this.nextDirection = Direction.NONE;
    }

    // -----------------------------
    // Main Logic (Tick)
    // -----------------------------
    public void tick() {
        // 1. Handle state timers (Frightened expiration)
        updateStateBasedOnTime();
        
        if (state == GhostState.RESPAWNING) {
            if (System.currentTimeMillis() >= respawnEndTime) {
                respawn(); // Time is up! Become alive again.
            }
            return; // Don't move while invisible/waiting
        }

        // 2. Speed Control
        // Increment counter every frame (60 times a second)
        tickCounter++;
        
        // If we haven't waited long enough, skip movement this frame
        int currentDelay;
    
    if (state == GhostState.FRIGHTENED) {
        currentDelay = FRIGHTENED_MOVE_DELAY; // Move slower
    } else if (state == GhostState.EATEN) {
        currentDelay = EATEN_MOVE_DELAY;      // Move faster (optional, keeps game flow smooth)
    } else {
        currentDelay = NORMAL_MOVE_DELAY;     // Normal speed
    }
    if (tickCounter < currentDelay) {
        return; 
    }
        
        // Reset counter and proceed to move
        tickCounter = 0;

        // 3. Determine AI Movement based on State
        switch (state) {
            case FRIGHTENED:
                moveRandomly();
                break;

            case EATEN:
                returnToHome();
                break;

            case SCATTER:
            default:
                // For a basic implementation, Random/Scatter logic is sufficient.
                // You can upgrade this to target the Hero specifically later.
                moveRandomly(); 
                break;
        }
        
        // 4. Apply the physical movement (update x,y based on direction)
        super.update();
    }

    // -----------------------------
    // State Logic
    // -----------------------------
    public void frighten() {
        if (state != GhostState.EATEN) {
            state = GhostState.FRIGHTENED;
            frightenedEndTime = System.currentTimeMillis() + FRIGHTENED_DURATION;
            
            // Mechanic: Ghosts usually reverse direction immediately when frightened
            if (direction != Direction.NONE) {
                setNextDirection(direction.opposite());
                direction = direction.opposite();
            }
        }
    }

    public void setFrightened(boolean frightened) {
        if (frightened) {
            frighten();
        } else {
            state = GhostState.SCATTER;
        }
    }

    private void updateStateBasedOnTime() {
        if (state == GhostState.FRIGHTENED &&
                System.currentTimeMillis() >= frightenedEndTime) {
            state = GhostState.SCATTER;
        }
    }

    public GhostState getState() {
        return state;
    }

    public void setState(GhostState state) {
        this.state = state;
    }

    // -----------------------------
    // Movement AI
    // -----------------------------
    private void moveRandomly() {
        // Logic:
        // 1. If we hit a wall, we MUST change direction.
        // 2. If we are at an intersection (more than 2 paths), we SHOULD pick a new direction.
        
        if (!canMove(direction) || isAtIntersection()) {
            List<Direction> choices = getValidDirections();
            
            // Rule: Don't turn back 180 degrees unless it's a dead end.
            if (choices.size() > 1 && direction != Direction.NONE) {
                choices.remove(direction.opposite());
            }
            
            if (!choices.isEmpty()) {
                Direction newDir = choices.get(random.nextInt(choices.size()));
                setNextDirection(newDir);
                // Force immediate direction update for responsiveness
                this.direction = newDir; 
            }
        }
        // Else: Keep moving in the current direction (handled by super.update)
    }
    
    private boolean isAtIntersection() {
        int paths = 0;
        if (canMove(Direction.UP)) paths++;
        if (canMove(Direction.DOWN)) paths++;
        if (canMove(Direction.LEFT)) paths++;
        if (canMove(Direction.RIGHT)) paths++;
        
        // > 2 means it's a T-junction or Crossroad. 
        // We generally want ghosts to make decisions at these points.
        return paths > 2;
    }

    private List<Direction> getValidDirections() {
        List<Direction> dirs = new ArrayList<>();
        // Check all 4 cardinal directions
        if (canMove(Direction.UP)) dirs.add(Direction.UP);
        if (canMove(Direction.DOWN)) dirs.add(Direction.DOWN);
        if (canMove(Direction.LEFT)) dirs.add(Direction.LEFT);
        if (canMove(Direction.RIGHT)) dirs.add(Direction.RIGHT);
        return dirs;
    }

    // -----------------------------
    // Return to Home Logic (Eaten State)
    // -----------------------------
    // -----------------------------
    // Return to "Home" Logic (Eaten State)
    // -----------------------------
    // Inside Ghost.java

    private void returnToHome() {
        // 1. Target the ACTUAL spawn point (Center), not the corner
        int targetX = this.homeX; 
        int targetY = this.homeY;

        // 2. Check if we have arrived
        if (x == targetX && y == targetY) {
            respawn();
            state = GhostState.RESPAWNING;
            respawnEndTime = System.currentTimeMillis() + 3000; 
            return;
        }

        // 3. Smart Pathfinding (Distance Minimization)
        // Check all 4 directions and pick the one that gets us closer to Home.
        Direction bestDir = Direction.NONE;
        double shortestDistance = Double.MAX_VALUE;

        for (Direction dir : Direction.values()) {
            if (dir == Direction.NONE) continue;

            // Don't reverse direction (prevents jittering), unless it's the only option
            if (dir == this.direction.opposite() && canMove(dir)) {
                 // We save this as a fallback, but don't prioritize it yet
                 continue; 
            }

            if (canMove(dir)) {
                // Calculate where we would be
                int nextX = x + dir.getDx();
                int nextY = y + dir.getDy();

                // Calculate distance to home (Pythagoras theorem: a^2 + b^2)
                double distance = Math.pow(nextX - targetX, 2) + Math.pow(nextY - targetY, 2);

                if (distance < shortestDistance) {
                    shortestDistance = distance;
                    bestDir = dir;
                }
            }
        }

        // 4. Fallback: If trapped (dead end), we MUST reverse
        if (bestDir == Direction.NONE && canMove(this.direction.opposite())) {
            bestDir = this.direction.opposite();
        }

        // 5. Apply Move
        if (bestDir != Direction.NONE) {
            setNextDirection(bestDir);
            this.direction = bestDir;
        } else {
            // Should never happen in a valid maze, but strictly fallback to random
            moveRandomly(); 
        }
    }
}