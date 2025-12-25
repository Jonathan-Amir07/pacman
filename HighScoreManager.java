package pkgpacman;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class HighScoreManager {

    // CHANGED: File extension is now .txt so you can read it easily
    private static final String FILE_PATH = "highscore.txt";

    // Read the high score from file
    public static int getHighScore() {
        File file = new File(FILE_PATH);
        
        // If the file doesn't exist yet (first time playing), return 0
        if (!file.exists()) {
            return 0; 
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading high score: " + e.getMessage());
        }
        return 0;
    }

    // Check if new score is higher, and save if true
    public static void saveScore(int newScore) {
        int currentHigh = getHighScore();
        
        if (newScore > currentHigh) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
                writer.write(String.valueOf(newScore));
                System.out.println("New High Score saved: " + newScore); // Debug print
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}