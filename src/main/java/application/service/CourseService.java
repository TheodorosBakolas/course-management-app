package application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import application.dao.CourseDao;
import application.domain.Course;

/** Every method takes the teacher's user name, so nobody can reach the courses of someone else. */
@Service
@Transactional
public class CourseService {

    private final CourseDao courseDao;

    public CourseService(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    public List<Course> findAll(String instructor) {
        return courseDao.findByInstructorOrderByTitle(instructor);
    }

    public Course find(int courseId, String instructor) {
        return courseDao.findByIdAndInstructor(courseId, instructor)
                .orElseThrow(() -> new NotFoundException("There is no course with number " + courseId));
    }

    /** Does the teacher have another course with this code? A new course has no id yet. */
    public boolean isCodeTaken(String code, Integer courseId, String instructor) {
        return courseDao.findByInstructorAndCodeIgnoreCase(instructor, code)
                .filter(course -> !course.getId().equals(courseId))
                .isPresent();
    }

    public void add(Course form, String instructor) {
        Course course = new Course();
        course.setInstructor(instructor);
        course.updateFrom(form);
        courseDao.save(course);
    }

    public void update(int courseId, Course form, String instructor) {
        find(courseId, instructor).updateFrom(form);
    }

    public void delete(int courseId, String instructor) {
        courseDao.delete(find(courseId, instructor));
    }
}
