import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminFrame extends JFrame {
    private final GradingSystem system;

    private DefaultTableModel courseTableModel;
    private JTable courseTable;
    private JTextField codeField, titleField, hoursField;
    private JComboBox<String> instructorCombo;

    public AdminFrame(GradingSystem system, Administrator admin) {
        this.system = system;

        setTitle("Administrator Panel - " + admin.getName());
        setSize(860, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        JLabel header = new JLabel(admin.getRole() + ": " + admin.getName() + "  |  ID: " + admin.getId());
        header.setFont(new Font("SansSerif", Font.BOLD, 15));

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton addStudentBtn = new JButton("Add Student");
        JButton addInstBtn = new JButton("Add Instructor");
        JButton saveFileBtn = new JButton("Save Courses to File");
        JButton logoutBtn = new JButton("Logout");

        addStudentBtn.addActionListener(e -> handleAddStudent());
        addInstBtn.addActionListener(e -> handleAddInstructor());
        saveFileBtn.addActionListener(e -> handleSaveToFile());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(system);
        });

        topButtons.add(addStudentBtn);
        topButtons.add(addInstBtn);
        topButtons.add(saveFileBtn);
        topButtons.add(logoutBtn);

        topBar.add(header, BorderLayout.WEST);
        topBar.add(topButtons, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center: All Courses Table
        courseTableModel = new DefaultTableModel(
                new String[]{"Code", "Title", "Credit Hours", "Instructor", "Assessments", "Total Max Mark"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        courseTable = new JTable(courseTableModel);
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                codeField.setText(String.valueOf(courseTableModel.getValueAt(row, 0)));
                titleField.setText(String.valueOf(courseTableModel.getValueAt(row, 1)));
                hoursField.setText(String.valueOf(courseTableModel.getValueAt(row, 2)));
            }
        });

        JScrollPane tableScroll = new JScrollPane(courseTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("All Courses"));
        add(tableScroll, BorderLayout.CENTER);

        // Bottom Controls
        JPanel bottom = new JPanel(new GridLayout(2, 1, 6, 6));
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));

        // Row 1: Add / Edit / Delete Course
        JPanel courseRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        courseRow.setBorder(BorderFactory.createTitledBorder("Manage Courses"));
        codeField = new JTextField(8);
        titleField = new JTextField(16);
        hoursField = new JTextField(4);

        JButton addBtn = new JButton("Add Course");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete Course");
        JButton addAssessBtn = new JButton("Add Assessment");

        addBtn.addActionListener(e -> handleAddCourse());
        editBtn.addActionListener(e -> handleEditCourse());
        deleteBtn.addActionListener(e -> handleDeleteCourse());
        addAssessBtn.addActionListener(e -> handleAddAssessment());

        courseRow.add(new JLabel("Code:"));
        courseRow.add(codeField);
        courseRow.add(new JLabel("Title:"));
        courseRow.add(titleField);
        courseRow.add(new JLabel("CH:"));
        courseRow.add(hoursField);
        courseRow.add(addBtn);
        courseRow.add(editBtn);
        courseRow.add(deleteBtn);
        courseRow.add(addAssessBtn);

        // Row 2: Assign Instructor to Course
        JPanel assignRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        assignRow.setBorder(BorderFactory.createTitledBorder("Assign Instructor (to Course Code above)"));
        instructorCombo = new JComboBox<>();
        instructorCombo.setPreferredSize(new Dimension(220, 26));
        JButton assignBtn = new JButton("Assign Instructor");
        assignBtn.addActionListener(e -> handleAssignInstructor());

        assignRow.add(new JLabel("Select Instructor:"));
        assignRow.add(instructorCombo);
        assignRow.add(assignBtn);

        bottom.add(courseRow);
        bottom.add(assignRow);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
        setVisible(true);
    }

    private void refreshData() {
        courseTableModel.setRowCount(0);
        for (Course c : system.getAllCourses()) {
            String inst = (c.getInstructor() != null)
                    ? c.getInstructor().getId() + " - " + c.getInstructor().getName()
                    : "Unassigned";
            courseTableModel.addRow(new Object[]{
                    c.getCourseCode(),
                    c.getTitle(),
                    c.getCreditHours(),
                    inst,
                    c.getAssessments().size(),
                    c.getTotalMaxMark()
            });
        }

        instructorCombo.removeAllItems();
        for (Instructor inst : system.getAllInstructors()) {
            instructorCombo.addItem(inst.getId() + " - " + inst.getName());
        }
    }

    private void handleAddCourse() {
        try {
            String code = codeField.getText().trim();
            String title = titleField.getText().trim();
            int hours = Integer.parseInt(hoursField.getText().trim());
            if (code.isEmpty() || title.isEmpty()) {
                showError("Course code and title cannot be empty.");
                return;
            }
            system.addCourse(code, title, hours);
            refreshData();
            JOptionPane.showMessageDialog(this, "Course added successfully!");
        } catch (NumberFormatException ex) {
            showError("Credit hours must be a whole number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleEditCourse() {
        try {
            String code = codeField.getText().trim();
            String title = titleField.getText().trim();
            int hours = Integer.parseInt(hoursField.getText().trim());
            system.editCourse(code, title, hours);
            refreshData();
            JOptionPane.showMessageDialog(this, "Course updated successfully!");
        } catch (NumberFormatException ex) {
            showError("Credit hours must be a whole number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeleteCourse() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) {
            showError("Select a course or enter its code to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete course " + code.toUpperCase() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            system.deleteCourse(code);
            codeField.setText("");
            titleField.setText("");
            hoursField.setText("");
            refreshData();
            JOptionPane.showMessageDialog(this, "Course deleted.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddAssessment() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) {
            showError("Select a course first.");
            return;
        }
        JTextField nameF = new JTextField();
        JComboBox<AssessmentType> typeBox = new JComboBox<>(AssessmentType.values());
        JTextField maxF = new JTextField();

        Object[] fields = {"Assessment Name:", nameF, "Type:", typeBox, "Max Mark:", maxF};
        int res = JOptionPane.showConfirmDialog(this, fields, "Add Assessment to " + code, JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            Course c = system.getCourse(code);
            c.addAssessment(nameF.getText().trim(), (AssessmentType) typeBox.getSelectedItem(),
                    Double.parseDouble(maxF.getText().trim()));
            refreshData();
            JOptionPane.showMessageDialog(this, "Assessment added to " + c.getCourseCode());
        } catch (NumberFormatException ex) {
            showError("Max mark must be a valid number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAssignInstructor() {
        String code = codeField.getText().trim();
        Object selectedInst = instructorCombo.getSelectedItem();
        if (code.isEmpty() || selectedInst == null) {
            showError("Select both a course and an instructor.");
            return;
        }
        String instId = selectedInst.toString().split(" - ")[0];
        try {
            system.assignInstructor(code, instId);
            refreshData();
            JOptionPane.showMessageDialog(this, "Instructor assigned successfully!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSaveToFile() {
        try {
            String fileName = "courses_info.csv";
            system.saveCoursesToFile(fileName);
            JOptionPane.showMessageDialog(this, "All courses saved to disk successfully!\nFile: " + fileName);
        } catch (Exception ex) {
            showError("Failed to save file: " + ex.getMessage());
        }
    }

    private void handleAddStudent() {
        JTextField idF = new JTextField();
        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JTextField phoneF = new JTextField();
        Object[] fields = {"ID (e.g., S11):", idF, "Name:", nameF, "Email:", emailF, "Phone:", phoneF};
        if (JOptionPane.showConfirmDialog(this, fields, "Add New Student", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
            return;
        try {
            system.addStudent(idF.getText().trim(), nameF.getText().trim(), emailF.getText().trim(), phoneF.getText().trim());
            JOptionPane.showMessageDialog(this, "Student added! They can now login with ID: " + idF.getText().trim());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddInstructor() {
        JTextField idF = new JTextField();
        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JTextField phoneF = new JTextField();
        JTextField titleF = new JTextField();
        JTextField deptF = new JTextField();
        Object[] fields = {"ID (e.g., I4):", idF, "Name:", nameF, "Email:", emailF,
                "Phone:", phoneF, "Academic Title:", titleF, "Department:", deptF};
        if (JOptionPane.showConfirmDialog(this, fields, "Add New Instructor", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
            return;
        try {
            system.addInstructor(idF.getText().trim(), nameF.getText().trim(), emailF.getText().trim(),
                    phoneF.getText().trim(), titleF.getText().trim(), deptF.getText().trim());
            refreshData();
            JOptionPane.showMessageDialog(this, "Instructor added! They can now login with ID: " + idF.getText().trim());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}