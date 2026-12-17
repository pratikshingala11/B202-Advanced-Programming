package exception;

public class StudentNotFoundException extends RuntimeException {

    private final String studentId;

    public StudentNotFoundException(String studentId) {
        super("Student not found with ID: " + studentId);
        this.studentId = studentId;
    }

    public StudentNotFoundException(String message, String studentId) {
        super(message);
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }
}
