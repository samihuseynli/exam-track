package examtrack.model.entity;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GradeEntityTest {

	@Test
	void testCreateCourseGradeWithPoints() {
		Course course = new Course();
		Grade grade = Grade.createCourseGrade(course, 70L);

		assertEquals(course, grade.getCourse());
		assertEquals(70L, grade.getPoints());
		assertNull(grade.getGrade());
		assertNull(grade.getPassed());
	}

	@Test
	void testCreateCourseGradeWithPassed() {
		Course course = new Course();
		Grade grade = Grade.createCourseGrade(course, true);

		assertEquals(course, grade.getCourse());
		assertEquals(true, grade.getPassed());
		assertNull(grade.getGrade());
		assertNull(grade.getPoints());
	}

	@Test
	void testCreateCourseGradeWithGrade() {
		Course course = new Course();
		Grade grade = Grade.createCourseGrade(course, 'A');

		assertEquals(course, grade.getCourse());
		assertEquals('A', grade.getGrade());
		assertNull(grade.getPassed());
		assertNull(grade.getPoints());
	}

	@Test
	void testCreateExamGradeWithPoints() {
		Exam exam = new Exam();
		Grade grade = Grade.createExamGrade(exam, 90L);

		assertEquals(exam, grade.getExam());
		assertEquals(90L, grade.getPoints());
		assertNull(grade.getGrade());
		assertNull(grade.getPassed());
	}

	@Test
	void testCreateExamGradeWithPassed() {
		Exam exam = new Exam();
		Grade grade = Grade.createExamGrade(exam, true);

		assertEquals(exam, grade.getExam());
		assertEquals(true, grade.getPassed());
		assertNull(grade.getGrade());
		assertNull(grade.getPoints());
	}

	@Test
	void testCreateExamGradeWithGrade() {
		Exam exam = new Exam();
		Grade grade = Grade.createExamGrade(exam, 'D');

		assertEquals(exam, grade.getExam());
		assertEquals('D', grade.getGrade());
		assertNull(grade.getPassed());
		assertNull(grade.getPoints());
	}

	@Test
	void testGetGradeValue() {
		Grade grade = new Grade();

		grade.setGrade('B');
		assertEquals('B', grade.getGradeValue());
		assertNull(grade.getPassed());
		assertNull(grade.getPoints());

		grade.setPassed(true);
		assertEquals(true, grade.getGradeValue());
		assertNull(grade.getGrade());
		assertNull(grade.getPoints());

		grade.setPoints(100L);
		assertEquals(100L, grade.getGradeValue());
		assertNull(grade.getPassed());
		assertNull(grade.getGrade());
	}

	@Test
	void testSetExam() {
		Grade grade = new Grade();
		Course course = new Course();
		grade.setCourse(course);
		Exam exam = new Exam();
		grade.setExam(exam);

		assertEquals(exam, grade.getExam());
		assertNull(grade.getCourse());
	}

	@Test
	void testSetCourse() {
		Grade grade = new Grade();
		Exam exam = new Exam();
		grade.setExam(exam);
		Course course = new Course();
		grade.setCourse(course);

		assertEquals(course, grade.getCourse());
		assertNull(grade.getExam());
	}
}
