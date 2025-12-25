package bgrab;

import javafx.scene.media.AudioClip;

public class SoundManager {

    private AudioClip chompSound;
    private AudioClip eatGhostSound;
    private AudioClip deathSound;
    private AudioClip introMusic;

    public SoundManager() {
        try {
            // Load sounds from the src root using the new filenames
            
            //
            chompSound    = loadSound("/pacman_chomp.wav");
            
            //
            eatGhostSound = loadSound("/pacman_eatghost.wav");
            
            //
            deathSound    = loadSound("/pacman_death.wav");
            
            //
            introMusic    = loadSound("/pacman_beginning.wav");
            
        } catch (Exception e) {
            System.err.println("Error loading sounds. Check file names in 'src' folder!");
            e.printStackTrace();
        }
    }

    private AudioClip loadSound(String filename) {
        try {
            return new AudioClip(getClass().getResource(filename).toExternalForm());
        } catch (Exception e) {
            System.err.println("Sound file missing: " + filename);
            return null;
        }
    }

    public void playChomp() {
        if (chompSound != null && !chompSound.isPlaying()) {
            chompSound.play();
        }
    }

    public void playEatGhost() {
        if (eatGhostSound != null) eatGhostSound.play();
    }

    public void playDeath() {
        if (deathSound != null) deathSound.play();
    }

    public void playIntro() {
        if (introMusic != null) {
            introMusic.setCycleCount(AudioClip.INDEFINITE); 
            introMusic.play();
        }
    }
    
    public void stopIntro() {
        if (introMusic != null) introMusic.stop();
    }
}