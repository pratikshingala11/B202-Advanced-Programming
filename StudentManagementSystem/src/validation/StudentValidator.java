package validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class StudentValidator {

    private static final Pattern STUDENT_ID_PATTERN =
            Pattern.compile("^STU\\d{4,}$", Pattern.CASE_INSENSITIVE);

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern CONTACT_PATTERN =
            Pattern.compile("^\\+?\\d{7,15}$");

    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[a-zA-Z][a-zA-Z\\s'\\-]{0,49}$");

    private static final Pattern FORBIDDEN_CHARS =
            Pattern.compile("[|\\r\\n]");

    private StudentValidator() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static ValidationResult validateStudentId(String id) {
        if (isBlank(id)) {
            return ValidationResult.fail("Student ID cannot be empty.");
        }
        if (!STUDENT_ID_PATTERN.matcher(id.trim()).matches()) {
            return ValidationResult.fail(
                    "Student ID must start with 'STU' followed by at least 4 digits (e.g. STU1001).");
        }
        if (containsForbiddenChars(id)) {
            return ValidationResult.fail("Student ID must not contain '|' or newline characters.");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateName(String name, String label) {
        if (isBlank(name)) {
            return ValidationResult.fail(label + " cannot be empty.");
        }
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            return ValidationResult.fail(
                    label + " must contain only letters, spaces, hyphens, or apostrophes, " +
                    "and must start with a letter (max 50 characters).");
        }
        if (containsForbiddenChars(name)) {
            return ValidationResult.fail(label + " must not contain '|' or newline characters.");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateAge(int age) {
        if (age < 16 || age > 100) {
            return ValidationResult.fail(
                    "Age must be between 16 and 100 (inclusive). Entered: " + age);
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateAgeString(String raw) {
        if (isBlank(raw)) {
            return ValidationResult.fail("Age cannot be empty.");
        }
        int parsed;
        try {
            parsed = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return ValidationResult.fail(
                    "Age must be a whole number (e.g. 22). Entered: '" + raw.trim() + "'");
        }
        return validateAge(parsed);
    }

    public static ValidationResult validateEmail(String email) {
        if (isBlank(email)) {
            return ValidationResult.fail("Email address cannot be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return ValidationResult.fail(
                    "Invalid email address. Expected format: user@example.com");
        }
        if (containsForbiddenChars(email)) {
            return ValidationResult.fail("Email must not contain '|' or newline characters.");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateCourse(String course) {
        if (isBlank(course)) {
            return ValidationResult.fail("Course name cannot be empty.");
        }
        if (course.trim().length() > 100) {
            return ValidationResult.fail("Course name must not exceed 100 characters.");
        }
        if (containsForbiddenChars(course)) {
            return ValidationResult.fail("Course name must not contain '|' or newline characters.");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateContactNumber(String contact) {
        if (isBlank(contact)) {
            return ValidationResult.fail("Contact number cannot be empty.");
        }
        if (!CONTACT_PATTERN.matcher(contact.trim()).matches()) {
            return ValidationResult.fail(
                    "Contact number must have 7-15 digits with an optional leading '+'. " +
                    "No spaces or dashes (e.g. +919876543210 or 9876543210).");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateEnrollmentDate(String raw) {
        if (isBlank(raw)) {
            return ValidationResult.fail("Enrollment date cannot be empty.");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return ValidationResult.fail(
                    "Invalid date format. Expected YYYY-MM-DD (e.g. 2026-10-31). Entered: '" +
                    raw.trim() + "'");
        }
        if (date.isAfter(LocalDate.now())) {
            return ValidationResult.fail(
                    "Enrollment date cannot be in the future. Entered: " + date);
        }
        return ValidationResult.ok();
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean containsForbiddenChars(String s) {
        return FORBIDDEN_CHARS.matcher(s).find();
    }

    public static final class ValidationResult {

        private final boolean valid;
        private final String  message;

        private ValidationResult(boolean valid, String message) {
            this.valid   = valid;
            this.message = message;
        }

        public static ValidationResult ok() {
            return new ValidationResult(true, "");
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid()    { return valid;   }
        public boolean isInvalid()  { return !valid;  }
        public String  getMessage() { return message; }
    }
}
