package application.service;

import static application.TestData.course;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import application.domain.Course;

@DataJpaTest(properties = "spring.sql.init.data-locations=classpath:teachers.sql")
@Import(CourseService.class)
class CourseServiceTest {

    @Autowired
    private CourseService courseService;

    private int robotics;

    @BeforeEach
    void addCourses() {
        courseService.add(course(null, "R1", "Robotics"), "maria");
        courseService.add(course(null, "S1", "Astronomy"), "nikos");
        robotics = courseService.findAll("maria").get(0).getId();
    }

    @Test
    void eachTeacherHasTheirOwnCourses() {
        assertThat(courseService.findAll("maria")).extracting(Course::getTitle).containsExactly("Robotics");
        assertThat(courseService.findAll("nikos")).extracting(Course::getTitle).containsExactly("Astronomy");
    }

    @Test
    void updatesACourse() {
        courseService.update(robotics, course(null, "R2", "Robots"), "maria");

        assertThat(courseService.find(robotics, "maria").getTitle()).isEqualTo("Robots");
    }

    @Test
    void deletesACourse() {
        courseService.delete(robotics, "maria");

        assertThat(courseService.findAll("maria")).isEmpty();
    }

    @Test
    void otherTeachersCannotReachACourse() {
        Course form = course(null, "R2", "Robots");
        assertThatThrownBy(() -> courseService.find(robotics, "nikos")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> courseService.update(robotics, form, "nikos")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> courseService.delete(robotics, "nikos")).isInstanceOf(NotFoundException.class);

        assertThat(courseService.find(robotics, "maria").getTitle()).isEqualTo("Robotics");
    }

    @Test
    void aCodeIsTakenOnlyByAnotherCourseOfTheSameTeacher() {
        assertThat(courseService.isCodeTaken("R1", null, "maria")).isTrue();
        assertThat(courseService.isCodeTaken("R1", robotics, "maria")).isFalse();
        assertThat(courseService.isCodeTaken("R1", null, "nikos")).isFalse();
        assertThat(courseService.isCodeTaken(null, null, "maria")).isFalse();
    }
}
