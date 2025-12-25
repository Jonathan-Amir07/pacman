package pkgpacman;

import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class StartMenu {

    private Stage stage;
    private Consumer<String> onLevelSelected;

    public StartMenu(Stage stage, Consumer<String> onLevelSelected) {
        this.stage = stage;
        this.onLevelSelected = onLevelSelected;
    }

    public Scene createScene() {
        VBox layout = new VBox(15); 
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: black;");

        Label titleLabel = new Label("PAC-MAN");
        titleLabel.setTextFill(Color.YELLOW);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 50));
        
        // --- LEADERBOARD DISPLAY ---
        VBox leaderboardBox = new VBox(5);
        leaderboardBox.setAlignment(Pos.CENTER);
        
        Label lbTitle = new Label("TOP 5 LEADERBOARD");
        lbTitle.setTextFill(Color.CYAN);
        lbTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        leaderboardBox.getChildren().add(lbTitle);

        // Load and Display Scores
        List<Integer> topScores = LeaderboardManager.loadScores();
        if (topScores.isEmpty()) {
            Label scoreLine = new Label("No games played yet");
            scoreLine.setTextFill(Color.GRAY);
            leaderboardBox.getChildren().add(scoreLine);
        } else {
            for (int i = 0; i < topScores.size(); i++) {
                String prefix = (i + 1) + ". ";
                Label scoreLine = new Label(prefix + topScores.get(i));
                scoreLine.setTextFill(Color.WHITE);
                scoreLine.setFont(Font.font("Monospaced", 16));
                leaderboardBox.getChildren().add(scoreLine);
            }
        }
        // ---------------------------

        Label subTitle = new Label("Select Difficulty");
        subTitle.setTextFill(Color.LIGHTGRAY);
        subTitle.setFont(Font.font("Arial", 16));

        // Buttons
        Button easyButton = createButton("EASY", "level1.txt");
        Button mediumButton = createButton("MEDIUM", "level2.txt");
        Button hardButton = createButton("HARD", "level3.txt");

        layout.getChildren().addAll(
            titleLabel, 
            leaderboardBox, // Add the list here
            subTitle, 
            easyButton, mediumButton, hardButton
        );

        return new Scene(layout, 512, 600); // Increased height for the list
    }
    
    private Button createButton(String text, String levelFile) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #202020; -fx-text-fill: white; -fx-font-size: 16px; -fx-border-color: blue;");
        btn.setMinWidth(150);
        btn.setOnAction(e -> onLevelSelected.accept(levelFile));
        return btn;
    }
}