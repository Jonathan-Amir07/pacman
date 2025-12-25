package pkgpacman;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class LastScoreManager {

    private static final String FILE_PATH = "lastscore.txt";

    // Read the last score from file
    public static int getLastScore() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return 0; // No games played yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading last score: " + e.getMessage());
        }
        return 0;
    }

    // Always save the score, regardless of whether it's high or low
    public static void saveScore(int score) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            writer.write(String.valueOf(score));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}