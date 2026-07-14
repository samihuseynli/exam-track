package examtrack.model.entity;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class CourseEntityTest {

	@Test
	void testCreateCourseWithBasicFields() {
		User owner = new User();
		Course course = new Course();
		course.setOwner(owner);
		course.setAbbreviation("CS101");
		course.setName("Computer Science Basics");

		assertEquals(owner, course.getOwner());
		assertEquals("CS101", course.getAbbreviation());
		assertEquals("Computer Science Basics", course.getName());
		assertNull(course.getId());
		assertNull(course.getExams());
		assertNull(course.getGrades());
	}

	@Test
	void testCreateCourseWithAllFields() {
		User owner = new User();
		owner.setUsername("professorX");

		Exam exam1 = new Exam();
		Exam exam2 = new Exam();
		List<Exam> exams = new ArrayList<>();
		exams.add(exam1);
		exams.add(exam2);

		Grade grade1 = new Grade();
		Grade grade2 = new Grade();
		List<Grade> grades = new ArrayList<>();
		grades.add(grade1);
		grades.add(grade2);

		Course course = new Course();
		course.setOwner(owner);
		course.setAbbreviation("MATH202");
		course.setName("Advanced Mathematics");
		course.setExams(exams);
		course.setGrades(grades);

		assertEquals(owner, course.getOwner());
		assertEquals("professorX", course.getOwner().getUsername());
		assertEquals("MATH202", course.getAbbreviation());
		assertEquals("Advanced Mathematics", course.getName());
		assertEquals(2, course.getExams().size());
		assertEquals(2, course.getGrades().size());
		assertSame(exam1, course.getExams().get(0));
		assertSame(exam2, course.getExams().get(1));
		assertSame(grade1, course.getGrades().get(0));
		assertSame(grade2, course.getGrades().get(1));
	}

	@Test
	void testAddExamToCourse() {
		Course course = new Course();
		Exam exam = new Exam();
		exam.setCourse(course);

		List<Exam> exams = new ArrayList<>();
		exams.add(exam);
		course.setExams(exams);

		assertEquals(1, course.getExams().size());
		assertSame(exam, course.getExams().get(0));
		assertSame(course, exam.getCourse());
	}

	@Test
	void testAddGradeToCourse() {
		Course course = new Course();
		Grade grade = new Grade();
		grade.setCourse(course);

		List<Grade> grades = new ArrayList<>();
		grades.add(grade);
		course.setGrades(grades);

		assertEquals(1, course.getGrades().size());
		assertSame(grade, course.getGrades().get(0));
		assertSame(course, grade.getCourse());
	}

	@Test
	void testCourseRelationships() {
		// Test bidirectional relationships
		User owner = new User();
		Course course = new Course();
		course.setOwner(owner);

		Exam exam = new Exam();
		exam.setCourse(course);

		Grade grade = new Grade();
		grade.setCourse(course);

		List<Exam> exams = new ArrayList<>();
		exams.add(exam);
		course.setExams(exams);

		List<Grade> grades = new ArrayList<>();
		grades.add(grade);
		course.setGrades(grades);

		// Verify owner relationship
		assertSame(owner, course.getOwner());

		// Verify exam relationship
		assertEquals(1, course.getExams().size());
		assertSame(exam, course.getExams().get(0));
		assertSame(course, exam.getCourse());

		// Verify grade relationship
		assertEquals(1, course.getGrades().size());
		assertSame(grade, course.getGrades().get(0));
		assertSame(course, grade.getCourse());
	}

	@Test
	void testEqualsAndHashCode() {
		Course course1 = new Course();
		course1.setId(1L);
		course1.setAbbreviation("CS101");

		Course course2 = new Course();
		course2.setId(1L);
		course2.setAbbreviation("CS101");

		Course course3 = new Course();
		course3.setId(2L);
		course3.setAbbreviation("MATH101");

		assertEquals(course1, course2);
		assertNotEquals(course1, course3);
		assertEquals(course1.hashCode(), course2.hashCode());
		assertNotEquals(course1.hashCode(), course3.hashCode());
	}

	@Test
	void testToString() {
		Course course = new Course();
		course.setId(1L);
		course.setAbbreviation("CS101");
		course.setName("Computer Science");

		String toString = course.toString();
		assertTrue(toString.contains("CS101"));
		assertTrue(toString.contains("Computer Science"));
		assertTrue(toString.contains("1"));
	}
}
