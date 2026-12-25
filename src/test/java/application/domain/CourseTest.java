package application.domain;

import static application.TestData.course;
import static application.TestData.courseWithProjectWeight;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CourseTest {

    @Test
    void theFinalExamCountsForTheRest() {
        assertThat(courseWithProjectWeight(40).getExamWeight()).isEqualTo(60);
        assertThat(courseWithProjectWeight(0).getExamWeight()).isEqualTo(100);
    }

    @Test
    void takesEverythingFromTheFormExceptItsTeacher() {
        Course course = course("maria", "OLD", "Old title");
        Course form = course("nikos", "NEW", "New title");
        form.setYear(3);
        form.setSemester(6);
        form.setProjectWeight(25);

        course.updateFrom(form);

        assertThat(course).usingRecursiveComparison().ignoringFields("instructor").isEqualTo(form);
        assertThat(course.getInstructor()).isEqualTo("maria");
    }
}
