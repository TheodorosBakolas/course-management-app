package application;

import java.math.BigDecimal;

import application.domain.Course;
import application.domain.Student;

/** Courses and students for the tests. The teachers "maria" and "nikos" come from data.sql. */
public class TestData {

    public static Course course(String instructor, String code, String title) {
        Course course = new Course();
        course.setInstructor(instructor);
        course.setCode(code);
        course.setTitle(title);
        course.setSyllabus("About " + title);
        course.setYear(1);
        course.setSemester(1);
        course.setProjectWeight(40);
        return course;
    }

    public static Course courseWithProjectWeight(int projectWeight) {
        Course course = course("maria", "T1", "Test");
        course.setProjectWeight(projectWeight);
        return course;
    }

    public static Student student(Course course, String studentNumber, String name) {
        Student student = new Student();
        student.setCourse(course);
        student.setStudentNumber(studentNumber);
        student.setName(name);
        student.setDepartment("Computer Science");
        student.setRegistrationYear(2024);
        student.setYearOfStudies(2);
        student.setCurrentSemester(3);
        return student;
    }

    /** A grade can be null. */
    public static Student graded(Course course, String projectGrade, String finalExamGrade) {
        Student student = student(course, "T100", "Test");
        student.setProjectGrade(grade(projectGrade));
        student.setFinalExamGrade(grade(finalExamGrade));
        return student;
    }

    private static BigDecimal grade(String text) {
        return text == null ? null : new BigDecimal(text);
    }
}
