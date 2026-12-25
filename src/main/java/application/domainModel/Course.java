package application.domainModel;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

@Entity
@Table(name="course")
public class Course {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="courseID")
	private int courseID;
	
	@Column(name="title")
	private String title;
	
	@Column(name="description")
	private String description;
	
	@Column(name="year")
	private int year;
	
	@Column(name="semester")
	private int semester;
	
	@Column(name="username")
	private String username;
	
	@OneToMany(mappedBy="course")
	private List<StudentRegistration> studentRegistrations;

	
	public Course() {
		super();
	}

	public Course(String username) {
		this.username = username;
	}

	public Course(String title, String description, int year, int semester, String username) {

		this.title = title;
		this.description = description;
		this.year = year;
		this.semester = semester;
		this.username = username;
	}
	
	public Course(int courseID, String title, String description, int year, int semester, String username) {
		super();
		this.courseID = courseID;
		this.title = title;
		this.description = description;
		this.year = year;
		this.semester = semester;
		this.username = username;
	}
	

	public int getCourseID() {
		return courseID;
	}

	public void setCourseID(int courseID) {
		this.courseID = courseID;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getYear() {
		return year;
	}

	public void setYear(int year) {
		this.year = year;
	}

	public int getSemester() {
		return semester;
	}

	public void setSemester(int semester) {
		this.semester = semester;
	}

	
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}


	@Override
	public String toString() {
		return "Course [courseID=" + courseID + ", title=" + title + ", description=" + description + ", year=" + year
				+ ", semester=" + semester + ", username=" + username + "]";
	}
	
}
