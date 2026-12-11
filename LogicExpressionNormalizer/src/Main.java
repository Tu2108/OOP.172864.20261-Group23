import app.ui.MainFrame;
import javax.swing.*;
import java.awt.Font;
import java.util.Enumeration;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            Font defaultFont = new Font("Segoe UI", Font.PLAIN, 13);
            Enumeration<Object> keys = UIManager.getDefaults().keys();
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof javax.swing.plaf.FontUIResource) {
                    UIManager.put(key, defaultFont);
                }
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
} 