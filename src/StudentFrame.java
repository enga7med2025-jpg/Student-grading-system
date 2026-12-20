import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class StudentFrame extends JFrame {
    private final GradingSystem system;
    private final Student student;

    private DefaultTableModel tableModel;
    private JTable coursesTable;
    private JComboBox<String> availableCoursesCombo;
    private JLabel totalGradesLabel;
    private JTextArea detailsArea;

    public StudentFrame(GradingSystem system, Student student) {
        this.system = system;
        this.student = student;

        setTitle("Student Portal - " + student.getName());
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Header (shows ID, Name, Role + Logout)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        JLabel header = new JLabel(student.getRole() + ": " + student.getName() + "  |  ID: " + student.getId());
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(system);
        });
        topPanel.add(header, BorderLayout.WEST);
        topPanel.add(logoutBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center: Registered Courses Table + Grade Details Area
        tableModel = new DefaultTableModel(
                new String[]{"Code", "Course Title", "Instructor", "Total", "Max", "%", "Grade", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        coursesTable = new JTable(tableModel);
        coursesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && coursesTable.getSelectedRow() >= 0) {
                showSelectedCourseGrades(coursesTable.getSelectedRow());
            }
        });

        detailsArea = new JTextArea(7, 40);
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detailsArea.setBorder(BorderFactory.createTitledBorder("Course Grade Details / Transcript"));

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centerPanel.add(new JScrollPane(coursesTable), BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(detailsArea), BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Controls: Register, Withdraw, Transcript, Total Marks
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 6));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        availableCoursesCombo = new JComboBox<>();
        availableCoursesCombo.setPreferredSize(new Dimension(200, 26));

        JButton registerBtn = new JButton("Register Course");
        JButton withdrawBtn = new JButton("Withdraw Selected");
        JButton transcriptBtn = new JButton("Full Transcript");

        registerBtn.addActionListener(e -> handleRegister());
        withdrawBtn.addActionListener(e -> handleWithdraw());
        transcriptBtn.addActionListener(e -> handleTranscript());

        actionsPanel.add(new JLabel("Available Courses:"));
        actionsPanel.add(availableCoursesCombo);
        actionsPanel.add(registerBtn);
        actionsPanel.add(withdrawBtn);
        actionsPanel.add(transcriptBtn);

        totalGradesLabel = new JLabel();
        totalGradesLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        bottomPanel.add(actionsPanel, BorderLayout.WEST);
        bottomPanel.add(totalGradesLabel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
        setVisible(true);
    }

    private void refreshData() {
    tableModel.setRowCount(0);
    for (Enrollment e : student.getEnrollments()) {
        Course c = e.getCourse();
        String inst = (c.getInstructor() != null) ? c.getInstructor().getName() : "Unassigned";
        tableModel.addRow(new Object[]{
                c.getCourseCode(),
                c.getTitle(),
                inst,
                e.hasGrades() ? String.format("%.2f", e.getTotalMark()) : "-",
                String.format("%.2f", c.getTotalMaxMark()),
                e.isFullyGraded() ? String.format("%.1f%%", e.getPercentage()) : "-",
                e.getLetterGrade(),
                e.getStatus()
        });
    }

    availableCoursesCombo.removeAllItems();
    for (Course c : system.getAllCourses()) {
        availableCoursesCombo.addItem(c.getCourseCode() + " - " + c.getTitle());
    }

    try {
        double gpa = system.calculateGPA(student.getId());
        totalGradesLabel.setText("GPA: " + String.format("%.2f / 4.00", gpa) + "  ");
    } catch (Exception ex) {
        totalGradesLabel.setText("GPA: 0.00 / 4.00  ");
    }
}

private void showSelectedCourseGrades(int row) {
    Enrollment e = student.getEnrollments().get(row);
    Course c = e.getCourse();
    StringBuilder sb = new StringBuilder();
    sb.append("Course: ").append(c.getCourseCode()).append(" - ").append(c.getTitle()).append("\n");
    sb.append("----------------------------------------\n");
    Map<String, Double> marks = e.getMarks();
    if (marks.isEmpty() && !e.isFullyGraded()) {
        sb.append("No grades recorded yet.\n");
    } else {
        for (Map.Entry<String, Double> entry : marks.entrySet()) {
            sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
    }
    if (!e.isFullyGraded()) {
        sb.append("Status: IN PROGRESS (Waiting for instructor to finish grading)");
    } else {
        sb.append("Total: ").append(String.format("%.2f / %.2f (%.1f%% - Grade: %s | %s)",
                e.getTotalMark(), c.getTotalMaxMark(), e.getPercentage(), e.getLetterGrade(), e.getStatus()));
    }
    detailsArea.setText(sb.toString());
    }

    private void handleRegister() {
        Object selected = availableCoursesCombo.getSelectedItem();
        if (selected == null) {
            showError("No courses available.");
            return;
        }
        String courseCode = selected.toString().split(" - ")[0];
        try {
            system.enrollStudent(student.getId(), courseCode);
            refreshData();
            detailsArea.setText("Successfully registered in " + courseCode + ".");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleWithdraw() {
        int row = coursesTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a registered course from the table first.");
            return;
        }
        String courseCode = String.valueOf(tableModel.getValueAt(row, 0));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Withdraw from " + courseCode + "?", "Confirm Withdraw", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            system.withdrawStudent(student.getId(), courseCode);
            refreshData();
            detailsArea.setText("Successfully withdrawn from " + courseCode + ".");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleTranscript() {
        try {
            detailsArea.setText(system.getStudentTranscript(student.getId()));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
