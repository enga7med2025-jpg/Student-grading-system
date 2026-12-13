public class CourseNotFoundException extends Exception {//يعمل استثناء مخصص للتعامل مع حالة عدم وجود الكورس في النظام
    public CourseNotFoundException(String message) {
        super(message);
    }
}