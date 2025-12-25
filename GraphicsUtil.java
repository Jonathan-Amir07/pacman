/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pkgpacman;

/**
 *
 * @author Dell
 */
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class GraphicsUtil {

    /**
     * Clears the canvas to black and draws the given text exactly in the center.
     */
    public static void drawCenteredText(Canvas canvas, String text, Color color, double fontSize) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // 1. Clear background to black
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // 2. Configure Text Logic (Center Alignment)
        gc.setFill(color);
        gc.setFont(Font.font("Arial", fontSize)); // Using Arial ensures consistent look
        gc.setTextAlign(TextAlignment.CENTER);    // Horizontal Center
        gc.setTextBaseline(VPos.CENTER);          // Vertical Center

        // 3. Draw Text
        // Because we set Alignment to CENTER, we just pass the center coordinates of the canvas
        gc.fillText(text, canvas.getWidth() / 2, canvas.getHeight() / 2);
    }
}
