package application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import application.dao.StudentDao;
import application.domain.Course;
import application.domain.Student;

/** Every method first looks up the course for the teacher, so nobody can reach the students of someone else. */
@Service
@Transactional
public class StudentService {

    private final CourseService courseService;
    private final StudentDao studentDao;

    public StudentService(CourseService courseService, StudentDao studentDao) {
        this.courseService = courseService;
        this.studentDao = studentDao;
    }

    public List<Student> findAll(int courseId, String instructor) {
        Course course = courseService.find(courseId, instructor);
        return studentDao.findByCourseIdOrderByName(course.getId());
    }

    public Student find(int courseId, int studentId, String instructor) {
        Course course = courseService.find(courseId, instructor);
        return studentDao.findByIdAndCourseId(studentId, course.getId())
                .orElseThrow(() -> new NotFoundException("There is no student with number " + studentId));
    }

    /** Does the course have another student with this number? A new student has no id yet. */
    public boolean isNumberTaken(String studentNumber, int courseId, Integer studentId, String instructor) {
        Course course = courseService.find(courseId, instructor);
        return studentDao.findByCourseIdAndStudentNumberIgnoreCase(course.getId(), studentNumber)
                .filter(student -> !student.getId().equals(studentId))
                .isPresent();
    }

    public void add(int courseId, Student form, String instructor) {
        Student student = new Student();
        student.setCourse(courseService.find(courseId, instructor));
        student.updateFrom(form);
        studentDao.save(student);
    }

    public void update(int courseId, int studentId, Student form, String instructor) {
        find(courseId, studentId, instructor).updateFrom(form);
    }

    public void delete(int courseId, int studentId, String instructor) {
        studentDao.delete(find(courseId, studentId, instructor));
    }
}
