package application.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import application.domain.Course;

public interface CourseDao extends JpaRepository<Course, Integer> {

    List<Course> findByInstructorOrderByTitle(String instructor);

    Optional<Course> findByIdAndInstructor(int id, String instructor);

    Optional<Course> findByInstructorAndCodeIgnoreCase(String instructor, String code);
}
