package application.service;

import java.util.List;

import application.domainModel.Course;
import application.domainModel.StudentRegistration;



public interface StudentRegistrationService {

	public List<StudentRegistration> findAll();
	
	public List<StudentRegistration> findByCourse(Course course);
	
	public StudentRegistration findById(int theId);
	
	public void save(StudentRegistration theStudentRegistration);
	
	public void deleteById(int theId);
}
	
