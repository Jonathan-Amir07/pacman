package pkgpacman;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Maze {

    private Tile[][] grid;
    private int rows;
    private int cols;
    private int totalPellets = 0;
    
    // NEW: List to store where the '3's are found
    private List<int[]> ghostSpawns;

    public Maze(String filename) {
        ghostSpawns = new ArrayList<>(); // Initialize the list
        loadMap(filename);
    }

    private void loadMap(String filename) {
        File file = new File(filename);
        List<String> lines = new ArrayList<>();

        // 1. Read lines from file
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading map: " + e.getMessage());
            lines.add("111"); // Fallback
        }

        rows = lines.size();
        cols = lines.get(0).length();
        grid = new Tile[rows][cols];
        totalPellets = 0;

        // 2. Parse the grid
        for (int r = 0; r < rows; r++) {
            String rowString = lines.get(r);
            for (int c = 0; c < cols; c++) {
                char ch = rowString.charAt(c);
                int val = Character.getNumericValue(ch);

                boolean isWall = (val == 1);
                Tile tile = new Tile(isWall);

                if (!isWall) {
                    if (val == 0) {
                        // 0 = Normal Pellet
                        tile.setCollectible(new Pellet(20));
                        totalPellets++;
                    } else if (val == 2) {
                        // 2 = Power Pellet
                        tile.setCollectible(new PowerPellet(50, 600));
                        totalPellets++;
                    } else if (val == 3) {
                        // 3 = GHOST SPAWN
                        // Save this coordinate so Main.java can use it later
                        ghostSpawns.add(new int[]{c, r});
                        
                        // We do NOT add a collectible here. It's just empty floor.
                        // If you wanted a pellet under the ghost, you'd add one here.
                    }
                }
                grid[r][c] = tile;
            }
        }
    }

    // Accessor so Main can retrieve the list
    public List<int[]> getGhostSpawns() {
        return ghostSpawns;
    }
    
    // ... rest of your standard methods (getWidth, isWalkable, etc.) ...
    public void consumePellet() { 
        totalPellets--; 
    }
    public boolean isCleared() { 
        return totalPellets <= 0; 
    }
    public int getWidth() { 
        return cols; 
    }
    public int getHeight() {
        return rows; 
    }
    
    public Tile getTile(int x, int y) {
        if (x < 0 || x >= cols || y < 0 || y >= rows) return null;
        return grid[y][x];
    }
    
    public boolean isWalkable(int x, int y) {
        if (x < 0 || x >= cols || y < 0 || y >= rows) return false;
        return grid[y][x].isWalkable();
    }
}