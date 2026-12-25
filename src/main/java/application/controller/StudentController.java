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
import org.springframework.web.bind.annotation.RequestMapping;

import application.domain.Course;
import application.domain.Student;
import application.service.CourseService;
import application.service.StudentService;
import application.statistics.StatisticsService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/courses/{courseId}")
public class StudentController {

    private static final String BACK_TO_LIST = "redirect:/courses/{courseId}/students";

    private final CourseService courseService;
    private final StudentService studentService;
    private final StatisticsService statisticsService;

    public StudentController(CourseService courseService, StudentService studentService,
            StatisticsService statisticsService) {
        this.courseService = courseService;
        this.studentService = studentService;
        this.statisticsService = statisticsService;
    }

    /** Only these fields are read from the form, so a request can't move a student to another course. */
    @InitBinder("student")
    void allowFormFields(WebDataBinder binder) {
        binder.setAllowedFields("studentNumber", "name", "department", "registrationYear", "yearOfStudies",
                "currentSemester", "projectGrade", "finalExamGrade");
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    /** Every page here shows the course. This also refuses courses of other teachers before anything else runs. */
    @ModelAttribute("currentCourse")
    Course currentCourse(@PathVariable int courseId, Principal principal) {
        return courseService.find(courseId, principal.getName());
    }

    @GetMapping("/students")
    String list(@PathVariable int courseId, Model model, Principal principal) {
        model.addAttribute("students", studentService.findAll(courseId, principal.getName()));
        return "students/list";
    }

    @GetMapping("/statistics")
    String statistics(@PathVariable int courseId, Model model, Principal principal) {
        model.addAttribute("statistics",
                statisticsService.calculate(studentService.findAll(courseId, principal.getName())));
        return "students/statistics";
    }

    @GetMapping("/students/new")
    String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/form";
    }

    @PostMapping("/students/new")
    String add(@PathVariable int courseId, @Valid @ModelAttribute("student") Student student, BindingResult errors,
            Principal principal) {
        checkNumber(student, courseId, null, errors, principal);
        if (errors.hasErrors()) {
            return "students/form";
        }
        studentService.add(courseId, student, principal.getName());
        return BACK_TO_LIST;
    }

    @GetMapping("/students/{studentId}/edit")
    String showEditForm(@PathVariable int courseId, @PathVariable int studentId, Model model, Principal principal) {
        model.addAttribute("student", studentService.find(courseId, studentId, principal.getName()));
        return "students/form";
    }

    @PostMapping("/students/{studentId}/edit")
    String update(@PathVariable int courseId, @PathVariable int studentId,
            @Valid @ModelAttribute("student") Student student, BindingResult errors, Principal principal) {
        checkNumber(student, courseId, studentId, errors, principal);
        if (errors.hasErrors()) {
            return "students/form";
        }
        studentService.update(courseId, studentId, student, principal.getName());
        return BACK_TO_LIST;
    }

    @PostMapping("/students/{studentId}/delete")
    String delete(@PathVariable int courseId, @PathVariable int studentId, Principal principal) {
        studentService.delete(courseId, studentId, principal.getName());
        return BACK_TO_LIST;
    }

    private void checkNumber(Student student, int courseId, Integer studentId, BindingResult errors,
            Principal principal) {
        if (studentService.isNumberTaken(student.getStudentNumber(), courseId, studentId, principal.getName())) {
            errors.rejectValue("studentNumber", "Taken");
        }
    }
}
