package application.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** A student who is registered for a course, with their grades from 0 to 10. */
@Entity
@Table(name = "student_registration")
public class Student {

    public static final double PASSING_GRADE = 5;
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    /** The university's number for this student. It appears once in each course. */
    @NotBlank
    @Size(max = 20)
    private String studentNumber;

    @NotBlank
    @Size(max = 60)
    private String name;

    @Size(max = 60)
    private String department;

    @NotNull
    @Min(1950)
    @Max(2100)
    private Integer registrationYear;

    @NotNull
    @Min(1)
    private Integer yearOfStudies;

    @NotNull
    @Min(1)
    private Integer currentSemester;

    /** Empty until the teacher enters it. */
    @DecimalMin("0")
    @DecimalMax("10")
    @Digits(integer = 2, fraction = 2)
    private BigDecimal projectGrade;

    /** Empty until the teacher enters it. */
    @DecimalMin("0")
    @DecimalMax("10")
    @Digits(integer = 2, fraction = 2)
    private BigDecimal finalExamGrade;

    /** Takes over what a teacher can change in the form. */
    public void updateFrom(Student form) {
        studentNumber = form.studentNumber;
        name = form.name;
        department = form.department;
        registrationYear = form.registrationYear;
        yearOfStudies = form.yearOfStudies;
        currentSemester = form.currentSemester;
        projectGrade = form.projectGrade;
        finalExamGrade = form.finalExamGrade;
    }

    /** The weighted average of the two grades, rounded to one decimal, or null while one of them is missing. */
    public BigDecimal getOverallGrade() {
        if (projectGrade == null || finalExamGrade == null) {
            return null;
        }
        BigDecimal project = projectGrade.multiply(BigDecimal.valueOf(course.getProjectWeight()));
        BigDecimal finalExam = finalExamGrade.multiply(BigDecimal.valueOf(course.getExamWeight()));
        return project.add(finalExam).divide(ONE_HUNDRED, 1, RoundingMode.HALF_UP);
    }

    public Integer getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getRegistrationYear() {
        return registrationYear;
    }

    public void setRegistrationYear(Integer registrationYear) {
        this.registrationYear = registrationYear;
    }

    public Integer getYearOfStudies() {
        return yearOfStudies;
    }

    public void setYearOfStudies(Integer yearOfStudies) {
        this.yearOfStudies = yearOfStudies;
    }

    public Integer getCurrentSemester() {
        return currentSemester;
    }

    public void setCurrentSemester(Integer currentSemester) {
        this.currentSemester = currentSemester;
    }

    public BigDecimal getProjectGrade() {
        return projectGrade;
    }

    public void setProjectGrade(BigDecimal projectGrade) {
        this.projectGrade = projectGrade;
    }

    public BigDecimal getFinalExamGrade() {
        return finalExamGrade;
    }

    public void setFinalExamGrade(BigDecimal finalExamGrade) {
        this.finalExamGrade = finalExamGrade;
    }
}
