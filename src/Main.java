import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    private static final String DATA_DIR = "data";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        GradingSystem system = new GradingSystem();

        if (Files.isDirectory(Path.of(DATA_DIR))) {
            try {
                system.loadAllData(DATA_DIR);
            } catch (Exception ex) {
                System.err.println("Could not load CSV data, loading sample data: " + ex.getMessage());
                system.loadSampleData();
            }
        } else {
            system.loadSampleData();
            try {
                system.saveAllData(DATA_DIR);
            } catch (Exception ex) {
                System.err.println("Could not save initial CSV data: " + ex.getMessage());
            }
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                system.saveAllData(DATA_DIR);
            } catch (Exception ex) {
                System.err.println("Auto-save failed: " + ex.getMessage());
            }
        }));

        SwingUtilities.invokeLater(() -> new LoginFrame(system));
    }
}