package application.statistics;

/** One number that describes a list of grades, such as the average. */
public interface Statistic {

    String name();

    /** Returns NaN if there are too few grades for this statistic. */
    double calculate(double[] grades);
}
