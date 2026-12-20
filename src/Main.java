import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        GradingSystem system = new GradingSystem();
        system.loadSampleData();

        SwingUtilities.invokeLater(() -> new LoginFrame(system));
    }
}