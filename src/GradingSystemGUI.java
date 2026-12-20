import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class GradingSystemGUI extends JFrame {

    private final GradingSystem system = new GradingSystem();
    private final Administrator admin = new Administrator("ADM1", "System Admin", "admin@university.edu", "01000000000");
    // Local lists for JTable display (since GradingSystem only exposes getAllCourses())
    private final List<Student> studentList = new ArrayList<>();
    private final List<Instructor> instructorList = new ArrayList<>();

    // --- Students Tab ---
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private JTextField sIdField, sNameField, sEmailField, sPhoneField;

    // --- Instructors Tab ---
    private DefaultTableModel instructorTableModel;
    private JTable instructorTable;
    private JTextField iIdField, iNameField, iEmailField, iPhoneField, iTitleField, iDeptField;

    // --- Courses Tab ---
    private DefaultTableModel courseTableModel;
    private JTable courseTable;
    private JTextField cCodeField, cTitleField, cHoursField;
    private JComboBox<String> assignInstructorCombo;
    private JTextField aNameField, aMaxMarkField;
    private JComboBox<AssessmentType> aTypeCombo;
    private JTextArea courseAssessmentsArea;

    // --- Enroll & Grades Tab ---
    private DefaultTableModel enrollTableModel;
    private JTable enrollTable;
    private JComboBox<String> enrollStudentCombo, enrollCourseCombo;
    private JComboBox<String> gradeStudentCombo, gradeCourseCombo, gradeAssessmentCombo;
    private JTextField markField, overrideTotalField;

    // --- Reports Tab ---
    private JComboBox<String> reportStudentCombo, reportCourseCombo;
    private JTextField topNField;
    private JTextArea reportArea;

    public GradingSystemGUI() {
        new LinkedHashMap<>();
        setTitle("Student Grading System");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Simple top header showing the single Administrator
        JLabel header = new JLabel(
                "  Student Grading System  |  " + admin.getRole() + ": " + admin.getName() + " (" + admin.getId() + ")"
        );
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", createStudentsPanel());
        tabs.addTab("Instructors", createInstructorsPanel());
        tabs.addTab("Courses", createCoursesPanel());
        tabs.addTab("Enroll & Grades", createEnrollAndGradesPanel());
        tabs.addTab("Reports", createReportsPanel());
        add(tabs, BorderLayout.CENTER);

        seedSampleData();
        refreshAll();
    }

    // ==================== 1. STUDENTS TAB ====================
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        studentTableModel = createReadOnlyModel("ID", "Name", "Email", "Phone", "Courses", "Total Marks");
        studentTable = new JTable(studentTableModel);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                sIdField.setText(String.valueOf(studentTableModel.getValueAt(row, 0)));
                sNameField.setText(String.valueOf(studentTableModel.getValueAt(row, 1)));
                sEmailField.setText(String.valueOf(studentTableModel.getValueAt(row, 2)));
                sPhoneField.setText(String.valueOf(studentTableModel.getValueAt(row, 3)));
            }
        });
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Student Info"));
        sIdField = new JTextField();
        sNameField = new JTextField();
        sEmailField = new JTextField();
        sPhoneField = new JTextField();

        form.add(new JLabel("ID:"));
        form.add(sIdField);
        form.add(new JLabel("Name:"));
        form.add(sNameField);
        form.add(new JLabel("Email:"));
        form.add(sEmailField);
        form.add(new JLabel("Phone:"));
        form.add(sPhoneField);

        JButton addBtn = new JButton("Add Student");
        JButton editBtn = new JButton("Edit Selected");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> handleAddStudent());
        editBtn.addActionListener(e -> handleEditStudent());
        clearBtn.addActionListener(e -> {
            sIdField.setText("");
            sNameField.setText("");
            sEmailField.setText("");
            sPhoneField.setText("");
            studentTable.clearSelection();
        });

        form.add(addBtn);
        form.add(editBtn);
        form.add(clearBtn);
        form.add(new JLabel());

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void handleAddStudent() {
        try {
            String id = requireText(sIdField, "Student ID");
            String name = requireText(sNameField, "Name");
            String email = sEmailField.getText().trim();
            String phone = sPhoneField.getText().trim();

            Student s = system.addStudent(id, name, email, phone);
            studentList.add(s);
            refreshAll();
            showInfo("Student added.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleEditStudent() {
        try {
            String id = requireText(sIdField, "Student ID");
            String name = requireText(sNameField, "Name");
            String email = sEmailField.getText().trim();
            String phone = sPhoneField.getText().trim();

            system.editStudent(id, name, email, phone);
            refreshAll();
            showInfo("Student updated.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== 2. INSTRUCTORS TAB ====================
    private JPanel createInstructorsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        instructorTableModel = createReadOnlyModel("ID", "Name", "Email", "Phone", "Title", "Department", "Courses");
        instructorTable = new JTable(instructorTableModel);
        instructorTable.getSelectionModel().addListSelectionListener(e -> {
            int row = instructorTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                iIdField.setText(String.valueOf(instructorTableModel.getValueAt(row, 0)));
                iNameField.setText(String.valueOf(instructorTableModel.getValueAt(row, 1)));
                iEmailField.setText(String.valueOf(instructorTableModel.getValueAt(row, 2)));
                iPhoneField.setText(String.valueOf(instructorTableModel.getValueAt(row, 3)));
                iTitleField.setText(String.valueOf(instructorTableModel.getValueAt(row, 4)));
                iDeptField.setText(String.valueOf(instructorTableModel.getValueAt(row, 5)));
            }
        });
        panel.add(new JScrollPane(instructorTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(4, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Instructor Info"));
        iIdField = new JTextField();
        iNameField = new JTextField();
        iEmailField = new JTextField();
        iPhoneField = new JTextField();
        iTitleField = new JTextField();
        iDeptField = new JTextField();

        form.add(new JLabel("ID:"));
        form.add(iIdField);
        form.add(new JLabel("Name:"));
        form.add(iNameField);
        form.add(new JLabel("Email:"));
        form.add(iEmailField);
        form.add(new JLabel("Phone:"));
        form.add(iPhoneField);
        form.add(new JLabel("Title:"));
        form.add(iTitleField);
        form.add(new JLabel("Department:"));
        form.add(iDeptField);

        JButton addBtn = new JButton("Add Instructor");
        JButton editBtn = new JButton("Edit Selected");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> handleAddInstructor());
        editBtn.addActionListener(e -> handleEditInstructor());
        clearBtn.addActionListener(e -> {
            iIdField.setText("");
            iNameField.setText("");
            iEmailField.setText("");
            iPhoneField.setText("");
            iTitleField.setText("");
            iDeptField.setText("");
            instructorTable.clearSelection();
        });

        form.add(addBtn);
        form.add(editBtn);
        form.add(clearBtn);
        form.add(new JLabel());

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void handleAddInstructor() {
        try {
            String id = requireText(iIdField, "Instructor ID");
            String name = requireText(iNameField, "Name");
            String email = iEmailField.getText().trim();
            String phone = iPhoneField.getText().trim();
            String title = iTitleField.getText().trim();
            String dept = iDeptField.getText().trim();

            Instructor inst = system.addInstructor(id, name, email, phone, title, dept);
            instructorList.add(inst);
            refreshAll();
            showInfo("Instructor added.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleEditInstructor() {
        try {
            String id = requireText(iIdField, "Instructor ID");
            String name = requireText(iNameField, "Name");
            String email = iEmailField.getText().trim();
            String phone = iPhoneField.getText().trim();
            String title = iTitleField.getText().trim();
            String dept = iDeptField.getText().trim();

            system.editInstructor(id, name, email, phone, title, dept);
            refreshAll();
            showInfo("Instructor updated.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== 3. COURSES TAB ====================
    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        courseTableModel = createReadOnlyModel("Code", "Title", "Credit Hours", "Instructor", "Total Max Mark");
        courseTable = new JTable(courseTableModel);
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            int row = courseTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                String code = String.valueOf(courseTableModel.getValueAt(row, 0));
                cCodeField.setText(code);
                cTitleField.setText(String.valueOf(courseTableModel.getValueAt(row, 1)));
                cHoursField.setText(String.valueOf(courseTableModel.getValueAt(row, 2)));
                showCourseAssessments(code);
            }
        });

        courseAssessmentsArea = new JTextArea(4, 30);
        courseAssessmentsArea.setEditable(false);
        courseAssessmentsArea.setBorder(BorderFactory.createTitledBorder("Assessments for Selected Course"));

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(courseAssessmentsArea), BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(3, 1, 6, 6));

        // Course CRUD row
        JPanel courseRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        courseRow.setBorder(BorderFactory.createTitledBorder("Course Info"));
        cCodeField = new JTextField(8);
        cTitleField = new JTextField(16);
        cHoursField = new JTextField(4);
        JButton addCourseBtn = new JButton("Add");
        JButton editCourseBtn = new JButton("Edit");
        JButton delCourseBtn = new JButton("Delete");

        addCourseBtn.addActionListener(e -> handleAddCourse());
        editCourseBtn.addActionListener(e -> handleEditCourse());
        delCourseBtn.addActionListener(e -> handleDeleteCourse());

        courseRow.add(new JLabel("Code:"));
        courseRow.add(cCodeField);
        courseRow.add(new JLabel("Title:"));
        courseRow.add(cTitleField);
        courseRow.add(new JLabel("CH:"));
        courseRow.add(cHoursField);
        courseRow.add(addCourseBtn);
        courseRow.add(editCourseBtn);
        courseRow.add(delCourseBtn);

        // Assign Instructor row
        JPanel assignRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        assignRow.setBorder(BorderFactory.createTitledBorder("Assign Instructor (to Course Code above)"));
        assignInstructorCombo = new JComboBox<>();
        assignInstructorCombo.setPreferredSize(new Dimension(140, 25));
        JButton assignBtn = new JButton("Assign Instructor");
        assignBtn.addActionListener(e -> handleAssignInstructor());

        assignRow.add(new JLabel("Instructor ID:"));
        assignRow.add(assignInstructorCombo);
        assignRow.add(assignBtn);

        // Add Assessment row
        JPanel assessmentRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        assessmentRow.setBorder(BorderFactory.createTitledBorder("Add Assessment (to Course Code above)"));
        aNameField = new JTextField(12);
        aTypeCombo = new JComboBox<>(AssessmentType.values());
        aMaxMarkField = new JTextField(5);
        JButton addAssessBtn = new JButton("Add Assessment");
        addAssessBtn.addActionListener(e -> handleAddAssessment());

        assessmentRow.add(new JLabel("Name:"));
        assessmentRow.add(aNameField);
        assessmentRow.add(new JLabel("Type:"));
        assessmentRow.add(aTypeCombo);
        assessmentRow.add(new JLabel("Max:"));
        assessmentRow.add(aMaxMarkField);
        assessmentRow.add(addAssessBtn);

        bottom.add(courseRow);
        bottom.add(assignRow);
        bottom.add(assessmentRow);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void handleAddCourse() {
        try {
            String code = requireText(cCodeField, "Course Code");
            String title = requireText(cTitleField, "Course Title");
            int hours = parsePositiveInt(cHoursField, "Credit Hours");

            system.addCourse(code, title, hours);
            refreshAll();
            showInfo("Course added.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleEditCourse() {
        try {
            String code = requireText(cCodeField, "Course Code");
            String title = requireText(cTitleField, "Course Title");
            int hours = parsePositiveInt(cHoursField, "Credit Hours");

            system.editCourse(code, title, hours);
            refreshAll();
            showInfo("Course updated.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeleteCourse() {
        try {
            String code = requireText(cCodeField, "Course Code");
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Delete course " + code.toUpperCase() + " and its enrollments?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            system.deleteCourse(code);
            courseAssessmentsArea.setText("");
            refreshAll();
            showInfo("Course deleted.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAssignInstructor() {
        try {
            String code = requireText(cCodeField, "Course Code");
            String instId = getSelected(assignInstructorCombo);
            if (instId == null) {
                showError("Please add/select an instructor first.");
                return;
            }
            system.assignInstructor(code, instId);
            refreshAll();
            showInfo("Instructor assigned.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddAssessment() {
        try {
            String code = requireText(cCodeField, "Course Code");
            Course course = system.getCourse(code);
            String name = requireText(aNameField, "Assessment Name");
            AssessmentType type = (AssessmentType) aTypeCombo.getSelectedItem();
            double maxMark = parseDouble(aMaxMarkField, "Max Mark");

            course.addAssessment(name, type, maxMark);
            aNameField.setText("");
            aMaxMarkField.setText("");
            refreshAll();
            showCourseAssessments(course.getCourseCode());
            showInfo("Assessment added.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showCourseAssessments(String courseCode) {
        try {
            Course c = system.getCourse(courseCode);
            StringBuilder sb = new StringBuilder();
            if (c.getAssessments().isEmpty()) {
                sb.append("No assessments added yet for ").append(c.getCourseCode()).append(".");
            } else {
                for (Assessment a : c.getAssessments()) {
                    sb.append("- ").append(a).append("\n");
                }
                sb.append("Total Max Mark: ").append(c.getTotalMaxMark());
            }
            courseAssessmentsArea.setText(sb.toString());
        } catch (CourseNotFoundException ex) {
            courseAssessmentsArea.setText("");
        }
    }

    // ==================== 4. ENROLL & GRADES TAB ====================
    private JPanel createEnrollAndGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        enrollTableModel = createReadOnlyModel("Student ID", "Student Name", "Course", "Total", "Max", "%", "Grade", "Passed");
        enrollTable = new JTable(enrollTableModel);
        enrollTable.getSelectionModel().addListSelectionListener(e -> {
            int row = enrollTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                String sId = String.valueOf(enrollTableModel.getValueAt(row, 0));
                String cCode = String.valueOf(enrollTableModel.getValueAt(row, 2));
                enrollStudentCombo.setSelectedItem(sId);
                enrollCourseCombo.setSelectedItem(cCode);
                gradeStudentCombo.setSelectedItem(sId);
                gradeCourseCombo.setSelectedItem(cCode);
            }
        });
        panel.add(new JScrollPane(enrollTable), BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(3, 1, 6, 6));

        // Enrollment row
        JPanel enrollRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        enrollRow.setBorder(BorderFactory.createTitledBorder("Enrollment"));
        enrollStudentCombo = new JComboBox<>();
        enrollCourseCombo = new JComboBox<>();
        enrollStudentCombo.setPreferredSize(new Dimension(110, 25));
        enrollCourseCombo.setPreferredSize(new Dimension(110, 25));
        JButton enrollBtn = new JButton("Enroll");
        JButton withdrawBtn = new JButton("Withdraw");

        enrollBtn.addActionListener(e -> handleEnroll());
        withdrawBtn.addActionListener(e -> handleWithdraw());

        enrollRow.add(new JLabel("Student:"));
        enrollRow.add(enrollStudentCombo);
        enrollRow.add(new JLabel("Course:"));
        enrollRow.add(enrollCourseCombo);
        enrollRow.add(enrollBtn);
        enrollRow.add(withdrawBtn);

        // Record assessment mark row
        JPanel gradeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        gradeRow.setBorder(BorderFactory.createTitledBorder("Record Assessment Mark"));
        gradeStudentCombo = new JComboBox<>();
        gradeCourseCombo = new JComboBox<>();
        gradeAssessmentCombo = new JComboBox<>();
        gradeStudentCombo.setPreferredSize(new Dimension(100, 25));
        gradeCourseCombo.setPreferredSize(new Dimension(100, 25));
        gradeAssessmentCombo.setPreferredSize(new Dimension(130, 25));
        markField = new JTextField(5);
        JButton saveMarkBtn = new JButton("Save Mark");

        gradeCourseCombo.addActionListener(e -> refreshGradeAssessmentCombo());
        saveMarkBtn.addActionListener(e -> handleRecordAssessmentMark());

        gradeRow.add(new JLabel("Student:"));
        gradeRow.add(gradeStudentCombo);
        gradeRow.add(new JLabel("Course:"));
        gradeRow.add(gradeCourseCombo);
        gradeRow.add(new JLabel("Assessment:"));
        gradeRow.add(gradeAssessmentCombo);
        gradeRow.add(new JLabel("Mark:"));
        gradeRow.add(markField);
        gradeRow.add(saveMarkBtn);

        // Override total row
        JPanel overrideRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        overrideRow.setBorder(BorderFactory.createTitledBorder("Override Total Mark (uses Student & Course above)"));
        overrideTotalField = new JTextField(6);
        JButton saveOverrideBtn = new JButton("Save Override Total");
        saveOverrideBtn.addActionListener(e -> handleRecordOverrideTotal());

        overrideRow.add(new JLabel("Total Mark:"));
        overrideRow.add(overrideTotalField);
        overrideRow.add(saveOverrideBtn);

        controls.add(enrollRow);
        controls.add(gradeRow);
        controls.add(overrideRow);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private void handleEnroll() {
        try {
            String sId = getSelected(enrollStudentCombo);
            String cCode = getSelected(enrollCourseCombo);
            if (sId == null || cCode == null) {
                showError("Select both a student and a course.");
                return;
            }
            system.enrollStudent(sId, cCode);
            refreshAll();
            showInfo("Student enrolled.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleWithdraw() {
        try {
            String sId = getSelected(enrollStudentCombo);
            String cCode = getSelected(enrollCourseCombo);
            if (sId == null || cCode == null) {
                showError("Select both a student and a course.");
                return;
            }
            system.withdrawStudent(sId, cCode);
            refreshAll();
            showInfo("Student withdrawn.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleRecordAssessmentMark() {
        try {
            String sId = getSelected(gradeStudentCombo);
            String cCode = getSelected(gradeCourseCombo);
            String assessName = getSelected(gradeAssessmentCombo);
            if (sId == null || cCode == null || assessName == null) {
                showError("Select student, course, and assessment.");
                return;
            }
            double mark = parseDouble(markField, "Mark");
            system.recordMark(sId, cCode, assessName, mark);
            markField.setText("");
            refreshAll();
            showInfo("Mark saved.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleRecordOverrideTotal() {
        try {
            String sId = getSelected(gradeStudentCombo);
            String cCode = getSelected(gradeCourseCombo);
            if (sId == null || cCode == null) {
                showError("Select both a student and a course.");
                return;
            }
            double total = parseDouble(overrideTotalField, "Total Mark");
            system.recordMark(sId, cCode, total);
            overrideTotalField.setText("");
            refreshAll();
            showInfo("Override total saved.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== 5. REPORTS TAB ====================
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        reportStudentCombo = new JComboBox<>();
        reportCourseCombo = new JComboBox<>();
        reportStudentCombo.setPreferredSize(new Dimension(100, 25));
        reportCourseCombo.setPreferredSize(new Dimension(100, 25));
        topNField = new JTextField("3", 3);

        JButton transcriptBtn = new JButton("Transcript");
        JButton statsBtn = new JButton("Course Stats");
        JButton topBtn = new JButton("Top N");
        JButton riskBtn = new JButton("At Risk");

        transcriptBtn.addActionListener(e -> {
            try {
                String sId = getSelected(reportStudentCombo);
                if (sId == null) { showError("Select a student."); return; }
                reportArea.setText(system.getStudentTranscript(sId));
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        statsBtn.addActionListener(e -> {
            try {
                String cCode = getSelected(reportCourseCombo);
                if (cCode == null) { showError("Select a course."); return; }
                reportArea.setText(system.getCourseStatistics(cCode));
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        topBtn.addActionListener(e -> {
                    try {
                        String cCode = getSelected(reportCourseCombo);
                        if (cCode == null) { showError("Select a course."); return; }
                        int n = parsePositiveInt(topNField, "N");
                        List<Student> topStudents = system.getTopStudents(cCode, n);
                        StringBuilder sb = new StringBuilder("=== Top " + n + " Students in " + cCode + " ===\n");
                        if (topStudents.isEmpty()) {
                            sb.append("No students enrolled.");
                        } else {
                            for (int i = 0; i < topStudents.size(); i++) {
                                Student s = topStudents.get(i);
                                sb.append(i + 1).append(". ").append(s.getName())
                                  .append(" (").append(s.getId()).append(") - ")
                                  .append(String.format("%.2f", s.getCourseGrade(cCode))).append("\n");
                            }
                        }
                        reportArea.setText(sb.toString());
                    } catch (Exception ex) {
                        showError(ex.getMessage());
                    }
                });

        riskBtn.addActionListener(e -> {
            List<Student> atRisk = system.getStudentsAtRisk();
            StringBuilder sb = new StringBuilder("=== Students At Risk (<= 50%) ===\n");
            if (atRisk.isEmpty()) {
                sb.append("No students at risk.");
            } else {
                for (Student s : atRisk) {
                    sb.append("- ").append(s.getId()).append(" : ").append(s.getName()).append("\n");
                }
            }
            reportArea.setText(sb.toString());
        });

        top.add(new JLabel("Student:"));
        top.add(reportStudentCombo);
        top.add(transcriptBtn);
        top.add(new JLabel("Course:"));
        top.add(reportCourseCombo);
        top.add(statsBtn);
        top.add(new JLabel("N:"));
        top.add(topNField);
        top.add(topBtn);
        top.add(riskBtn);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return panel;
    }

    // ==================== REFRESH & HELPERS ====================
    private void refreshAll() {
        // 1. Students table
        studentTableModel.setRowCount(0);
        for (Student s : studentList) {
            studentTableModel.addRow(new Object[]{
                    s.getId(), s.getName(), s.getEmail(), s.getPhone(),
                    s.getEnrollments().size(), String.format("%.2f", s.getTotalGrades())
            });
        }

        // 2. Instructors table
        instructorTableModel.setRowCount(0);
        for (Instructor inst : instructorList) {
            instructorTableModel.addRow(new Object[]{
                    inst.getId(), inst.getName(), inst.getEmail(), inst.getPhone(),
                    inst.getAcademicTitle(), inst.getDepartment(), inst.getCoursesInstructor().size()
            });
        }

        // 3. Courses table
        courseTableModel.setRowCount(0);
        for (Course c : system.getAllCourses()) {
            String instName = (c.getInstructor() != null) ? c.getInstructor().getName() : "Unassigned";
            courseTableModel.addRow(new Object[]{
                    c.getCourseCode(), c.getTitle(), c.getCreditHours(), instName, c.getTotalMaxMark()
            });
        }

        // 4. Enrollments table
        enrollTableModel.setRowCount(0);
        for (Student s : studentList) {
            for (Enrollment e : s.getEnrollments()) {
                Course c = e.getCourse();
                enrollTableModel.addRow(new Object[]{
                        s.getId(), s.getName(), c.getCourseCode(),
                        String.format("%.2f", e.getTotalMark()),
                        String.format("%.2f", c.getTotalMaxMark()),
                        String.format("%.1f%%", e.getPercentage()),
                        e.getLetterGrade(),
                        e.isPassed() ? "Yes" : "No"
                });
            }
        }

        // 5. Combo boxes (preserve previous selections)
        refreshCombo(assignInstructorCombo, getInstructorIds());
        refreshCombo(enrollStudentCombo, getStudentIds());
        refreshCombo(gradeStudentCombo, getStudentIds());
        refreshCombo(reportStudentCombo, getStudentIds());

        List<String> courseCodes = getCourseCodes();
        refreshCombo(enrollCourseCombo, courseCodes);
        refreshCombo(gradeCourseCombo, courseCodes);
        refreshCombo(reportCourseCombo, courseCodes);
        refreshGradeAssessmentCombo();
    }

    private void refreshGradeAssessmentCombo() {
        String selectedAssess = getSelected(gradeAssessmentCombo);
        gradeAssessmentCombo.removeAllItems();
        String courseCode = getSelected(gradeCourseCombo);
        if (courseCode == null) return;
        try {
            Course c = system.getCourse(courseCode);
            for (Assessment a : c.getAssessments()) {
                gradeAssessmentCombo.addItem(a.getName());
            }
            if (selectedAssess != null) {
                gradeAssessmentCombo.setSelectedItem(selectedAssess);
            }
        } catch (CourseNotFoundException ignored) {
        }
    }

    private void refreshCombo(JComboBox<String> combo, List<String> items) {
        String prev = getSelected(combo);
        combo.removeAllItems();
        for (String item : items) {
            combo.addItem(item);
        }
        if (prev != null && items.contains(prev)) {
            combo.setSelectedItem(prev);
        }
    }

    private List<String> getStudentIds() {
        List<String> ids = new ArrayList<>();
        for (Student s : studentList) ids.add(s.getId());
        return ids;
    }

    private List<String> getInstructorIds() {
        List<String> ids = new ArrayList<>();
        for (Instructor inst : instructorList) ids.add(inst.getId());
        return ids;
    }

    private List<String> getCourseCodes() {
        List<String> codes = new ArrayList<>();
        for (Course c : system.getAllCourses()) codes.add(c.getCourseCode());
        return codes;
    }

    private DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private String getSelected(JComboBox<String> combo) {
        Object val = combo.getSelectedItem();
        return (val == null) ? null : val.toString();
    }

    private String requireText(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return text;
    }

    private int parsePositiveInt(JTextField field, String label) {
        try {
            int val = Integer.parseInt(requireText(field, label));
            if (val <= 0) throw new IllegalArgumentException(label + " must be greater than 0.");
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    private double parseDouble(JTextField field, String label) {
        try {
            return Double.parseDouble(requireText(field, label));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    // Optional sample data so you can test immediately on launch
    private void seedSampleData() {
        try {
            studentList.add(system.addStudent("S1", "Ahmed", "ahmed@cu.edu", "01011111111"));
            studentList.add(system.addStudent("S2", "Omar", "omar@cu.edu", "01022222222"));

            instructorList.add(system.addInstructor("I1", "Dr. Khaled", "khaled@cu.edu", "01111111111", "Professor", "SBME"));

            Course c1 = system.addCourse("SBEG107", "OOP in Java", 3);
            c1.addAssessment("Midterm", AssessmentType.EXAM, 30);
            c1.addAssessment("Project", AssessmentType.PROJECT, 20);
            c1.addAssessment("Final", AssessmentType.EXAM, 50);
            system.assignInstructor("SBEG107", "I1");

            Course c2 = system.addCourse("MATH101", "Calculus 1", 3);
            c2.addAssessment("Midterm", AssessmentType.EXAM, 40);
            c2.addAssessment("Final", AssessmentType.EXAM, 60);

            system.enrollStudent("S1", "SBEG107");
            system.enrollStudent("S2", "SBEG107");
            system.recordMark("S1", "SBEG107", "Midterm", 26);
            system.recordMark("S1", "SBEG107", "Project", 18);
            system.recordMark("S1", "SBEG107", "Final", 44);
            system.recordMark("S2", "SBEG107", "Midterm", 12);
        } catch (Exception ignored) {
        }
    }
}