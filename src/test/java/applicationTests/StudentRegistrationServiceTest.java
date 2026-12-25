package applicationTests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@TestPropertySource(locations = "classpath:application.properties")
//@TestPropertySource(value="classpath:application.properties")
class StudentRegistrationServiceTest {

	@Test
	void testFindAll() {
		fail("Not yet implemented"); // TODO
	}

	@Test
	void testFindByCourse() {
		fail("Not yet implemented"); // TODO
	}

	@Test
	void testFindById() {
		fail("Not yet implemented"); // TODO
	}

	@Test
	void testSave() {
		fail("Not yet implemented"); // TODO
	}

	@Test
	void testDeleteById() {
		fail("Not yet implemented"); // TODO
	}
	
//	@Bean
//	public static PropertySourcesPlaceholderConfigurer propertiesResolver() {
//	    return new PropertySourcesPlaceholderConfigurer();
//	}
}


