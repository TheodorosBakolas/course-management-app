package application.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import application.dao.CourseDAO;
import application.domainModel.Course;


@Service
public class CourseServiceImpl implements CourseService {

	@Autowired
	private CourseDAO courseRepository;
	//private List<StatisticStrategy> statCalculationStrategies;
	
	
	public CourseServiceImpl() {
		
	}
	
	
	@Autowired
	public CourseServiceImpl(CourseDAO courseRepository) {
		this.courseRepository = courseRepository;
	}

	public Map<String, Double> getCourseStatistics() {
		return null;
		
	}
	
	
	@Override
	@Transactional
	public List<Course> findAll() {
		return courseRepository.findAll();
	}

	public List<Course> findByUsername(String username){
		return courseRepository.findByUsername(username);
	}
	

	@Override
	@Transactional
	public Course findById(int courseID) {
		Course result = courseRepository.findById(courseID);
		
		if (result != null) {
			return result;
		}
		else {
		// we didn't find the course
		throw new RuntimeException("Did not find course id - " + courseID);
		}

	}
	
	
	@Override
	@Transactional
	public void save(Course course) {
		courseRepository.save(course);
	}
	
	@Override
	@Transactional
	public void deleteById(int courseID) {
		courseRepository.deleteById(courseID);
	}
	
}
