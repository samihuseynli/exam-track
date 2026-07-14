package examtrack.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import examtrack.model.entity.Course;
import examtrack.model.entity.Exam;
import examtrack.model.entity.User;
import examtrack.repository.ExamRepository;
import examtrack.service.ExamService;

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

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
public class ExamServiceImplTest {

	@MockitoBean
	private ExamRepository examRepository;

	@Autowired
	private ExamService examService;

	@TestConfiguration
	static class ExamServiceImplTestContextConfiguration {
		@Bean
		public ExamService examService() {
			return new ExamServiceImpl();
		}
	}

	@BeforeEach
	void setUp() {
		when(examRepository.saveAndFlush(any())).thenAnswer((Answer<Exam>) invocation -> invocation.getArgument(0));

		when(examRepository.saveAndFlush(any())).thenAnswer((Answer<Exam>) invocation -> invocation.getArgument(0));
	}

	@Test
	void testFindByOwner() {
		User user = new User();
		Course course = new Course();
		course.setOwner(user);

		Exam exam1 = new Exam();
		exam1.setCourse(course);
		Exam exam2 = new Exam();
		exam2.setCourse(course);

		when(examRepository.findByCourseOwner(user)).thenReturn(Arrays.asList(exam1, exam2));

		List<Exam> result = examService.findByOwner(user);

		verify(examRepository, times(1)).findByCourseOwner(user);
		assertEquals(2, result.size());
		assertSame(exam1, result.get(0));
		assertSame(exam2, result.get(1));
	}

	@Test
	void testFindByIdFound() {
		Exam exam = new Exam();
		when(examRepository.findById(1L)).thenReturn(Optional.of(exam));

		Optional<Exam> result = examService.findById(1L);

		verify(examRepository, times(1)).findById(1L);
		assertTrue(result.isPresent());
		assertSame(exam, result.get());
	}

	@Test
	void testFindByIdNotFound() {
		when(examRepository.findById(1L)).thenReturn(Optional.empty());

		Optional<Exam> result = examService.findById(1L);

		verify(examRepository, times(1)).findById(1L);
		assertTrue(result.isEmpty());
	}

	@Test
	void testCreate() {
		Course course = new Course();
		LocalDateTime now = LocalDateTime.now();
		String desc = "Final exam";

		Exam result = examService.create(course, now, desc);

		verify(examRepository, times(1)).saveAndFlush(any());
		assertSame(course, result.getCourse());
		assertEquals(now, result.getDate());
		assertEquals(desc, result.getDescription());
	}

	@Test
	void testUpdate() {
		Exam exam = new Exam();
		examService.update(exam);

		verify(examRepository, times(1)).saveAndFlush(exam);
	}

	@Test
	void testDelete() {
		Exam exam = new Exam();
		examService.delete(exam);

		verify(examRepository, times(1)).delete(exam);
	}
}
