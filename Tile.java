/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
public class Tile {
    
    private boolean wall;
    private Collectible collectible;

    // -----------------------------
    // Constructors
    // -----------------------------
    public Tile(boolean wall) {
        this.wall = wall;
        this.collectible = null;
    }

    public Tile(boolean wall, Collectible collectible) {
        this.wall = wall;
        this.collectible = collectible;
    }

    // -----------------------------
    // Getters & Setters
    // -----------------------------
    public boolean isWall() {
        return wall;
    }

    public void setWall(boolean wall) {
        this.wall = wall;
    }

    public Collectible getCollectible() {
        return collectible;
    }

    public void setCollectible(Collectible collectible) {
        this.collectible = collectible;
    }
    
    /**
     * Helper to check if the tile is walkable (not a wall).
     */
    public boolean isWalkable() {
        return !wall;
    }
}
