/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
public abstract class Entity {

    protected int x;
    protected int y;
    protected int startX;
    protected int startY;
    
    protected Direction direction = Direction.NONE;
    protected Direction nextDirection = Direction.NONE;
    protected Maze maze;

    public Entity(int x, int y, Maze maze) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.startY = y;
        this.maze = maze;
        this.direction = Direction.LEFT;
    }

    public void update() {
        // Try switching to the next desired direction if possible
        if (canMove(nextDirection)) {
            direction = nextDirection;
        }

        // Move in the current direction if valid
        if (canMove(direction)) {
            x += direction.getDx();
            y += direction.getDy();
        }
    }
  
    protected boolean canMove(Direction dir) {
        if (dir == Direction.NONE) return false;
        int nextX = x + dir.getDx();
        int nextY = y + dir.getDy();
        return maze.isWalkable(nextX, nextY);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public void setNextDirection(Direction nextDirection) { this.nextDirection = nextDirection; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    
    public abstract void resetPosition();
}