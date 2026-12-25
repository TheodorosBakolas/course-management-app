package application.statistics;

import static application.TestData.courseWithProjectWeight;
import static application.TestData.graded;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import application.domain.Course;
import application.domain.Student;
import application.statistics.CourseStatistics.Bar;
import application.statistics.CourseStatistics.Row;

class StatisticsTest {

    private final StatisticsService statisticsService = new StatisticsService(new StatisticsConfig().statistics());

    /** The expected numbers were worked out separately, with NumPy. */
    @Test
    void calculatesEveryStatistic() {
        CourseStatistics statistics = statisticsService.calculate(
                studentsWithExamGrades("2", "4", "4", "4", "5", "5", "7", "9"));

        Map<String, Double> exam = statistics.rows().stream().collect(Collectors.toMap(Row::name, Row::finalExam));
        assertThat(exam).hasSize(10);
        assertClose(exam, "Average", 5);
        assertClose(exam, "Lowest", 2);
        assertClose(exam, "25th percentile", 4);
        assertClose(exam, "Median", 4.5);
        assertClose(exam, "75th percentile", 6.5);
        assertClose(exam, "Highest", 9);
        assertClose(exam, "Standard deviation", 2.1380899);
        assertClose(exam, "Variance", 4.5714286);
        assertClose(exam, "Skewness", 0.8184876);
        assertClose(exam, "Kurtosis", 0.940625);
    }

    @Test
    void usesEachKindOfGrade() {
        Course course = courseWithProjectWeight(40);
        CourseStatistics statistics = statisticsService.calculate(
                List.of(graded(course, "8", "6"), graded(course, "10", null), graded(course, null, "3")));

        Row average = statistics.rows().get(0);
        assertThat(average.project()).isEqualTo(9);
        assertThat(average.finalExam()).isEqualTo(4.5);
        assertThat(average.overall()).isCloseTo(6.8, within(1e-9));
        assertThat(statistics.grades()).isEqualTo(4);
        assertThat(statistics.graded()).isEqualTo(1);
    }

    @Test
    void countsTheGradesOfEachBarAndWhoPassed() {
        CourseStatistics statistics = statisticsService.calculate(
                studentsWithExamGrades("0", "0.9", "4.9", "5", "5.5", "5.9", "5.1", "9", "10"));

        assertThat(statistics.bars()).extracting(Bar::count).containsExactly(2, 0, 0, 0, 1, 4, 0, 0, 0, 2);
        assertThat(statistics.bars().get(5).heightInPercent()).isEqualTo(100);
        assertThat(statistics.bars().get(9).heightInPercent()).isEqualTo(50);
        assertThat(statistics.bars()).extracting(Bar::passing)
                .containsExactly(false, false, false, false, false, true, true, true, true, true);
        assertThat(statistics.passed()).isEqualTo(6);
    }

    @Test
    void worksWithoutGrades() {
        CourseStatistics statistics = statisticsService.calculate(List.of());

        assertThat(statistics.rows()).allSatisfy(row -> assertThat(row.overall()).isNaN());
        assertThat(statistics.bars()).allSatisfy(bar -> assertThat(bar.heightInPercent()).isZero());
    }

    private static void assertClose(Map<String, Double> statistics, String name, double expected) {
        assertThat(statistics.get(name)).as(name).isCloseTo(expected, within(1e-6));
    }

    private static List<Student> studentsWithExamGrades(String... grades) {
        Course course = courseWithProjectWeight(0);
        return Stream.of(grades).map(grade -> graded(course, "0", grade)).toList();
    }
}
