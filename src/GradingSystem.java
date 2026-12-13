import java.util.ArrayList;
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
        // TODO: Throw IllegalArgumentException if id already exists in students, otherwise create Student, put in map, and return it
        return null;
    }

    public void editStudent(String id, String name, String email, String phone) throws StudentNotFoundException {
        // TODO: Retrieve student using getStudent(id) and update name, email, and phone
    }

    public Student getStudent(String id) throws StudentNotFoundException {
        // TODO: Look up student by id in students map; throw StudentNotFoundException if null
        return null;
    }

    // --- Instructor Management ---
    public Instructor addInstructor(String id, String name, String email, String phone,
                                    String academicTitle, String department) {
        // TODO: Throw IllegalArgumentException if id already exists in instructors, otherwise create Instructor, put in map, and return it
        return null;
    }

    public void editInstructor(String id, String name, String email, String phone,
                               String academicTitle, String department) {
        // TODO: Retrieve instructor using getInstructor(id) and update name, email, phone, academicTitle, and department
    }

    public Instructor getInstructor(String id) {
        // TODO: Look up instructor by id in instructors map; throw IllegalArgumentException if null
        return null;
    }

    // --- Course Management (Administrator) ---
    public Course addCourse(String courseCode, String title, int creditHours) {
        // TODO: Normalize courseCode (trim & uppercase), throw IllegalArgumentException if duplicate, create Course, put in map, and return it
        return null;
    }

    public void editCourse(String courseCode, String title, int creditHours) throws CourseNotFoundException {
        // TODO: Retrieve course using getCourse(courseCode) and update title and creditHours
    }

    public void deleteCourse(String courseCode) throws CourseNotFoundException {
        // TODO: Get course, unassign from its instructor (if any), remove matching enrollments from system & students, and remove from courses map
    }

    public void assignInstructor(String courseCode, String instructorId) throws CourseNotFoundException {
        // TODO: Get course and newInstructor; unassign oldInstructor if present, then link course and newInstructor on both sides
    }

    public Course getCourse(String courseCode) throws CourseNotFoundException {
        // TODO: Validate courseCode is not null, look up normalized key in courses map, and throw CourseNotFoundException if null
        return null;
    }

    public List<Course> getAllCourses() {
        // TODO: Return a new list containing all courses in the courses map
        return new ArrayList<>();
    }

    // --- Enrollment Management ---
    public Enrollment enrollStudent(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException {
        // TODO: Validate student and course exist, throw IllegalArgumentException if already enrolled, create Enrollment with LocalDate.now(), add to enrollments & student
        return null;
    }

    public void withdrawStudent(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException {
        // TODO: Validate student and course exist, find target Enrollment using findEnrollment, and remove it from enrollments & student
    }

    // --- Grading (Overloaded recordMark) ---
    public void recordMark(String studentId, String courseCode, String assessmentName, double mark)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException {
        // TODO: Validate student, course, enrollment, matching assessment name, and mark range (0 <= mark <= maxMark), then call enrollment.setMark
    }

    public void recordMark(String studentId, String courseCode, double overrideTotal)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException {
        // TODO: Validate student, course, enrollment, and overrideTotal range (0 <= overrideTotal <= maxPossible), then call enrollment.setOverrideTotal
    }

    // --- Queries & Analytics ---
    public List<Student> getStudentsInCourse(String courseCode) throws CourseNotFoundException {
        // TODO: Validate course exists, then collect and return all students enrolled in it
        return new ArrayList<>();
    }

    public String getStudentTranscript(String studentId) throws StudentNotFoundException {
        // TODO: Validate student exists, format and return transcript string with enrolled courses, marks, percentages, grades, pass status, and total grades
        return "";
    }

    public String getCourseStatistics(String courseCode) throws CourseNotFoundException {
        // TODO: Validate course exists, initialize highest & lowest with first enrollment's mark, compute average, pass rate, and grade distribution (A-F)
        return "";
    }

    public List<Student> getTopStudents(String courseCode, int n) throws CourseNotFoundException {
        // TODO: Validate course exists, sort course enrollments descending by total mark, and return top n students
        return new ArrayList<>();
    }

    public List<Student> getStudentsAtRisk() {
        // TODO: Loop through enrollments and return a list of distinct students with percentage <= 50.0
        return new ArrayList<>();
    }

    private Enrollment findEnrollment(String studentId, String courseCode) {
        // TODO: Search enrollments list for matching studentId and courseCode; throw IllegalArgumentException if not found
        return null;
    }
}