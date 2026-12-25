package application.dao;

import static application.TestData.course;
import static application.TestData.student;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import application.domain.Course;
import application.domain.Student;
import jakarta.persistence.EntityManager;

@DataJpaTest(properties = "spring.sql.init.data-locations=classpath:teachers.sql")
class CourseDaoTest {

    @Autowired
    private CourseDao courseDao;
    @Autowired
    private StudentDao studentDao;
    @Autowired
    private EntityManager entityManager;

    private Course robotics;

    @BeforeEach
    void addCourses() {
        robotics = courseDao.save(course("maria", "R1", "Robotics"));
        courseDao.save(course("maria", "A1", "Algebra"));
        courseDao.save(course("nikos", "R1", "Robotics for beginners"));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findsTheCoursesOfATeacherByTitle() {
        assertThat(courseDao.findByInstructorOrderByTitle("maria")).extracting(Course::getTitle)
                .containsExactly("Algebra", "Robotics");
    }

    @Test
    void savesEveryField() {
        assertThat(courseDao.findById(robotics.getId())).get().usingRecursiveComparison().ignoringFields("students")
                .isEqualTo(robotics);
    }

    @Test
    void findsACourseOnlyForItsTeacher() {
        assertThat(courseDao.findByIdAndInstructor(robotics.getId(), "maria")).isPresent();
        assertThat(courseDao.findByIdAndInstructor(robotics.getId(), "nikos")).isEmpty();
    }

    @Test
    void findsACourseByItsCodeInCapitalsOrNot() {
        assertThat(courseDao.findByInstructorAndCodeIgnoreCase("maria", "r1")).get().extracting(Course::getTitle)
                .isEqualTo("Robotics");
        assertThat(courseDao.findByInstructorAndCodeIgnoreCase("nikos", "A1")).isEmpty();
    }

    @Test
    void theDatabaseRefusesTheSameCodeTwice() {
        assertThatThrownBy(() -> courseDao.saveAndFlush(course("maria", "R1", "Again")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deletesTheStudentsWithTheCourse() {
        Student ada = studentDao.save(student(robotics, "S1", "Ada"));
        entityManager.flush();
        entityManager.clear();

        courseDao.deleteById(robotics.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(studentDao.findById(ada.getId())).isEmpty();
    }
}
