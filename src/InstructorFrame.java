import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InstructorFrame extends JFrame {
    private final GradingSystem system;
    private final Instructor instructor;

    private JComboBox<String> myCoursesCombo;
    private DefaultTableModel studentsTableModel;
    private JTable studentsTable;
    private JComboBox<String> studentCombo;
    private JComboBox<String> assessmentCombo;
    private JTextField markField;
    private JTextField overrideField;
    private JTextArea outputArea;

    public InstructorFrame(GradingSystem system, Instructor instructor) {
        this.system = system;
        this.instructor = instructor;

        setTitle("Instructor Portal - " + instructor.getName());
        setSize(920, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Header + Course Selector
        JPanel northPanel = new JPanel(new BorderLayout(6, 6));
        northPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        JLabel header = new JLabel(instructor.getAcademicTitle() + " " + instructor.getName()
                + "  |  ID: " + instructor.getId() + "  |  Dept: " + instructor.getDepartment());
        header.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(system);
        });

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.add(header, BorderLayout.WEST);
        headerRow.add(logoutBtn, BorderLayout.EAST);

        JPanel courseBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        myCoursesCombo = new JComboBox<>();
        myCoursesCombo.setPreferredSize(new Dimension(210, 26));
        myCoursesCombo.addActionListener(e -> {
            refreshSelectedCourse();
            showCourseAssessments();
        });

        JButton viewAssessBtn = new JButton("Course Assessments");
        JButton addAssessBtn = new JButton("Add Assessment");
        JButton statsBtn = new JButton("Course Statistics");
        JButton topBtn = new JButton("Top 3 Students");
        JButton riskBtn = new JButton("At-Risk Students");

        viewAssessBtn.addActionListener(e -> showCourseAssessments());
        addAssessBtn.addActionListener(e -> handleAddAssessment());
        statsBtn.addActionListener(e -> showCourseStats());
        topBtn.addActionListener(e -> showTopStudents());
        riskBtn.addActionListener(e -> showAtRisk());

        courseBar.add(new JLabel("My Courses:"));
        courseBar.add(myCoursesCombo);
        courseBar.add(viewAssessBtn);
        courseBar.add(addAssessBtn);
        courseBar.add(statsBtn);
        courseBar.add(topBtn);
        courseBar.add(riskBtn);

        northPanel.add(headerRow, BorderLayout.NORTH);
        northPanel.add(courseBar, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        // Center: Students Table + Output Area
        studentsTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Total", "Max", "%", "Grade", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        studentsTable = new JTable(studentsTableModel);
        studentsTable.getSelectionModel().addListSelectionListener(e -> {
            int row = studentsTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                studentCombo.setSelectedItem(String.valueOf(studentsTableModel.getValueAt(row, 0)));
            }
        });

        outputArea = new JTextArea(7, 40);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBorder(BorderFactory.createTitledBorder("Course Assessments, Statistics & Reports"));

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centerPanel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(outputArea), BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom: Record Grade Controls
        JPanel gradePanel = new JPanel(new GridLayout(2, 1, 4, 4));
        gradePanel.setBorder(BorderFactory.createTitledBorder("Set Student Grade"));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        studentCombo = new JComboBox<>();
        studentCombo.setPreferredSize(new Dimension(100, 25));
        assessmentCombo = new JComboBox<>();
        assessmentCombo.setPreferredSize(new Dimension(160, 25));
        markField = new JTextField(6);
        JButton saveMarkBtn = new JButton("Save Assessment Mark");
        saveMarkBtn.addActionListener(e -> handleSaveAssessmentMark());

        row1.add(new JLabel("Student ID:"));
        row1.add(studentCombo);
        row1.add(new JLabel("Assessment:"));
        row1.add(assessmentCombo);
        row1.add(new JLabel("Mark:"));
        row1.add(markField);
        row1.add(saveMarkBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        overrideField = new JTextField(6);
        JButton saveTotalBtn = new JButton("Set Final Total Grade");
        saveTotalBtn.addActionListener(e -> handleSaveOverrideTotal());

        row2.add(new JLabel("Or Set Total Course Grade directly (for selected Student above):"));
        row2.add(overrideField);
        row2.add(saveTotalBtn);

        gradePanel.add(row1);
        gradePanel.add(row2);
        add(gradePanel, BorderLayout.SOUTH);

        loadMyCourses();
        setVisible(true);
    }

    private void loadMyCourses() {
        myCoursesCombo.removeAllItems();
        for (Course c : instructor.getCoursesInstructor()) {
            myCoursesCombo.addItem(c.getCourseCode() + " - " + c.getTitle());
        }
        if (myCoursesCombo.getItemCount() == 0) {
            outputArea.setText("You are not assigned to any courses yet.");
        } else {
            refreshSelectedCourse();
            showCourseAssessments();
        }
    }

    private String getSelectedCourseCode() {
        Object val = myCoursesCombo.getSelectedItem();
        return (val == null) ? null : val.toString().split(" - ")[0];
    }

    private void refreshSelectedCourse() {
        studentsTableModel.setRowCount(0);
        studentCombo.removeAllItems();
        assessmentCombo.removeAllItems();

        String courseCode = getSelectedCourseCode();
        if (courseCode == null) return;

        try {
            Course course = system.getCourse(courseCode);
            for (Assessment a : course.getAssessments()) {
                assessmentCombo.addItem(a.getName());
            }

            List<Student> students = system.getStudentsInCourse(courseCode);
            for (Student s : students) {
                studentCombo.addItem(s.getId());
                for (Enrollment en : s.getEnrollments()) {
                    if (en.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                        studentsTableModel.addRow(new Object[]{
                                s.getId(),
                                s.getName(),
                                en.hasGrades() ? String.format("%.2f", en.getTotalMark()) : "-",
                                String.format("%.2f", course.getTotalMaxMark()),
                                en.isFullyGraded() ? String.format("%.1f%%", en.getPercentage()) : "-",
                                en.getLetterGrade(),
                                en.getStatus()
                        });
                    }
                }
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showCourseAssessments() {
        String courseCode = getSelectedCourseCode();
        if (courseCode == null) return;
        try {
            Course course = system.getCourse(courseCode);
            StringBuilder sb = new StringBuilder();
            sb.append("=== Assessments for ").append(course.getCourseCode())
              .append(" - ").append(course.getTitle()).append(" ===\n");
            if (course.getAssessments().isEmpty()) {
                sb.append("No assessments added yet. Click 'Add Assessment' to create one.\n");
            } else {
                for (Assessment a : course.getAssessments()) {
                    sb.append("- ").append(a.toString()).append("\n");
                }
                sb.append("Total Max Mark: ").append(String.format("%.2f", course.getTotalMaxMark())).append("\n");
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddAssessment() {
        String courseCode = getSelectedCourseCode();
        if (courseCode == null) {
            showError("You have no assigned course selected.");
            return;
        }
        JTextField nameF = new JTextField();
        JComboBox<AssessmentType> typeBox = new JComboBox<>(AssessmentType.values());
        JTextField maxF = new JTextField();

        Object[] fields = {"Assessment Name:", nameF, "Type:", typeBox, "Max Mark:", maxF};
        int res = JOptionPane.showConfirmDialog(this, fields,
                "Add Assessment to " + courseCode, JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String name = nameF.getText().trim();
            if (name.isEmpty()) {
                showError("Assessment name cannot be empty.");
                return;
            }
            double maxMark = Double.parseDouble(maxF.getText().trim());
            Course course = system.getCourse(courseCode);

            for (Assessment existing : course.getAssessments()) {
                if (existing.getName().equalsIgnoreCase(name)) {
                    showError("An assessment with the name '" + name + "' already exists in this course.");
                    return;
                }
            }

            course.addAssessment(name, (AssessmentType) typeBox.getSelectedItem(), maxMark);
            refreshSelectedCourse();
            showCourseAssessments();
            JOptionPane.showMessageDialog(this, "Assessment added successfully to " + course.getCourseCode() + "!");
        } catch (NumberFormatException ex) {
            showError("Max mark must be a valid number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSaveAssessmentMark() {
        String courseCode = getSelectedCourseCode();
        Object studentObj = studentCombo.getSelectedItem();
        Object assessObj = assessmentCombo.getSelectedItem();
        if (courseCode == null || studentObj == null || assessObj == null) {
            showError("Select a course, student, and assessment first.");
            return;
        }
        try {
            double mark = Double.parseDouble(markField.getText().trim());
            system.recordMark(studentObj.toString(), courseCode, assessObj.toString(), mark);
            markField.setText("");
            refreshSelectedCourse();
            JOptionPane.showMessageDialog(this, "Mark saved successfully!");
        } catch (NumberFormatException ex) {
            showError("Please enter a valid number for the mark.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSaveOverrideTotal() {
        String courseCode = getSelectedCourseCode();
        Object studentObj = studentCombo.getSelectedItem();
        if (courseCode == null || studentObj == null) {
            showError("Select a course and student first.");
            return;
        }
        try {
            Course course = system.getCourse(courseCode);
            double maxTotal = course.getTotalMaxMark();
            if (maxTotal <= 0) {
                showError("Cannot set total grade for a course with no assessments.");
                return;
            }
            double total = Double.parseDouble(overrideField.getText().trim());
            system.recordMark(studentObj.toString(), courseCode, total);
            overrideField.setText("");
            refreshSelectedCourse();
            JOptionPane.showMessageDialog(this, "Total grade updated successfully!");
        } catch (NumberFormatException ex) {
            showError("Please enter a valid number for the total grade.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showCourseStats() {
        String courseCode = getSelectedCourseCode();
        if (courseCode == null) return;
        try {
            outputArea.setText(system.getCourseStatistics(courseCode));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showTopStudents() {
        String courseCode = getSelectedCourseCode();
        if (courseCode == null) return;
        try {
            List<Student> top = system.getTopStudents(courseCode, 3);
            StringBuilder sb = new StringBuilder("=== Top 3 Students in " + courseCode + " ===\n");
            if (top.isEmpty()) {
                sb.append("No students enrolled.");
            } else {
                for (int i = 0; i < top.size(); i++) {
                    Student s = top.get(i);
                    sb.append(i + 1).append(". ").append(s.getName())
                            .append(" (").append(s.getId()).append(") -> ")
                            .append(String.format("%.2f", s.getCourseGrade(courseCode))).append("\n");
                }
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showAtRisk() {
        List<Student> atRisk = system.getStudentsAtRisk();
        StringBuilder sb = new StringBuilder("=== Students At Risk (<= 50%) ===\n");
        if (atRisk.isEmpty()) {
            sb.append("No students at risk.");
        } else {
            for (Student s : atRisk) {
                sb.append("- ").append(s.getId()).append(" : ").append(s.getName()).append("\n");
            }
        }
        outputArea.setText(sb.toString());
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}