/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
public class Pellet implements Collectible {

    private int points;

    public Pellet(int points) {
        this.points = points;
    }

    @Override
    public void onCollect(Hero hero) {
        hero.addScore(points);
    }

    public int getPoints() { 
        return points; 
    }
}