public class InvalidMarkException extends Exception {// Custom exception class to handle invalid marks in the grading system
    public InvalidMarkException(String message) {// Constructor that takes a message and passes it to the superclass constructor
        super(message);// Call the superclass constructor with the provided message
    }
}
