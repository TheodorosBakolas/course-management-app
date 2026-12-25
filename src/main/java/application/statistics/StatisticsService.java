package application.statistics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import application.domain.Student;
import application.statistics.CourseStatistics.Bar;
import application.statistics.CourseStatistics.Row;

@Service
public class StatisticsService {

    private static final int BARS = 10;

    private final List<Statistic> statistics;

    public StatisticsService(List<Statistic> statistics) {
        this.statistics = statistics;
    }

    public CourseStatistics calculate(List<Student> students) {
        double[] project = grades(students, Student::getProjectGrade);
        double[] finalExam = grades(students, Student::getFinalExamGrade);
        double[] overall = grades(students, Student::getOverallGrade);

        List<Row> rows = statistics.stream()
                .map(statistic -> new Row(statistic.name(), statistic.calculate(project),
                        statistic.calculate(finalExam), statistic.calculate(overall)))
                .toList();
        int passed = (int) DoubleStream.of(overall).filter(grade -> grade >= Student.PASSING_GRADE).count();
        return new CourseStatistics(project.length + finalExam.length, overall.length, passed, rows, bars(overall));
    }

    /** The grades that have been entered. */
    private double[] grades(List<Student> students, Function<Student, BigDecimal> grade) {
        return students.stream().map(grade).filter(Objects::nonNull).mapToDouble(BigDecimal::doubleValue).toArray();
    }

    private List<Bar> bars(double[] grades) {
        int[] counts = new int[BARS];
        for (double grade : grades) {
            counts[Math.min((int) grade, BARS - 1)]++;
        }
        int highest = Math.max(1, IntStream.of(counts).max().orElse(1));
        return IntStream.range(0, BARS)
                .mapToObj(from -> new Bar(from, counts[from], 100 * counts[from] / highest,
                        from >= Student.PASSING_GRADE))
                .toList();
    }
}
