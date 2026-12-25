package application.service;

import java.util.List;

import application.domainModel.Course;


public interface CourseService {

	
	public List<Course> findAll();
	
	public List<Course> findByUsername(String username);
	
	public Course findById(int theId);
	
	public void save(Course course);
	
	public void deleteById(int theId);
	
}
