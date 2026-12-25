package application.service.strategies;

import application.domainModel.Course;

public interface StatisticStrategy {
	
	public double calculateStatistic(Course course);
}
