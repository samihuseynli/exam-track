package examtrack.model.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ExamEntityTest {

	@Test
	void testCreateExamWithBasicFields() {
		Course course = new Course();
		LocalDateTime examDate = LocalDateTime.now();

		Exam exam = new Exam();
		exam.setDate(examDate);
		exam.setCourse(course);
		exam.setDescription("Final exam");

		assertEquals(examDate, exam.getDate());
		assertEquals(course, exam.getCourse());
		assertEquals("Final exam", exam.getDescription());
		assertNull(exam.getId());
		assertNull(exam.getGrade());
		assertNull(exam.getTopics());
	}

	@Test
	void testCreateExamWithAllFields() {
		Course course = new Course();
		course.setName("Mathematics");

		LocalDateTime examDate = LocalDateTime.parse("2023-12-15T09:00:00");

		Grade grade = new Grade();
		grade.setGrade('A');

		Topic topic1 = new Topic();
		topic1.setTitle("Algebra");
		Topic topic2 = new Topic();
		topic2.setTitle("Geometry");
		List<Topic> topics = new ArrayList<>();
		topics.add(topic1);
		topics.add(topic2);

		Exam exam = new Exam();
		exam.setDate(examDate);
		exam.setCourse(course);
		exam.setDescription("Year-end comprehensive exam");
		exam.setGrade(grade);
		exam.setTopics(topics);

		assertEquals(examDate, exam.getDate());
		assertEquals(course, exam.getCourse());
		assertEquals("Mathematics", exam.getCourse().getName());
		assertEquals("Year-end comprehensive exam", exam.getDescription());
		assertEquals(grade, exam.getGrade());
		assertEquals('A', exam.getGrade().getGrade());
		assertEquals(2, exam.getTopics().size());
		assertEquals("Algebra", exam.getTopics().get(0).getTitle());
		assertEquals("Geometry", exam.getTopics().get(1).getTitle());
	}

	@Test
	void testExamCourseRelationship() {
		Course course = new Course();
		course.setAbbreviation("CS101");

		Exam exam = new Exam();
		exam.setCourse(course);

		assertEquals(course, exam.getCourse());
		assertEquals("CS101", exam.getCourse().getAbbreviation());
	}

	@Test
	void testExamGradeRelationship() {
		Exam exam = new Exam();
		Grade grade = new Grade();
		grade.setExam(exam);
		exam.setGrade(grade);

		assertEquals(grade, exam.getGrade());
		assertEquals(exam, exam.getGrade().getExam());
	}

	@Test
	void testExamTopicsRelationship() {
		Exam exam = new Exam();

		Topic topic1 = new Topic();
		topic1.setExam(exam);
		topic1.setTitle("Inheritance");

		Topic topic2 = new Topic();
		topic2.setExam(exam);
		topic2.setTitle("Polymorphism");

		List<Topic> topics = new ArrayList<>();
		topics.add(topic1);
		topics.add(topic2);
		exam.setTopics(topics);

		assertEquals(2, exam.getTopics().size());
		assertEquals("Inheritance", exam.getTopics().get(0).getTitle());
		assertEquals("Polymorphism", exam.getTopics().get(1).getTitle());
		assertEquals(exam, exam.getTopics().get(0).getExam());
		assertEquals(exam, exam.getTopics().get(1).getExam());
	}

	@Test
	void testNullableDescription() {
		Exam exam = new Exam();
		exam.setDate(LocalDateTime.now());
		exam.setCourse(new Course());

		// Explicitly set null description
		exam.setDescription(null);

		assertNull(exam.getDescription());
	}

	@Test
	void testEqualsAndHashCode() {
		Exam exam1 = new Exam();
		exam1.setId(1L);
		exam1.setDate(LocalDateTime.parse("2023-12-15T09:00:00"));

		Exam exam2 = new Exam();
		exam2.setId(1L);
		exam2.setDate(LocalDateTime.parse("2023-12-15T09:00:00"));

		Exam exam3 = new Exam();
		exam3.setId(2L);
		exam3.setDate(LocalDateTime.parse("2023-12-16T09:00:00"));

		assertEquals(exam1, exam2);
		assertNotEquals(exam1, exam3);
		assertEquals(exam1.hashCode(), exam2.hashCode());
		assertNotEquals(exam1.hashCode(), exam3.hashCode());
	}

	@Test
	void testToString() {
		Exam exam = new Exam();
		exam.setId(1L);
		exam.setDate(LocalDateTime.parse("2023-12-15T09:00:00"));
		exam.setDescription("Midterm exam");

		String toString = exam.toString();
		assertTrue(toString.contains("1"));
		assertTrue(toString.contains("2023-12-15T09:00"));
		assertTrue(toString.contains("Midterm exam"));
	}
}
