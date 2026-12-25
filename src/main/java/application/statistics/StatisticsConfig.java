package application.statistics;

import java.util.List;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** The statistics on the page, in this order. To add one, add a line. */
@Configuration
class StatisticsConfig {

    @Bean
    List<Statistic> statistics() {
        return List.of(
                new CommonsMathStatistic("Average", DescriptiveStatistics::getMean),
                new CommonsMathStatistic("Lowest", DescriptiveStatistics::getMin),
                new CommonsMathStatistic("25th percentile", grades -> grades.getPercentile(25)),
                new CommonsMathStatistic("Median", grades -> grades.getPercentile(50)),
                new CommonsMathStatistic("75th percentile", grades -> grades.getPercentile(75)),
                new CommonsMathStatistic("Highest", DescriptiveStatistics::getMax),
                new CommonsMathStatistic("Standard deviation", DescriptiveStatistics::getStandardDeviation),
                new CommonsMathStatistic("Variance", DescriptiveStatistics::getVariance),
                new CommonsMathStatistic("Skewness", DescriptiveStatistics::getSkewness),
                new CommonsMathStatistic("Kurtosis", DescriptiveStatistics::getKurtosis));
    }
}
