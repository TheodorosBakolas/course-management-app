package application.service;

import static application.TestData.course;
import static application.TestData.student;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import application.domain.Student;

@DataJpaTest(properties = "spring.sql.init.data-locations=classpath:teachers.sql")
@Import({CourseService.class, StudentService.class})
class StudentServiceTest {

    @Autowired
    private CourseService courseService;
    @Autowired
    private StudentService studentService;

    private int robotics;
    private int algebra;
    private int ada;

    @BeforeEach
    void addStudents() {
        courseService.add(course(null, "A1", "Algebra"), "maria");
        courseService.add(course(null, "R1", "Robotics"), "maria");
        algebra = courseService.findAll("maria").get(0).getId();
        robotics = courseService.findAll("maria").get(1).getId();
        studentService.add(robotics, student(null, "S2", "Grace"), "maria");
        studentService.add(robotics, student(null, "S1", "Ada"), "maria");
        ada = studentService.findAll(robotics, "maria").get(0).getId();
    }

    @Test
    void addsStudentsToTheirCourse() {
        assertThat(studentService.findAll(robotics, "maria")).extracting(Student::getName)
                .containsExactly("Ada", "Grace");
        assertThat(studentService.findAll(algebra, "maria")).isEmpty();
    }

    @Test
    void updatesAStudent() {
        studentService.update(robotics, ada, student(null, "S1", "Ada Lovelace"), "maria");

        assertThat(studentService.find(robotics, ada, "maria").getName()).isEqualTo("Ada Lovelace");
    }

    @Test
    void removesAStudent() {
        studentService.delete(robotics, ada, "maria");

        assertThat(studentService.findAll(robotics, "maria")).extracting(Student::getName).containsExactly("Grace");
    }

    @Test
    void otherTeachersCannotReachTheStudents() {
        Student form = student(null, "S3", "Changed");
        assertNotFound(() -> studentService.findAll(robotics, "nikos"));
        assertNotFound(() -> studentService.find(robotics, ada, "nikos"));
        assertNotFound(() -> studentService.add(robotics, form, "nikos"));
        assertNotFound(() -> studentService.update(robotics, ada, form, "nikos"));
        assertNotFound(() -> studentService.delete(robotics, ada, "nikos"));
        assertNotFound(() -> studentService.isNumberTaken("S1", robotics, null, "nikos"));
    }

    @Test
    void aStudentIsNotFoundThroughAnotherCourse() {
        assertNotFound(() -> studentService.find(algebra, ada, "maria"));
        assertNotFound(() -> studentService.delete(algebra, ada, "maria"));
    }

    @Test
    void aNumberIsTakenOnlyByAnotherStudentOfTheSameCourse() {
        assertThat(studentService.isNumberTaken("S1", robotics, null, "maria")).isTrue();
        assertThat(studentService.isNumberTaken("S1", robotics, ada, "maria")).isFalse();
        assertThat(studentService.isNumberTaken("S1", algebra, null, "maria")).isFalse();
    }

    private static void assertNotFound(Runnable action) {
        assertThatThrownBy(action::run).isInstanceOf(NotFoundException.class);
    }
}
