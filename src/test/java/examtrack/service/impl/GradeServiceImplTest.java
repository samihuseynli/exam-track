package examtrack.service.impl;

import examtrack.model.entity.Course;
import examtrack.model.entity.Exam;
import examtrack.model.entity.Grade;
import examtrack.model.entity.User;
import examtrack.repository.GradeRepository;
import examtrack.service.GradeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
public class GradeServiceImplTest {

	@MockitoBean
	private GradeRepository gradeRepository;

	@Autowired
	private GradeService gradeService;

	@TestConfiguration
	static class GradeServiceImplTestContextConfiguration {
		@Bean
		public GradeService gradeService() {
			return new GradeServiceImpl();
		}
	}

	@BeforeEach
	void setUp() {
		when(gradeRepository.saveAndFlush(any())).thenAnswer((Answer<Grade>) invocation -> (Grade) invocation.getArgument(0));
		when(gradeRepository.saveAndFlush(any())).thenAnswer((Answer<Grade>) invocation -> (Grade) invocation.getArgument(0));
	}

	@Test
	void testFindByOwner() {
		User owner = new User();
		List<Grade> courseGrades = new ArrayList<>(List.of(new Grade()));
		List<Grade> examGrades = List.of(new Grade());

		when(gradeRepository.findByCourseOwner(owner)).thenReturn(courseGrades);
		when(gradeRepository.findByExamCourseOwner(owner)).thenReturn(examGrades);

		List<Grade> result = gradeService.findByOwner(owner);

		assertEquals(2, result.size());
		verify(gradeRepository).findByCourseOwner(owner);
		verify(gradeRepository).findByExamCourseOwner(owner);
	}


	@Test
	void testFindById() {
		Grade expected = new Grade();
		when(gradeRepository.findById(1L)).thenReturn(Optional.of(expected));

		Optional<Grade> actual = gradeService.findById(1L);

		assertTrue(actual.isPresent());
		assertSame(expected, actual.get());
	}

	@Test
	void testCreateWithExamAndLongPoints() {
		Exam exam = new Exam();
		LocalDateTime now = LocalDateTime.now();

		Grade result = gradeService.create(exam, 100L, now, "description");

		assertEquals(100L, result.getPoints());
		assertEquals(now, result.getDate());
		assertEquals("description", result.getDescription());
		verify(gradeRepository).saveAndFlush(result);
	}

	@Test
	void testCreateWithCourseAndCharGrade() {
		Course course = new Course();
		LocalDateTime now = LocalDateTime.now();

		Grade result = gradeService.create(course, 'A', now, "desc");

		assertEquals('A', result.getGrade());
		assertEquals(now, result.getDate());
		assertEquals("desc", result.getDescription());
		verify(gradeRepository).saveAndFlush(result);
	}

	@Test
	void testCreateWithCourseAndBooleanPassed() {
		Course course = new Course();
		LocalDateTime now = LocalDateTime.now();

		Grade result = gradeService.create(course, true, now, "Passed");

		assertEquals(Boolean.TRUE, result.getPassed());
		assertEquals("Passed", result.getDescription());
		verify(gradeRepository).saveAndFlush(result);
	}

	@Test
	void testCreateWithUnsupportedTypeThrows() {
		Exam exam = new Exam();
		LocalDateTime now = LocalDateTime.now();

		assertThrows(IllegalArgumentException.class, () ->
			gradeService.create(exam, 3.14, now, "Invalid Type"));
	}

	@Test
	void testCreateWithExamDuplicateThrows() {
		Exam exam = new Exam();
		LocalDateTime now = LocalDateTime.now();

		when(gradeRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException(""));

		assertThrows(IllegalStateException.class, () ->
			gradeService.create(exam, 42L, now, "Duplicate"));
	}

	@Test
	void testUpdate() {
		Grade grade = new Grade();
		gradeService.update(grade);
		verify(gradeRepository).saveAndFlush(grade);
	}

	@Test
	void testDeleteExamGrade() {
		Grade grade = new Grade();
		Exam exam = new Exam();
		grade.setExam(exam);

		gradeService.delete(grade);

		assertNull(exam.getGrade());
		verify(gradeRepository).delete(grade);
	}

	@Test
	void testDeleteCourseGrade() {
		Grade grade = new Grade();
		grade.setCourse(new Course());

		gradeService.delete(grade);
		verify(gradeRepository).delete(grade);
	}
}
