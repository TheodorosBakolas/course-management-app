package application.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import application.domainModel.Course;
import application.domainModel.StudentRegistration;
import application.service.CourseService;
import application.service.StudentRegistrationService;


@Controller
@RequestMapping("/studentRegistrations")
public class StudentRegistrationController {

	@Autowired
	private CourseService courseService;
	
	@Autowired
	private StudentRegistrationService studentRegistrationService;
	
	private Course sourceCourse;
	private String redirect ;
	
	@RequestMapping("/list")
	public String listStudentRegistrations(@RequestParam("courseID") int courseID, Model model) {
		
		redirect = ""+courseID;
		sourceCourse = courseService.findById(courseID);
		List<StudentRegistration> studentRegistrations = studentRegistrationService.findByCourse(sourceCourse);

		model.addAttribute("studentRegistrations", studentRegistrations);
		model.addAttribute("username", sourceCourse.getUsername());
		model.addAttribute("redirect", redirect);
		
		return "studentRegistrations/list-studentRegistrations";
	}

	
	@RequestMapping("/showFormForAdd")
	public String showFormForAdd(Model model) {
		
		StudentRegistration studentRegistration = new StudentRegistration();
		
		model.addAttribute("studentRegistration", studentRegistration);
		model.addAttribute("redirect", redirect);
		
		return "/studentRegistrations/student-form";
	}
	
	
	@RequestMapping("/showFormForUpdate")
	public String showFormForUpdate(@RequestParam("studentID") int studentID, Model model) {
		
		StudentRegistration studentRegistration = studentRegistrationService.findById(studentID);
	
		model.addAttribute("studentRegistration", studentRegistration);
		model.addAttribute("redirect", redirect);
		
		return "/studentRegistrations/student-form";			
	}
	
	
	@RequestMapping("/save")
	public String saveStudentRegistration(@ModelAttribute("studentRegistration") StudentRegistration studentRegistration,
											Model model) {
		
		studentRegistration.setCourse(sourceCourse);
		studentRegistrationService.save(studentRegistration);
		
		return "redirect:/studentRegistrations/list/?courseID="+redirect;
	}
	
	
	
	@RequestMapping("/delete")
	public String delete(@RequestParam("studentID") int studentID) {
		
		studentRegistrationService.deleteById(studentID);
		
		return "redirect:/studentRegistrations/list/?courseID="+redirect;
		
	}
}
