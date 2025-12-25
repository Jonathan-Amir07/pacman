/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
public class ScoreManager {

    private int currentScore;

    public ScoreManager() {
        this.currentScore = 0;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public void addScore(int points) {
        this.currentScore += points;
    }

    public void addCollectiblePoints(Collectible collectible) {
        if (collectible != null) {
            this.currentScore += collectible.getPoints();
        }
    }

    public void resetScore() {
        this.currentScore = 0;
    }
}

