package application.domainModel;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name="student_registration")
public class StudentRegistration {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="studentID")
	private int studentID;
	
	@Column(name="name")
	private String name;
	
	@Column(name="department")
	private String department;
	
	@Column(name="year_of_studies")
	private int yearOfStudies;
	
	@Column(name="current_semester")
	private int currentSemester;
	
	@Column(name="project_grade")
	private float projectGrade;
	
	@Column(name="final_exam_grade")
	private float finalExamGrade;
	
	@ManyToOne
    @JoinColumn(name="courseID", nullable=false)
    private Course course;

	public StudentRegistration() {
		super();
	}

	public StudentRegistration(String name, String department, int yearOfStudies, int currentSemester,
			float projectGrade, float finalExamGrade, Course course) {
		super();
		this.name = name;
		this.department = department;
		this.yearOfStudies = yearOfStudies;
		this.currentSemester = currentSemester;
		this.projectGrade = projectGrade;
		this.finalExamGrade = finalExamGrade;
		this.course = course;
	}


	public StudentRegistration(int studentID, String name, String department, int yearOfStudies, int currentSemester,
			float projectGrade, float finalExamGrade, Course course) {
		super();
		this.studentID = studentID;
		this.name = name;
		this.department = department;
		this.yearOfStudies = yearOfStudies;
		this.currentSemester = currentSemester;
		this.projectGrade = projectGrade;
		this.finalExamGrade = finalExamGrade;
		this.course = course;
	}


	public int getStudentID() {
		return studentID;
	}


	public void setStudentID(int studentID) {
		this.studentID = studentID;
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


	public int getYearOfStudies() {
		return yearOfStudies;
	}


	public void setYearOfStudies(int yearOfStudies) {
		this.yearOfStudies = yearOfStudies;
	}


	public int getCurrentSemester() {
		return currentSemester;
	}


	public void setCurrentSemester(int currentSemester) {
		this.currentSemester = currentSemester;
	}


	public float getProjectGrade() {
		return projectGrade;
	}


	public void setProjectGrade(float projectGrade) {
		this.projectGrade = projectGrade;
	}


	public float getFinalExamGrade() {
		return finalExamGrade;
	}


	public void setFinalExamGrade(float finalExamGrade) {
		this.finalExamGrade = finalExamGrade;
	}


	public Course getCourse() {
		return course;
	}


	public void setCourse(Course course) {
		this.course = course;
	}


	@Override
	public String toString() {
		return "StudentRegistration [studentID=" + studentID + ", name=" + name + ", department=" + department
				+ ", yearOfStudies=" + yearOfStudies + ", currentSemester=" + currentSemester + ", projectGrade="
				+ projectGrade + ", finalExamGrade=" + finalExamGrade + ", course=" + course + "]";
	}

}
