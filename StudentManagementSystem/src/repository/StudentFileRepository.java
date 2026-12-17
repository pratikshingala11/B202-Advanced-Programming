package repository;

import model.Student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StudentFileRepository implements StudentRepository {

    private static final int    FIELD_COUNT     = 8;
    private static final String DELIMITER_REGEX = "\\|";

    static final String DATA_DIR_PATH  = "data";
    static final String DATA_FILE_PATH = "data/students.txt";

    private final List<Student> students = new ArrayList<>();
    private boolean fileLoadedSafely = false;

    public StudentFileRepository() {
        initialiseDataFile();
        loadFromFile();
    }

    @Override
    public void save(Student student) {
        students.add(student);
        persistToFile();
    }

    @Override
    public Student findById(String studentId) {
        if (studentId == null) return null;
        String normalised = studentId.trim().toUpperCase();
        for (Student s : students) {
            if (s.getStudentId().toUpperCase().equals(normalised)) {
                return s;
            }
        }
        return null;
    }

    @Override
    public List<Student> findAll() {
        return Collections.unmodifiableList(students);
    }

    @Override
    public void update(Student updated) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId().equalsIgnoreCase(updated.getStudentId())) {
                students.set(i, updated);
                persistToFile();
                return;
            }
        }
    }

    @Override
    public void delete(String studentId) {
        boolean removed = students.removeIf(
                s -> s.getStudentId().equalsIgnoreCase(studentId.trim()));
        if (removed) {
            persistToFile();
        }
    }

    @Override
    public boolean existsById(String studentId) {
        return findById(studentId) != null;
    }

    private void initialiseDataFile() {
        try {
            Path dir  = Paths.get(DATA_DIR_PATH);
            Path file = Paths.get(DATA_FILE_PATH);

            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
                System.out.println("[INFO] Data directory created: " + dir.toAbsolutePath());
            }

            if (!Files.exists(file)) {
                Files.createFile(file);
                System.out.println("[INFO] Data file created: " + file.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not initialise data file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        Path file = Paths.get(DATA_FILE_PATH);

        if (!Files.exists(file)) {
            fileLoadedSafely = true;
            return;
        }

        int lineNumber   = 0;
        int loadedCount  = 0;
        int skippedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) continue;

                Student student = parseLine(line, lineNumber);
                if (student != null) {
                    students.add(student);
                    loadedCount++;
                } else {
                    skippedCount++;
                }
            }
            fileLoadedSafely = true;
            System.out.printf("[INFO] Loaded %d student record(s) from file.%n", loadedCount);
            if (skippedCount > 0) {
                System.out.printf("[WARN] %d malformed record(s) were skipped.%n", skippedCount);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not read data file: " + e.getMessage());
            System.err.println("[ERROR] The application will continue with partially loaded data. " +
                               "No write operations will overwrite the file until it can be read.");
        }
    }

    private Student parseLine(String line, int lineNumber) {
        String[] parts = line.split(DELIMITER_REGEX, -1);

        if (parts.length != FIELD_COUNT) {
            System.err.printf("[WARN] Line %d skipped – expected %d fields, found %d: %s%n",
                    lineNumber, FIELD_COUNT, parts.length, abbreviate(line, 80));
            return null;
        }

        try {
            String    studentId      = parts[0].trim();
            String    firstName      = parts[1].trim();
            String    lastName       = parts[2].trim();
            int       age            = Integer.parseInt(parts[3].trim());
            String    email          = parts[4].trim();
            String    course         = parts[5].trim();
            String    contactNumber  = parts[6].trim();
            LocalDate enrollmentDate = LocalDate.parse(parts[7].trim());

            if (studentId.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
                System.err.printf("[WARN] Line %d skipped – essential field(s) are blank.%n",
                        lineNumber);
                return null;
            }

            return new Student(studentId, firstName, lastName, age, email,
                               course, contactNumber, enrollmentDate);

        } catch (NumberFormatException e) {
            System.err.printf("[WARN] Line %d skipped – invalid age value: %s%n",
                    lineNumber, abbreviate(line, 80));
        } catch (DateTimeParseException e) {
            System.err.printf("[WARN] Line %d skipped – invalid date value: %s%n",
                    lineNumber, abbreviate(line, 80));
        }
        return null;
    }

    private void persistToFile() {
        if (!fileLoadedSafely) {
            System.err.println("[ERROR] Refusing to write: the data file could not be " +
                               "loaded safely. Please check file permissions.");
            return;
        }

        Path realFile = Paths.get(DATA_FILE_PATH);
        Path tmpFile  = Paths.get(DATA_DIR_PATH, "students.tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    tmpFile, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

                for (Student s : students) {
                    writer.write(s.toString());
                    writer.newLine();
                }
            }

            try {
                Files.move(tmpFile, realFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.copy(tmpFile, realFile, StandardCopyOption.REPLACE_EXISTING);
                Files.deleteIfExists(tmpFile);
            }

        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save student records: " + e.getMessage());
            try { Files.deleteIfExists(tmpFile); } catch (IOException ignored) {}
        }
    }

    private static String abbreviate(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 3) + "...";
    }
}
