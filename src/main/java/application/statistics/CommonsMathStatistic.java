package application.statistics;

import java.util.function.ToDoubleFunction;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;

/** Uses Apache Commons Math. This class and StatisticsConfig are the only ones that know the library. */
record CommonsMathStatistic(String name, ToDoubleFunction<DescriptiveStatistics> formula) implements Statistic {

    @Override
    public double calculate(double[] grades) {
        return formula.applyAsDouble(new DescriptiveStatistics(grades));
    }
}
