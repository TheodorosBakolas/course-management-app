package application.service.strategies;

import application.domainModel.Course;

public abstract class TemplateStatisticStrategy implements StatisticStrategy{

	public TemplateStatisticStrategy() {
		
	}
	
	public double calculateStatistic(Course course) {
		
		
		return 0;
		
	}
	
	private void prepareDataSet() {
		
	}
	
	abstract protected void doActualCalculation();
}
