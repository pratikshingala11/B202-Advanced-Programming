package repository;

import model.Student;
import java.util.List;

public interface StudentRepository {

    void save(Student student);

    Student findById(String studentId);

    List<Student> findAll();

    void update(Student student);

    void delete(String studentId);

    boolean existsById(String studentId);
}
