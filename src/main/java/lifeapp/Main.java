package lifeapp;

import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        UIManager.put("ComboBox.disabledForeground", Color.DARK_GRAY); // zaključan izbor ostaje čitljiv
        SwingUtilities.invokeLater(() -> new App().start());
    }
}
