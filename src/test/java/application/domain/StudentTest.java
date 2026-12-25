package application.domain;

import static application.TestData.course;
import static application.TestData.courseWithProjectWeight;
import static application.TestData.graded;
import static application.TestData.student;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StudentTest {

    @ParameterizedTest
    @CsvSource({
            "40, 8, 6, 6.8",
            "0, 8, 6, 6.0",
            "100, 8, 6, 8.0",
            "9, 9, 4.5, 4.9",
            "33, 7.25, 3.75, 4.9",
            // Exactly between two grades: always up. With "double" numbers, the ones below went down.
            "10, 9, 4.5, 5.0",
            "50, 0.2, 9.7, 5.0",
            "5, 2.1, 5.1, 5.0",
            "15, 4.1, 5.1, 5.0"})
    void theOverallGradeIsTheWeightedAverageRoundedToOneDecimal(int projectWeight, String project, String finalExam,
            String overall) {
        assertThat(graded(courseWithProjectWeight(projectWeight), project, finalExam).getOverallGrade())
                .isEqualTo(overall);
    }

    @Test
    void theOverallGradeNeedsBothGrades() {
        assertThat(graded(courseWithProjectWeight(40), null, "6").getOverallGrade()).isNull();
        assertThat(graded(courseWithProjectWeight(40), "8", null).getOverallGrade()).isNull();
    }

    @Test
    void takesEverythingFromTheFormExceptTheCourse() {
        Course course = course("maria", "T1", "Test");
        Student student = student(course, "OLD", "Old name");
        Student form = graded(course("nikos", "T2", "Other"), "7", "9.5");
        form.setDepartment("Physics");
        form.setRegistrationYear(2020);
        form.setYearOfStudies(6);
        form.setCurrentSemester(12);

        student.updateFrom(form);

        assertThat(student).usingRecursiveComparison().ignoringFields("course").isEqualTo(form);
        assertThat(student.getCourse()).isSameAs(course);
    }
}
