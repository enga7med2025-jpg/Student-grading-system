import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GradingSystem {
    private final Map<String, Student> students;
    private final Map<String, Instructor> instructors;
    private final Map<String, Course> courses;
    private final List<Enrollment> enrollments;

    public GradingSystem() {
        this.students = new LinkedHashMap<>();
        this.instructors = new LinkedHashMap<>();
        this.courses = new LinkedHashMap<>();
        this.enrollments = new ArrayList<>();
    }

    // --- Student Management ---
    public Student addStudent(String id, String name, String email, String phone) {
        if (students.containsKey(id)) {// Check if a student with the same ID already exists
            throw new IllegalArgumentException("Student with ID " + id + " already exists.");// Throw an exception if the student ID is already in use
        }
        Student student = new Student(id, name, email, phone);// Create a new Student object with the provided details
        students.put(student.getId(), student);
        return student;
    }

    public void editStudent(String id, String name, String email, String phone) throws StudentNotFoundException {
        Student student = getStudent(id);
        student.setName(name);
        student.setEmail(email);
        student.setPhone(phone);
    }

    public Student getStudent(String id) throws StudentNotFoundException {
        Student student = students.get(id);// Retrieve the student from the map using the provided ID
        if (student == null) {
            throw new StudentNotFoundException("Student with ID '" + id + "' was not found.");
        }
        return student;
    }

    // --- Instructor Management ---
    public Instructor addInstructor(String id, String name, String email, String phone,
                                    String academicTitle, String department) {
        if (instructors.containsKey(id)) {// Check if an instructor with the same ID already exists
            throw new IllegalArgumentException("Instructor with ID " + id + " already exists.");
        }
        Instructor instructor = new Instructor(id, name, email, phone, academicTitle, department);
        instructors.put(instructor.getId(), instructor);
        return instructor;
    }

    public void editInstructor(String id, String name, String email, String phone,
                               String academicTitle, String department) 
                               throws InstructorNotFoundException {
        if(!instructors.containsKey(id) || instructors.get(id) == null) {
            throw new InstructorNotFoundException("Instructor with ID '" + id + "' was not found.");
        }
        Instructor instructor = getInstructor(id);
        instructor.setName(name);
        instructor.setEmail(email);
        instructor.setPhone(phone);
        instructor.setAcademicTitle(academicTitle);
        instructor.setDepartment(department);
    }

    public Instructor getInstructor(String id) throws InstructorNotFoundException {
        Instructor instructor = instructors.get(id);
        if (instructor == null) {
            throw new InstructorNotFoundException("Instructor with ID '" + id + "' was not found.");
        }
        return instructor;
    }

    // --- Course Management (Administrator) ---
    public Course addCourse(String courseCode, String title, int creditHours) {
        String key = courseCode.trim().toUpperCase();
        if (key.isEmpty()) {// Check if the course code is empty after trimming whitespace
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        if (courses.containsKey(key)) {
            throw new IllegalArgumentException("Course " + key + " already exists.");
        }
        Course course = new Course(key, title, creditHours);// Create a new Course object with the provided details
        courses.put(key, course);// Add the course to the courses map using the uppercase course code as the key
        return course;
    }

    public void editCourse(String courseCode, String title, int creditHours) throws CourseNotFoundException {//exception if the course with the specified code does not exist
        Course course = getCourse(courseCode);
        course.setTitle(title);
        course.setCreditHours(creditHours);
    }

    public void deleteCourse(String courseCode) throws CourseNotFoundException {
        Course course = getCourse(courseCode);
        if (course.getInstructor() != null) {
            course.getInstructor().unassignCourseInternal(course.getCourseCode());
        }
        enrollments.removeIf(e -> {// Remove enrollments associated with the course being deleted
            if (e.getCourse().getCourseCode().equalsIgnoreCase(course.getCourseCode())) {
                e.getStudent().removeEnrollment(course.getCourseCode());
                return true;// Return true to indicate that this enrollment should be removed from the list
            }
            return false;
        });
        courses.remove(course.getCourseCode());
    }

    public void assignInstructor(String courseCode, String instructorId) throws CourseNotFoundException, InstructorNotFoundException {
        Course course = getCourse(courseCode);
        
        Instructor newInstructor = getInstructor(instructorId);

        Instructor oldInstructor = course.getInstructor();
        if (oldInstructor != null) {// If the course already has an instructor assigned, unassign the course from the old instructor
            oldInstructor.unassignCourseInternal(course.getCourseCode());
        }

        course.setInstructor(newInstructor);
        newInstructor.assignCourseInternal(course);
    }

    public Course getCourse(String courseCode) throws CourseNotFoundException {//returns the Course object associated with the provided course code. If the course does not exist, it throws a CourseNotFoundException.
        if (courseCode == null) {
            throw new CourseNotFoundException("Course code cannot be null.");
        }
        Course course = courses.get(courseCode.trim().toUpperCase());// Retrieve the course from the courses map using the uppercase course code as the key
        if (course == null) {
            throw new CourseNotFoundException("Course '" + courseCode + "' was not found.");
        }
        return course;
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(courses.values());
    }
        public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public List<Instructor> getAllInstructors() {
        return new ArrayList<>(instructors.values());
    }

    public List<Enrollment> getAllEnrollments() {
        return new ArrayList<>(enrollments);
    }

    // --- Enrollment Management ---
        public Enrollment enrollStudent(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException {
        return enrollStudent(studentId, courseCode, LocalDate.now());
    }

    public Enrollment enrollStudent(String studentId, String courseCode, LocalDate date)

            throws StudentNotFoundException, CourseNotFoundException {//exception if the student or course with the specified IDs does not exist
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);

        for (Enrollment e : enrollments) {// Check if the student is already enrolled in the course
            if (e.getStudent().getId().equals(student.getId())//thefirst condition checks if the student ID of the current enrollment matches the provided student ID,
                    && e.getCourse().getCourseCode().equals(course.getCourseCode())) {// and the second condition checks if the course code of the current enrollment matches the provided course code. If both conditions are true, it means that the student is already enrolled in that course, 
                throw new IllegalArgumentException("Student " + studentId + " is already enrolled in " + courseCode);//and an exception is thrown to indicate this.
            //لو طالب مسجل بالفعل في الكورس، سيتم رمي استثناء لإعلام المستخدم بذلك
            }
        }

        Enrollment enrollment = new Enrollment(student, course, date);
        enrollments.add(enrollment);// Add the new enrollment to the enrollments list
        student.addEnrollment(enrollment);// Add the enrollment to the student's list of enrollments
        return enrollment;
    }

    public void withdrawStudent(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException {
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);

        Enrollment target = findEnrollment(student.getId(), course.getCourseCode());
        enrollments.remove(target);
        student.removeEnrollment(course.getCourseCode());
    }

    // --- Grading (Overloaded recordMark) ---
    public void recordMark(String studentId, String courseCode, String assessmentName, double mark)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException {
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);
        Enrollment enrollment = findEnrollment(student.getId(), course.getCourseCode());

        Assessment matchedAssessment = null;//هيلف بيه عشان يحط فيه اسم الاسيسمنت
        for (Assessment a : course.getAssessments()) {
            if (a.getName().equalsIgnoreCase(assessmentName)) {
                matchedAssessment = a;//هنا بيحطه
                break;
            }
        }
        if (matchedAssessment == null) {//لو ملقاش الاسيسمنت في الكورس هيرمي استثناء
            throw new InvalidMarkException("Assessment '" + assessmentName + "' not found in course " + course.getCourseCode());
        }
        if (mark < 0 || mark > matchedAssessment.getMaxMark()) {
            throw new InvalidMarkException("Invalid mark " + mark + ". Must be between 0 and " + matchedAssessment.getMaxMark());
        }

        enrollment.setMark(matchedAssessment.getName(), mark);
    }

    public void recordMark(String studentId, String courseCode, double overrideTotal)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException {
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);
        Enrollment enrollment = findEnrollment(student.getId(), course.getCourseCode());

        double maxPossible;
        if (course.getTotalMaxMark() > 0) {
            maxPossible = course.getTotalMaxMark();
        } else {
            maxPossible = 100.0;
        }
        if (overrideTotal < 0 || overrideTotal > maxPossible) {
            throw new InvalidMarkException("Invalid total mark " + overrideTotal + ". Must be between 0 and " + maxPossible);
        }

        enrollment.setOverrideTotal(overrideTotal);
    }

    // --- Queries & Analytics ---
    public List<Student> getStudentsInCourse(String courseCode) throws CourseNotFoundException {//تستخدم في دوال تانية زي getCourseStatistics و getTopStudents عشان تجيب كل الطلاب المسجلين في الكورس المعين
        Course course = getCourse(courseCode);
        List<Student> result = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equals(course.getCourseCode())) {
                result.add(e.getStudent());
            }
        }
        return result;
    }

    public String getStudentTranscript(String studentId) throws StudentNotFoundException {
        Student student = getStudent(studentId);
        StringBuilder sb = new StringBuilder();//buffer to build the transcript string
        sb.append("========================================\n");
        sb.append("TRANSCRIPT: ").append(student.getName()).append(" (ID: ").append(student.getId()).append(")\n");
        sb.append("========================================\n");

        List<Enrollment> list = student.getEnrollments();
        if (list.isEmpty()) {
            sb.append("No courses registered.\n");
            return sb.toString();
        }

        for (Enrollment e : list) {
            Course c = e.getCourse();
            sb.append("- ").append(c.getCourseCode()).append(" (").append(c.getTitle()).append("): ")
              .append(String.format("%.2f / %.2f", e.getTotalMark(), c.getTotalMaxMark()))
              .append(" | ").append(String.format("%.1f%%", e.getPercentage()))
              .append(" | Grade: ").append(e.getLetterGrade())
              .append(" | Status: ").append(e.isPassed() ? "PASSED" : "FAILED").append("\n");
        }
        sb.append("Total Cumulative Marks: ").append(String.format("%.2f", student.getTotalGrades())).append("\n");//"%.2f" is used to format the total grades to two decimal places for better readability
        return sb.toString();
    }

    public String getCourseStatistics(String courseCode) throws CourseNotFoundException {
        Course course = getCourse(courseCode);
        List<Enrollment> courseEnrollments = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equals(course.getCourseCode())) {
                courseEnrollments.add(e);
            }
        }

        if (courseEnrollments.isEmpty()) {
            return "No students enrolled in " + course.getCourseCode() + ".";
        }

        double sum = 0.0;
        double highest = courseEnrollments.get(0).getTotalMark();
        double lowest = highest;
        int passedCount = 0;
        Map<String, Integer> dist = new LinkedHashMap<>();//
        dist.put("A", 0);
        dist.put("B", 0);
        dist.put("C", 0);
        dist.put("D", 0);
        dist.put("F", 0);

        for (Enrollment e : courseEnrollments) {
            double score = e.getTotalMark();
            sum += score;
            if (score > highest) highest = score;
            if (score < lowest) lowest = score;
            if (e.isPassed()) passedCount++;

            String grade = e.getLetterGrade();
            dist.put(grade, dist.getOrDefault(grade, 0) + 1);//هات عدد الطلاب اللي جابوا التقدير ده (ولو لسه مفيش اعتبرهم 0)، زود عليهم 1
        }

        double average = sum / courseEnrollments.size();
        double passRate = (passedCount * 100.0) / courseEnrollments.size();

        StringBuilder sb = new StringBuilder();
        sb.append("=== Statistics for ").append(course.getCourseCode()).append(" - ").append(course.getTitle()).append(" ===\n");
        sb.append("Enrolled Students : ").append(courseEnrollments.size()).append("\n");
        sb.append("Average Score     : ").append(String.format("%.2f", average)).append("\n");
        sb.append("Highest Score     : ").append(String.format("%.2f", highest)).append("\n");
        sb.append("Lowest Score      : ").append(String.format("%.2f", lowest)).append("\n");
        sb.append("Pass Rate         : ").append(String.format("%.1f%%", passRate)).append("\n");// Format the pass rate to one decimal place and append a percentage sign for clarity
        sb.append("Grade Distribution: ").append(dist).append("\n");
        return sb.toString();
    }

    public List<Student> getTopStudents(String courseCode, int n) throws CourseNotFoundException {
        Course course = getCourse(courseCode);
        List<Enrollment> courseEnrollments = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equals(course.getCourseCode())) {
                courseEnrollments.add(e);
            }
        }

        courseEnrollments.sort(Comparator.comparingDouble(Enrollment::getTotalMark).reversed());//comparator to sort the enrollments in descending order based on their total marks, so that the highest scoring students come first

        List<Student> top = new ArrayList<>();
        int limit = Math.min(Math.max(n, 0), courseEnrollments.size());
        for (int i = 0; i < limit; i++) {
            top.add(courseEnrollments.get(i).getStudent());
        }
        return top;
    }

    public List<Student> getStudentsAtRisk() {
        List<Student> atRisk = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getPercentage() <= 50.0 && !atRisk.contains(e.getStudent())) {
                atRisk.add(e.getStudent());
            }
        }
        return atRisk;
    }

    private Enrollment findEnrollment(String studentId, String courseCode) {//دي دالة مساعدة للبحث عن ال انرولمنت بتاع الطالب في الكورس المعين. لو مش موجودة هترمي استثناء
        for (Enrollment e : enrollments) {//بتستخدم في دوال تانية زي recordMark و withdrawStudent عشان تلاقي ال انرولمنت بتاع الطالب في الكورس المعين
            if (e.getStudent().getId().equals(studentId)
                    && e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Student " + studentId + " is not enrolled in course " + courseCode);
    }
}
