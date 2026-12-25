package application.controller;

import java.security.Principal;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import application.domain.Course;
import application.service.CourseService;
import jakarta.validation.Valid;

@Controller
public class CourseController {

    private static final int USUAL_PROJECT_WEIGHT = 40;

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /** Only these fields are read from the form, so a request can't move a course to another teacher. */
    @InitBinder("course")
    void allowFormFields(WebDataBinder binder) {
        binder.setAllowedFields("code", "title", "syllabus", "year", "semester", "projectWeight");
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/")
    String home() {
        return "redirect:/courses";
    }

    @GetMapping("/courses")
    String list(Model model, Principal principal) {
        model.addAttribute("courses", courseService.findAll(principal.getName()));
        return "courses/list";
    }

    @GetMapping("/courses/new")
    String showAddForm(Model model) {
        Course course = new Course();
        course.setProjectWeight(USUAL_PROJECT_WEIGHT);
        model.addAttribute("course", course);
        return "courses/form";
    }

    @PostMapping("/courses/new")
    String add(@Valid @ModelAttribute("course") Course course, BindingResult errors, Principal principal) {
        checkCode(course, null, errors, principal);
        if (errors.hasErrors()) {
            return "courses/form";
        }
        courseService.add(course, principal.getName());
        return "redirect:/courses";
    }

    @GetMapping("/courses/{courseId}/edit")
    String showEditForm(@PathVariable int courseId, Model model, Principal principal) {
        model.addAttribute("course", courseService.find(courseId, principal.getName()));
        return "courses/form";
    }

    @PostMapping("/courses/{courseId}/edit")
    String update(@PathVariable int courseId, @Valid @ModelAttribute("course") Course course, BindingResult errors,
            Principal principal) {
        checkCode(course, courseId, errors, principal);
        if (errors.hasErrors()) {
            return "courses/form";
        }
        courseService.update(courseId, course, principal.getName());
        return "redirect:/courses";
    }

    @PostMapping("/courses/{courseId}/delete")
    String delete(@PathVariable int courseId, Principal principal) {
        courseService.delete(courseId, principal.getName());
        return "redirect:/courses";
    }

    private void checkCode(Course course, Integer courseId, BindingResult errors, Principal principal) {
        if (courseService.isCodeTaken(course.getCode(), courseId, principal.getName())) {
            errors.rejectValue("code", "Taken");
        }
    }
}
