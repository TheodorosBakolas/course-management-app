package application.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import application.domainModel.Course;
import application.service.CourseService;
import org.springframework.security.core.context.SecurityContextHolder;


@Controller
@RequestMapping("/courses")
public class CoursesMgtAppController {

	@Autowired
	private CourseService courseService;
	
	private String username;

	
	public CoursesMgtAppController(CourseService courseService) {
		this.courseService = courseService;
	}

	
	@RequestMapping(value="/username", method = RequestMethod.GET)
	  public String printUser(ModelMap model) {
	 
	      org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	      username = auth.getName(); //get logged in username
			
	      model.addAttribute("username", username);
	      return "redirect:/courses/list/"+username;
	 
	  }

	@RequestMapping("/list/{username}")
	public String listCourses(@ModelAttribute("username") String username, Model model) {
	
		List<Course> courses = courseService.findByUsername(username);

		model.addAttribute("courses", courses);

		return "courses/list-courses";
	}
	
	@RequestMapping("/showFormForAdd")
	public String showFormForAdd(Model model) {
			
		// create model attribute to bind form data
		Course course = new Course(username);
		
		model.addAttribute("course", course);
		model.addAttribute("username", username);
		
		return "courses/course-form";
	}
	
	@RequestMapping("/showFormForUpdate")
	public String showFormForUpdate(@RequestParam("courseID") int courseID,
									Model model) {
			
		// get the course from the service
		Course course = courseService.findById(courseID);
//		
		model.addAttribute("course", course);
		model.addAttribute("username", username);
		
		// send over to our form
		return "courses/course-form";			
	}
	
	@RequestMapping("/save")
	public String saveCourse(@ModelAttribute("course") Course course, Model model) {
		
		// save the course
		courseService.save(course);
		
		// use a redirect to prevent duplicate submissions
		return "redirect:/courses/list/"+username;
	}
	
	
	@RequestMapping("/delete")
	public String delete(@RequestParam("courseID") int courseID) {
		
		// delete the course
		courseService.deleteById(courseID);
		
		// redirect to /courses/list
		return "redirect:/courses/list/"+username;
	}
}