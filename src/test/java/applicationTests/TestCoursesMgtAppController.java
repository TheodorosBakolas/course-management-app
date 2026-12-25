package applicationTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import application.controller.CoursesMgtAppController;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestPropertySource(
  locations = "classpath:application.properties")
@AutoConfigureMockMvc
class TestCoursesMgtAppController {
	
	@Autowired
    private WebApplicationContext context;
	
	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	CoursesMgtAppController coursesMgtAppController;

	@BeforeEach
    public void setup() {
		mockMvc = MockMvcBuilders
          .webAppContextSetup(context)
          .build();
    }
	
	@Test
	void testCourseControllerIsNotNull() {
		Assertions.assertNotNull(coursesMgtAppController);
	}
	
	@Test
	void testMockMvcIsNotNull() {
		Assertions.assertNotNull(mockMvc);
	}
	
	
	@WithMockUser(value = "teacher1")
	@Test 
	void testListCoursesReturnsPage() throws Exception {
		mockMvc.perform(get("/courses/list")).
		andExpect(status().isOk()).
		andExpect(model().attributeExists("courses")).
		andExpect(view().name("courses/list-courses"));		
		
		/*
		 * A way to check stuff that are in the model
		 * andExpect(MockMvcResultMatchers.model().attribute("msg", "Hi there, Joe."))
		 */
	}

//	@WithMockUser(value = "teacher1")
//	@Test 
//	void testSaveCourseReturnsPage() throws Exception {
//		
//	    Course course = new Course("Lola", "Lola", "Lola@mail");
//	    	    
//	    MultiValueMap<String, String> multiValueMap = new LinkedMultiValueMap<>();
//	    multiValueMap.add("id", Integer.toString(course.getId()));
//	    multiValueMap.add("firstName", course.getFirstName());
//	    multiValueMap.add("lastName", course.getLastName());
//	    multiValueMap.add("email", course.getEmail());
//	    
//		mockMvc.perform(
//				post("/courses/save").
//			    params(multiValueMap)).
//				andExpect(status().isFound()).
//				andExpect(view().name("redirect:/courses/list"));	
//	}
	
	
}
