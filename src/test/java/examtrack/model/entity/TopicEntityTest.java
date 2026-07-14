package examtrack.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TopicEntityTest {

	@Test
	void testCreateTopicWithTitle() {
		Topic topic = new Topic();
		topic.setTitle("Abstract class");

		assertEquals("Abstract class", topic.getTitle());
		assertNull(topic.getDescription());
		assertEquals(0.0, topic.getProgress());
	}

	@Test
	void testCreateTopicWithTitleAndDescription() {
		Topic topic = new Topic();
		topic.setTitle("Definite integral");
		topic.setDescription("The area under a curve between two fixed limits");

		assertEquals("Definite integral", topic.getTitle());
		assertEquals("The area under a curve between two fixed limits", topic.getDescription());
		assertEquals(0.0, topic.getProgress());
	}

	@Test
	void testCreateTopicWithValidValues(){
		Exam exam = new Exam();
		Topic topic = new Topic(exam, "Unit Tests", null);

		assertEquals(exam, topic.getExam());
		assertEquals("Unit Tests", topic.getTitle());
		assertNull(topic.getDescription());
		assertEquals(0.0, topic.getProgress());
	}


	@Test
	void testSetGoal() {
		Goal goal = new Goal();
		Topic topic = new Topic();
		topic.setGoal(goal);

		assertEquals(goal, topic.getGoal());
	}
}
