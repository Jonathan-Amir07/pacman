/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
public class PowerPellet extends Pellet {

    private int frightDuration;

    public PowerPellet(int points, int frightDuration) {
        super(points);
        this.frightDuration = frightDuration;
    }

    @Override
    public void onCollect(Hero hero) {
        super.onCollect(hero);
        hero.activatePowerMode(frightDuration);
    }
    
     public int getFrightDuration() {
        return frightDuration;
    }
}
