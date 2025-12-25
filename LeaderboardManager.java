package pkgpacman;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardManager {

    private static final String FILE_PATH = "leaderboard.txt";
    private static final int MAX_SCORES = 5;

    /**
     * Reads scores from file, adds the new one, sorts them, and saves back.
     */
    public static void addScore(int newScore) {
        List<Integer> scores = loadScores();
        
        // 1. Add new score to the list
        scores.add(newScore);
        
        // 2. SORTING ALGORITHM (Lecture 03 Requirement)
        // We use Insertion Sort to order them Descending (Highest to Lowest)
        sortScores(scores);
        
        // 3. Keep only Top 5
        while (scores.size() > MAX_SCORES) {
            scores.remove(scores.size() - 1);
        }
        
        // 4. Save back to file
        saveScores(scores);
    }

    public static List<Integer> loadScores() {
        List<Integer> scores = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) return scores;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    scores.add(Integer.parseInt(line.trim()));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading leaderboard: " + e.getMessage());
        }
        return scores;
    }

    private static void saveScores(List<Integer> scores) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (int s : scores) {
                writer.write(s + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * MANUAL IMPLEMENTATION OF INSERTION SORT (Descending)
     * This satisfies the "Sorting Algorithms" requirement.
     */
    private static void sortScores(List<Integer> list) {
        for (int i = 1; i < list.size(); i++) {
            int currentVal = list.get(i);
            int k = i - 1;

            // Shift elements that are SMALLER than currentVal to the right
            // (Because we want Descending order: Big -> Small)
            while (k >= 0 && list.get(k) < currentVal) {
                list.set(k + 1, list.get(k));
                k--;
            }
            list.set(k + 1, currentVal);
        }
    }
}