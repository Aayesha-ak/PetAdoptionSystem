package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.MainFrame;

/**
 * Main class launches the Java Swing desktop application
 * for the Pet Adoption Processing System.
 */
public class Main {

    public static void main(String[] args) {
        // Set the native OS look and feel for a clean desktop appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default Swing look and feel if setting fails
        }

        // Launch the Swing GUI safely on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
