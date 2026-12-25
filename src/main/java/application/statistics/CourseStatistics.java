package application.statistics;

import java.util.List;

/**
 * Everything the statistics page of a course shows.
 *
 * @param grades how many project and exam grades there are
 * @param graded how many students have both, and so an overall grade
 */
public record CourseStatistics(int grades, int graded, int passed, List<Row> rows, List<Bar> bars) {

    /** One statistic, for each kind of grade. */
    public record Row(String name, double project, double finalExam, double overall) {
    }

    /** How many overall grades start with this number: the bar "7" counts 7.0 to 7.9, the last one also 10. */
    public record Bar(int from, int count, int heightInPercent, boolean passing) {
    }
}
