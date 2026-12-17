package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Student extends Person {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final String    studentId;
    private       String    email;
    private       String    course;
    private       LocalDate enrollmentDate;

    public Student(String studentId,
                   String firstName,
                   String lastName,
                   int    age,
                   String email,
                   String course,
                   String contactNumber,
                   LocalDate enrollmentDate) {
        super(firstName, lastName, age, contactNumber);
        this.studentId      = studentId;
        this.email          = email;
        this.course         = course;
        this.enrollmentDate = enrollmentDate;
    }

    @Override
    public void displayDetails() {
        String sep = "============================================";
        System.out.println(sep);
        System.out.printf("  Student ID      : %s%n", studentId);
        System.out.printf("  First Name      : %s%n", getFirstName());
        System.out.printf("  Last Name       : %s%n", getLastName());
        System.out.printf("  Full Name       : %s%n", getFullName());
        System.out.printf("  Age             : %d%n", getAge());
        System.out.printf("  Email           : %s%n", email);
        System.out.printf("  Course          : %s%n", course);
        System.out.printf("  Contact Number  : %s%n", getContactNumber());
        System.out.printf("  Enrollment Date : %s%n",
                enrollmentDate != null ? enrollmentDate.format(DATE_FORMATTER) : "N/A");
        System.out.println(sep);
    }

    @Override
    public String toString() {
        return studentId + "|" +
               getFirstName() + "|" +
               getLastName()  + "|" +
               getAge()       + "|" +
               email          + "|" +
               course         + "|" +
               getContactNumber() + "|" +
               (enrollmentDate != null ? enrollmentDate.format(DATE_FORMATTER) : "");
    }

    public String    getStudentId()      { return studentId;      }
    public String    getEmail()          { return email;          }
    public String    getCourse()         { return course;         }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }

    public void setEmail(String email)                      { this.email          = email;          }
    public void setCourse(String course)                    { this.course         = course;         }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
}
