package service;

import exception.StudentNotFoundException;
import model.Student;
import repository.StudentRepository;
import validation.StudentValidator;
import validation.StudentValidator.ValidationResult;

import java.time.LocalDate;
import java.util.*;

public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public void addStudent(String studentId,
                           String firstName,
                           String lastName,
                           String ageRaw,
                           String email,
                           String course,
                           String contactNumber,
                           String enrollmentDate) {

        assertValid(StudentValidator.validateStudentId(studentId),            "Student ID");
        assertValid(StudentValidator.validateName(firstName, "First Name"),   "First Name");
        assertValid(StudentValidator.validateName(lastName,  "Last Name"),    "Last Name");
        assertValid(StudentValidator.validateAgeString(ageRaw),               "Age");
        assertValid(StudentValidator.validateEmail(email),                    "Email");
        assertValid(StudentValidator.validateCourse(course),                  "Course");
        assertValid(StudentValidator.validateContactNumber(contactNumber),    "Contact Number");
        assertValid(StudentValidator.validateEnrollmentDate(enrollmentDate),  "Enrollment Date");

        if (repository.existsById(studentId.trim())) {
            throw new IllegalArgumentException(
                    "A student with ID '" + studentId.trim().toUpperCase() +
                    "' already exists. Please use a unique Student ID.");
        }

        int       age  = Integer.parseInt(ageRaw.trim());
        LocalDate date = LocalDate.parse(enrollmentDate.trim());

        Student student = new Student(
                studentId.trim().toUpperCase(),
                capitalise(firstName.trim()),
                capitalise(lastName.trim()),
                age,
                email.trim().toLowerCase(),
                course.trim(),
                contactNumber.trim(),
                date);

        repository.save(student);
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student searchById(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        Student found = repository.findById(studentId.trim());
        if (found == null) {
            throw new StudentNotFoundException(studentId.trim());
        }
        return found;
    }

    public void updateStudent(String studentId,
                              String newFirstName,
                              String newLastName,
                              String newAgeRaw,
                              String newEmail,
                              String newCourse,
                              String newContact,
                              String newEnrollDate) {

        Student existing = searchById(studentId);

        String firstName = applyField(newFirstName, existing.getFirstName(),
                v -> StudentValidator.validateName(v, "First Name"));
        String lastName  = applyField(newLastName, existing.getLastName(),
                v -> StudentValidator.validateName(v, "Last Name"));

        int age = existing.getAge();
        if (!isBlank(newAgeRaw)) {
            assertValid(StudentValidator.validateAgeString(newAgeRaw), "Age");
            age = Integer.parseInt(newAgeRaw.trim());
        }

        String email   = applyField(newEmail,   existing.getEmail(),          StudentValidator::validateEmail);
        String course  = applyField(newCourse,  existing.getCourse(),         StudentValidator::validateCourse);
        String contact = applyField(newContact, existing.getContactNumber(),  StudentValidator::validateContactNumber);

        LocalDate date = existing.getEnrollmentDate();
        if (!isBlank(newEnrollDate)) {
            assertValid(StudentValidator.validateEnrollmentDate(newEnrollDate), "Enrollment Date");
            date = LocalDate.parse(newEnrollDate.trim());
        }

        Student updated = new Student(
                existing.getStudentId(),
                capitalise(firstName),
                capitalise(lastName),
                age,
                email.toLowerCase(),
                course,
                contact,
                date);

        repository.update(updated);
    }

    public void deleteStudent(String studentId) {
        searchById(studentId);
        repository.delete(studentId.trim());
    }

    public Map<String, Object> getStatistics() {
        List<Student> all = repository.findAll();
        Map<String, Object> stats = new LinkedHashMap<>();

        if (all.isEmpty()) {
            stats.put("totalStudents",   0);
            stats.put("averageAge",      0.0);
            stats.put("youngestAge",     0);
            stats.put("oldestAge",       0);
            stats.put("courseBreakdown", Collections.emptyMap());
            return stats;
        }

        int total   = all.size();
        int minAge  = Integer.MAX_VALUE;
        int maxAge  = Integer.MIN_VALUE;
        long ageSum = 0;
        Map<String, Integer> courseMap = new TreeMap<>();

        for (Student s : all) {
            int age = s.getAge();
            ageSum += age;
            if (age < minAge) minAge = age;
            if (age > maxAge) maxAge = age;
            courseMap.merge(s.getCourse(), 1, Integer::sum);
        }

        double avg = (double) ageSum / total;

        stats.put("totalStudents",   total);
        stats.put("averageAge",      avg);
        stats.put("youngestAge",     minAge);
        stats.put("oldestAge",       maxAge);
        stats.put("courseBreakdown", courseMap);
        return stats;
    }

    private static void assertValid(ValidationResult result, String field) {
        if (result.isInvalid()) {
            throw new IllegalArgumentException(result.getMessage());
        }
    }

    @FunctionalInterface
    private interface Validator {
        ValidationResult validate(String value);
    }

    private static String applyField(String newVal, String existing, Validator validator) {
        if (isBlank(newVal)) return existing;
        ValidationResult result = validator.validate(newVal.trim());
        if (result.isInvalid()) {
            throw new IllegalArgumentException(result.getMessage());
        }
        return newVal.trim();
    }

    private static String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        String[] words = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) sb.append(word.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
