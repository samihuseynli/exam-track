package examtrack.service.impl;

import examtrack.model.entity.Course;
import examtrack.model.entity.User;
import examtrack.repository.CourseRepository;
import examtrack.repository.ExamRepository;
import examtrack.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
public class CourseServiceImplTest {

	@MockitoBean
	private CourseRepository courseRepository;

	@MockitoBean
	private ExamRepository examRepository;


	@Autowired
	private CourseService courseService;

	@TestConfiguration
	static class CourseServiceImplTestContextConfiguration {
		@Bean
		public CourseService courseService() {
			return new CourseServiceImpl();
		}
	}
	@BeforeEach
	void setUp() {
		when(courseRepository.saveAndFlush(any())).thenAnswer((Answer<Course>) invocation -> invocation.getArgument(0));

		when(courseRepository.saveAndFlush(any())).thenAnswer((Answer<Course>) invocation -> invocation.getArgument(0));
	}

	@Test
	void testFindByOwner() {
		User user = new User();
		Course course1 = new Course();
		course1.setOwner(user);
		Course course2 = new Course();
		course2.setOwner(user);

		when(courseRepository.findByOwner(user)).thenReturn(Arrays.asList(course1, course2));

		List<Course> result = courseService.findByOwner(user);

		verify(courseRepository, times(1)).findByOwner(user);
		assertEquals(2, result.size());
		assertSame(course1, result.get(0));
		assertSame(course2, result.get(1));
	}
	@Test
	void testFindByIdFound() {
		Course course = new Course();
		when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

		Optional<Course> result = courseService.findById(1L);

		verify(courseRepository, times(1)).findById(1L);
		assertTrue(result.isPresent());
		assertSame(course, result.get());
	}

	@Test
	void testFindByIdNotFound() {
		when(courseRepository.findById(1L)).thenReturn(Optional.empty());

		Optional<Course> result = courseService.findById(1L);

		verify(courseRepository, times(1)).findById(1L);
		assertTrue(result.isEmpty());
	}
	@Test
	void testCreate() {
		User owner = new User();
		String abbreviation = "CS101";
		String name = "Computer Science";

		Course result = courseService.create(owner, abbreviation, name);

		verify(courseRepository, times(1)).saveAndFlush(any());
		assertSame(owner, result.getOwner());
		assertEquals(abbreviation, result.getAbbreviation());
		assertEquals(name, result.getName());
	}

	@Test
	void testUpdate() {
		Course course = new Course();
		courseService.update(course);

		verify(courseRepository, times(1)).saveAndFlush(course);
	}

	@Test
	void testDelete() {
		Course course = new Course();
		courseService.delete(course);

		verify(courseRepository, times(1)).delete(course);
	}
}
