package application.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import application.domain.Student;

public interface StudentDao extends JpaRepository<Student, Integer> {

    List<Student> findByCourseIdOrderByName(int courseId);

    Optional<Student> findByIdAndCourseId(int id, int courseId);

    Optional<Student> findByCourseIdAndStudentNumberIgnoreCase(int courseId, String studentNumber);
}
