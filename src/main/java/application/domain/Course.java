package application.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** The user name of the teacher. Only this teacher can see or change the course. */
    private String instructor;

    /** The code in the study guide. A teacher can't have two courses with the same one. */
    @NotBlank
    @Size(max = 20)
    private String code;

    @NotBlank
    @Size(max = 60)
    private String title;

    @Size(max = 1000)
    private String syllabus;

    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "study_year")
    private Integer year;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer semester;

    /** How much the project counts, in percent. The final exam counts for the rest. */
    @NotNull
    @Min(0)
    @Max(100)
    private Integer projectWeight;

    @OneToMany(mappedBy = "course", cascade = CascadeType.REMOVE)
    @OrderBy("name")
    private List<Student> students = new ArrayList<>();

    /** Takes over what a teacher can change in the form. */
    public void updateFrom(Course form) {
        code = form.code;
        title = form.title;
        syllabus = form.syllabus;
        year = form.year;
        semester = form.semester;
        projectWeight = form.projectWeight;
    }

    public int getExamWeight() {
        return 100 - projectWeight;
    }

    public Integer getId() {
        return id;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSyllabus() {
        return syllabus;
    }

    public void setSyllabus(String syllabus) {
        this.syllabus = syllabus;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public Integer getProjectWeight() {
        return projectWeight;
    }

    public void setProjectWeight(Integer projectWeight) {
        this.projectWeight = projectWeight;
    }

    public List<Student> getStudents() {
        return students;
    }
}
