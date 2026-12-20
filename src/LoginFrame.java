import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final GradingSystem system;
    private final JTextField idField;

    public LoginFrame(GradingSystem system) {
        this.system = system;

        setTitle("Student Grading System - Login");
        setSize(420, 210);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Student Grading System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 15));
        center.add(new JLabel("Enter User ID:"));
        idField = new JTextField(14);
        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> handleLogin());
        center.add(idField);
        center.add(loginBtn);
        add(center, BorderLayout.CENTER);

        JLabel hint = new JLabel("Sample IDs -> Student: S1..S10 | Instructor: I1..I3 | Admin: ADM1", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(Color.GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 8));
        add(hint, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginBtn);
        setVisible(true);
    }

    private void handleLogin() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an ID.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Person user = system.findPersonById(id);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "User ID '" + id + "' not found.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();
        if (user instanceof Student) {
            new StudentFrame(system, (Student) user);
        } else if (user instanceof Instructor) {
            new InstructorFrame(system, (Instructor) user);
        } else if (user instanceof Administrator) {
            new AdminFrame(system, (Administrator) user);
        }
    }
}