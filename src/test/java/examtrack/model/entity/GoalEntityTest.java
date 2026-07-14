package examtrack.model.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class GoalEntityTest {

	@Test
	void testCreateGoalWithBasicFields() {
		Topic topic = new Topic();
		topic.setTitle("Polymorphism");

		LocalDateTime start = LocalDateTime.parse("2023-10-01T09:00:00");
		LocalDateTime end = LocalDateTime.parse("2023-10-15T17:00:00");

		Goal goal = new Goal();
		goal.setTopic(topic);
		goal.setStart(start);
		goal.setEnd(end);

		assertEquals(topic, goal.getTopic());
		assertEquals("Polymorphism", goal.getTopic().getTitle());
		assertEquals(start, goal.getStart());
		assertEquals(end, goal.getEnd());
		assertNull(goal.getId());
	}

	@Test
	void testGoalTopicRelationship() {
		Topic topic = new Topic();
		topic.setTitle("Inheritance");

		Goal goal = new Goal();
		goal.setTopic(topic);

		assertEquals(topic, goal.getTopic());
		assertEquals("Inheritance", goal.getTopic().getTitle());
	}

	@Test
	void testDateTimeRanges() {
		LocalDateTime start = LocalDateTime.parse("2023-11-01T08:00:00");
		LocalDateTime end = LocalDateTime.parse("2023-11-30T18:00:00");

		Goal goal = new Goal();
		goal.setStart(start);
		goal.setEnd(end);

		assertEquals(start, goal.getStart());
		assertEquals(end, goal.getEnd());
		assertTrue(goal.getEnd().isAfter(goal.getStart()));
	}

	@Test
	void testEqualsAndHashCode() {
		Goal goal1 = new Goal();
		goal1.setId(1L);
		goal1.setStart(LocalDateTime.parse("2023-09-01T00:00:00"));
		goal1.setEnd(LocalDateTime.parse("2023-09-30T23:59:59"));

		Goal goal2 = new Goal();
		goal2.setId(1L);
		goal2.setStart(LocalDateTime.parse("2023-09-01T00:00:00"));
		goal2.setEnd(LocalDateTime.parse("2023-09-30T23:59:59"));

		Goal goal3 = new Goal();
		goal3.setId(2L);
		goal3.setStart(LocalDateTime.parse("2023-10-01T00:00:00"));
		goal3.setEnd(LocalDateTime.parse("2023-10-31T23:59:59"));

		assertEquals(goal1, goal2);
		assertNotEquals(goal1, goal3);
		assertEquals(goal1.hashCode(), goal2.hashCode());
		assertNotEquals(goal1.hashCode(), goal3.hashCode());
	}

	@Test
	void testToString() {
		Goal goal = new Goal();
		goal.setId(1L);
		goal.setStart(LocalDateTime.parse("2023-12-01T09:00:00"));
		goal.setEnd(LocalDateTime.parse("2023-12-15T17:00:00"));

		Topic topic = new Topic();
		topic.setTitle("Final Review");
		goal.setTopic(topic);

		String toString = goal.toString();
		assertTrue(toString.contains("1"));
		assertTrue(toString.contains("2023-12-01T09:00"));
		assertTrue(toString.contains("2023-12-15T17:00"));
		assertTrue(toString.contains("Final Review"));
	}

	@Test
	void testNotNullConstraints() {
		Goal goal = new Goal();
		Topic topic = new Topic();
		LocalDateTime now = LocalDateTime.now();

		goal.setTopic(topic);
		goal.setStart(now);
		goal.setEnd(now.plusDays(7));

		assertNotNull(goal.getTopic());
		assertNotNull(goal.getStart());
		assertNotNull(goal.getEnd());
	}

	@Test
	void testBidirectionalRelationship() {
		Topic topic = new Topic();
		Goal goal = new Goal();

		goal.setTopic(topic);
		topic.setGoal(goal);

		assertEquals(topic, goal.getTopic());
		assertEquals(goal, topic.getGoal());
	}
}
