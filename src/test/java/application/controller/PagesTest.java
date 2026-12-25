package application.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import application.TestData;
import application.dao.CourseDao;
import application.dao.StudentDao;
import application.domain.Course;
import application.domain.Student;
import jakarta.persistence.EntityManager;

/** Uses the whole app through its pages, with a new course of Maria and one of Nikos for each test. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagesTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CourseDao courseDao;
    @Autowired
    private StudentDao studentDao;
    @Autowired
    private EntityManager entityManager;

    private int mariasCourse;
    private int mariasStudent;
    private int nikosCourse;
    private int nikosStudent;

    @BeforeEach
    void addCourses() {
        mariasCourse = addCourse("maria", "R1", "Robotics");
        mariasStudent = addStudent(mariasCourse, "Ada");
        nikosCourse = addCourse("nikos", "N1", "Astronomy");
        nikosStudent = addStudent(nikosCourse, "Alan");
        saveChanges();
    }

    // Logging in

    @ParameterizedTest
    @ValueSource(strings = {"/", "/courses", "/courses/1/students", "/courses/1/statistics", "/help"})
    void everyPageNeedsALogin(String page) throws Exception {
        mockMvc.perform(get(page)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void teachersLogInWithTheirPassword() throws Exception {
        mockMvc.perform(formLogin().user("maria").password("demo")).andExpect(authenticated().withUsername("maria"))
                .andExpect(redirectedUrl("/courses"));
        mockMvc.perform(formLogin().user("maria").password("wrong")).andExpect(unauthenticated());
    }

    // Courses

    @Test
    void teachersSeeOnlyTheirOwnCourses() throws Exception {
        open("maria", "/courses").andExpect(status().isOk())
                .andExpect(content().string(containsString("Robotics")))
                .andExpect(content().string(not(containsString("Astronomy"))));
    }

    @Test
    void theFirstPageShowsTheCourses() throws Exception {
        open("maria", "/").andExpect(redirectedUrl("/courses"));
    }

    @Test
    void addsACourse() throws Exception {
        send("maria", courseForm(post("/courses/new"), " C1 ", "Chemistry", "2", "3", "25").param("syllabus", "Atoms"))
                .andExpect(redirectedUrl("/courses"));

        List<Course> courses = courseDao.findByInstructorOrderByTitle("maria");
        assertThat(courses).filteredOn(course -> course.getTitle().equals("Chemistry")).singleElement()
                .satisfies(course -> {
                    assertThat(course.getCode()).isEqualTo("C1");
                    assertThat(course.getSyllabus()).isEqualTo("Atoms");
                    assertThat(course.getExamWeight()).isEqualTo(75);
                });
    }

    @Test
    void updatesACourseButNeverItsTeacher() throws Exception {
        send("maria", courseForm(post("/courses/{id}/edit", mariasCourse), "R1", "Robots", "4", "7", "50")
                .param("instructor", "nikos")
                .param("id", "" + nikosCourse)).andExpect(redirectedUrl("/courses"));

        assertThat(course(mariasCourse).getTitle()).isEqualTo("Robots");
        assertThat(course(mariasCourse).getInstructor()).isEqualTo("maria");
        assertThat(course(nikosCourse).getTitle()).isEqualTo("Astronomy");
    }

    @Test
    void deletesACourseWithItsStudents() throws Exception {
        send("maria", post("/courses/{id}/delete", mariasCourse)).andExpect(redirectedUrl("/courses"));

        assertThat(courseDao.findById(mariasCourse)).isEmpty();
        assertThat(studentDao.findById(mariasStudent)).isEmpty();
        assertThat(studentDao.findById(nikosStudent)).isPresent();
    }

    @ParameterizedTest
    @CsvSource({"'',1,1,40", "Title,0,1,40", "Title,6,1,40", "Title,1,11,40", "Title,1,1,101", "Title,1,1,-1",
            "Title,one,1,40", "Title,,1,40"})
    void refusesWrongCourseDetails(String title, String year, String semester, String projectWeight) throws Exception {
        send("maria", courseForm(post("/courses/{id}/edit", mariasCourse), "R1", title, year, semester, projectWeight))
                .andExpect(status().isOk()).andExpect(content().string(containsString("class=\"error\"")));

        assertThat(course(mariasCourse).getTitle()).isEqualTo("Robotics");
    }

    @Test
    void saysWhatIsWrongInPlainWords() throws Exception {
        send("maria", post("/courses/new").param("title", "").param("year", "six").param("semester", "11")
                .param("projectWeight", "40")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Please fill this in.")))
                .andExpect(content().string(containsString("Please enter a number.")))
                .andExpect(content().string(containsString("The highest value is 10.")));
    }

    @Test
    void refusesTheSameCodeTwice() throws Exception {
        int second = addCourse("maria", "R2", "Robotics 2");
        for (String page : List.of("/courses/new", "/courses/" + second + "/edit")) {
            send("maria", valid(post(page), "r1")).andExpect(status().isOk())
                    .andExpect(content().string(containsString("You already have a course with this code.")));
        }
        send("maria", valid(post("/courses/{id}/edit", second))).andExpect(redirectedUrl("/courses"));
    }

    // Students

    @Test
    void showsTheStudentsWithTheirOverallGrade() throws Exception {
        open("maria", "/courses/" + mariasCourse + "/students").andExpect(status().isOk())
                .andExpect(content().string(containsString("Ada")))
                .andExpect(content().string(containsString(">6.8<")))
                .andExpect(content().string(not(containsString("Alan"))));
    }

    @Test
    void addsAStudentWhoHasNoGradesYet() throws Exception {
        send("maria", studentForm(post("/courses/{id}/students/new", mariasCourse), "S2", "Grace", "", ""))
                .andExpect(redirectedUrl("/courses/" + mariasCourse + "/students"));

        assertThat(studentDao.findByCourseIdOrderByName(mariasCourse)).extracting(Student::getName)
                .containsExactly("Ada", "Grace");
        open("maria", "/courses/" + mariasCourse + "/students").andExpect(status().isOk());
    }

    @Test
    void updatesTheGradesOfAStudent() throws Exception {
        send("maria", studentForm(post("/courses/{id}/students/{student}/edit", mariasCourse, mariasStudent),
                "S1", "Ada", "10", "9.5")).andExpect(redirectedUrl("/courses/" + mariasCourse + "/students"));

        assertThat(student(mariasStudent).getOverallGrade()).isEqualTo("9.7");
    }

    @ParameterizedTest
    @CsvSource({"'',5", "Ada,10.1", "Ada,-1", "Ada,ten", "Ada,7d", "Ada,NaN", "Ada,7.125", "'  ',5"})
    void refusesWrongStudentDetails(String name, String grade) throws Exception {
        send("maria", studentForm(post("/courses/{id}/students/{student}/edit", mariasCourse, mariasStudent),
                "S1", name, "", grade))
                .andExpect(status().isOk()).andExpect(content().string(containsString("class=\"error\"")));

        assertThat(student(mariasStudent).getFinalExamGrade()).isEqualByComparingTo("6");
    }

    @Test
    void removesAStudent() throws Exception {
        send("maria", post("/courses/{id}/students/{student}/delete", mariasCourse, mariasStudent))
                .andExpect(redirectedUrl("/courses/" + mariasCourse + "/students"));

        assertThat(studentDao.findById(mariasStudent)).isEmpty();
        assertThat(courseDao.findById(mariasCourse)).isPresent();
    }

    @Test
    void refusesTheSameStudentTwice() throws Exception {
        int grace = studentDao.save(TestData.student(course(mariasCourse), "S2", "Grace")).getId();
        for (String page : List.of("/students/new", "/students/" + grace + "/edit")) {
            send("maria", valid(post("/courses/" + mariasCourse + page), "s1")).andExpect(status().isOk())
                    .andExpect(content().string(containsString("This student is already in the course.")));
        }

        assertThat(studentDao.findByCourseIdOrderByName(mariasCourse)).extracting(Student::getStudentNumber)
                .containsExactly("S1", "S2");
    }

    // Statistics and the other pages

    @Test
    void showsTheStatisticsOfACourse() throws Exception {
        open("maria", "/courses/" + mariasCourse + "/statistics").andExpect(status().isOk())
                .andExpect(content().string(containsString("Standard deviation")))
                .andExpect(content().string(containsString("1 of 1 graded students passed")));
    }

    @Test
    void showsTheStatisticsOfTheProjectBeforeTheExam() throws Exception {
        student(mariasStudent).setFinalExamGrade(null);
        open("maria", "/courses/" + mariasCourse + "/statistics").andExpect(status().isOk())
                .andExpect(content().string(containsString(">8.00<")))
                .andExpect(content().string(containsString("An overall grade needs both grades of a student.")))
                .andExpect(content().string(not(containsString("There are no grades yet."))))
                .andExpect(content().string(not(containsString("graded students passed"))));
    }

    @Test
    void explainsWhenThereAreNoGrades() throws Exception {
        send("maria", post("/courses/{id}/students/{student}/delete", mariasCourse, mariasStudent));
        open("maria", "/courses/" + mariasCourse + "/statistics").andExpect(status().isOk())
                .andExpect(content().string(containsString("There are no grades yet.")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/courses/new", "/courses/{course}/edit", "/courses/{course}/students/new",
            "/courses/{course}/students/{student}/edit", "/help"})
    void showsEveryOtherPage(String page) throws Exception {
        open("maria", withNumbers(page, mariasCourse, mariasStudent)).andExpect(status().isOk());
    }

    // Other teachers

    @ParameterizedTest
    @ValueSource(strings = {"/courses/{course}/edit", "/courses/{course}/students", "/courses/{course}/statistics",
            "/courses/{course}/students/new", "/courses/{course}/students/{student}/edit"})
    void hidesThePagesOfOtherTeachers(String page) throws Exception {
        open("maria", withNumbers(page, nikosCourse, nikosStudent)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/courses/{course}/edit", "/courses/{course}/delete", "/courses/{course}/students/new",
            "/courses/{course}/students/{student}/edit", "/courses/{course}/students/{student}/delete"})
    void refusesChangesToTheCoursesOfOtherTeachers(String page) throws Exception {
        send("maria", valid(post(withNumbers(page, nikosCourse, nikosStudent)))).andExpect(status().isNotFound());

        assertThat(course(nikosCourse).getTitle()).isEqualTo("Astronomy");
        assertThat(studentDao.findByCourseIdOrderByName(nikosCourse)).extracting(Student::getName)
                .containsExactly("Alan");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/courses/{course}/students/{student}/edit", "/courses/{course}/students/{student}/delete"})
    void refusesAStudentOfAnotherCourse(String page) throws Exception {
        send("maria", valid(post(withNumbers(page, mariasCourse, nikosStudent)))).andExpect(status().isNotFound());

        assertThat(student(nikosStudent).getName()).isEqualTo("Alan");
    }

    @Test
    void refusesFormsSentFromOtherSites() throws Exception {
        mockMvc.perform(post("/courses/{id}/delete", mariasCourse).with(user("maria")))
                .andExpect(status().isForbidden());

        assertThat(courseDao.findById(mariasCourse)).isPresent();
    }

    // Helpers

    private ResultActions open(String teacher, String page) throws Exception {
        saveChanges();
        return mockMvc.perform(get(page).with(user(teacher)));
    }

    private ResultActions send(String teacher, MockHttpServletRequestBuilder request) throws Exception {
        ResultActions result = mockMvc.perform(request.with(user(teacher)).with(csrf()));
        saveChanges();
        return result;
    }

    private static MockHttpServletRequestBuilder valid(MockHttpServletRequestBuilder request) {
        return valid(request, "X1");
    }

    /** Fills in the form of a course and the one of a student. Each page reads only its own fields. */
    private static MockHttpServletRequestBuilder valid(MockHttpServletRequestBuilder request, String codeOrNumber) {
        courseForm(request, codeOrNumber, "Changed", "1", "1", "10");
        return studentForm(request, codeOrNumber, "Changed", "", "");
    }

    private static MockHttpServletRequestBuilder courseForm(MockHttpServletRequestBuilder request, String code,
            String title, String year, String semester, String projectWeight) {
        return request.param("code", code).param("title", title).param("year", year).param("semester", semester)
                .param("projectWeight", projectWeight);
    }

    private static MockHttpServletRequestBuilder studentForm(MockHttpServletRequestBuilder request, String number,
            String name, String projectGrade, String finalExamGrade) {
        return request.param("studentNumber", number).param("name", name).param("registrationYear", "2024")
                .param("yearOfStudies", "2").param("currentSemester", "3").param("projectGrade", projectGrade)
                .param("finalExamGrade", finalExamGrade);
    }

    private static String withNumbers(String page, int course, int student) {
        return page.replace("{course}", "" + course).replace("{student}", "" + student);
    }

    private int addCourse(String teacher, String code, String title) {
        return courseDao.save(TestData.course(teacher, code, title)).getId();
    }

    private int addStudent(int courseId, String name) {
        Student student = TestData.student(course(courseId), "S1", name);
        student.setProjectGrade(new BigDecimal("8"));
        student.setFinalExamGrade(new BigDecimal("6"));
        return studentDao.save(student).getId();
    }

    private Course course(int id) {
        return courseDao.findById(id).orElseThrow();
    }

    private Student student(int id) {
        return studentDao.findById(id).orElseThrow();
    }

    /** Writes to the database and forgets everything in memory, so the next step reads what was really saved. */
    private void saveChanges() {
        entityManager.flush();
        entityManager.clear();
    }
}
