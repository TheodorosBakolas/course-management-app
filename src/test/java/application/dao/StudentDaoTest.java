package application.dao;

import static application.TestData.course;
import static application.TestData.graded;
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
class StudentDaoTest {

    @Autowired
    private CourseDao courseDao;
    @Autowired
    private StudentDao studentDao;
    @Autowired
    private EntityManager entityManager;

    private Course robotics;
    private Course algebra;
    private Student ada;

    @BeforeEach
    void addStudents() {
        robotics = courseDao.save(course("maria", "R1", "Robotics"));
        algebra = courseDao.save(course("maria", "A1", "Algebra"));
        studentDao.save(student(robotics, "S2", "Grace"));
        ada = studentDao.save(student(robotics, "S1", "Ada"));
        studentDao.save(student(algebra, "S1", "Ada"));
    }

    @Test
    void findsTheStudentsOfACourseByName() {
        assertThat(studentDao.findByCourseIdOrderByName(robotics.getId())).extracting(Student::getName)
                .containsExactly("Ada", "Grace");
    }

    @Test
    void findsAStudentOnlyInTheirCourse() {
        assertThat(studentDao.findByIdAndCourseId(ada.getId(), robotics.getId())).contains(ada);
        assertThat(studentDao.findByIdAndCourseId(ada.getId(), algebra.getId())).isEmpty();
    }

    @Test
    void findsAStudentByTheirNumberInCapitalsOrNot() {
        assertThat(studentDao.findByCourseIdAndStudentNumberIgnoreCase(robotics.getId(), "s1")).contains(ada);
        assertThat(studentDao.findByCourseIdAndStudentNumberIgnoreCase(algebra.getId(), "S2")).isEmpty();
    }

    @Test
    void theDatabaseRefusesTheSameStudentTwiceInACourse() {
        assertThatThrownBy(() -> studentDao.saveAndFlush(student(robotics, "S1", "Ada again")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void savesGradesExactly() {
        Student student = studentDao.saveAndFlush(graded(robotics, "7.25", null));
        entityManager.clear();

        Student saved = studentDao.findById(student.getId()).orElseThrow();
        assertThat(saved.getProjectGrade()).isEqualTo("7.25");
        assertThat(saved.getFinalExamGrade()).isNull();
    }
}
