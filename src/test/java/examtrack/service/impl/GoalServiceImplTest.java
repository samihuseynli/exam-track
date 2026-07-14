package examtrack.service.impl;

import examtrack.model.entity.Goal;
import examtrack.model.entity.Topic;
import examtrack.repository.GoalRepository;
import examtrack.repository.TopicRepository;
import examtrack.service.GoalService;

import jakarta.persistence.EntityNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.beans.factory.annotation.Autowired;

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
public class GoalServiceImplTest {

	@MockitoBean
	private GoalRepository goalRepository;

	@MockitoBean
	private TopicRepository topicRepository;

	@Autowired
	private GoalService goalService;

	@TestConfiguration
	static class GoalServiceImplTestContextConfiguration {
		@Bean
		public GoalService goalService() {
			return new GoalServiceImpl();
		}
	}

	@BeforeEach
	void setUp() {
		when(goalRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(goalRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void testFindByIdFound() {
		Goal goal = new Goal();
		goal.setId(1L);
		when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));

		Optional<Goal> result = goalService.findById(1L);

		verify(goalRepository, times(1)).findById(1L);
		assertTrue(result.isPresent());
		assertEquals(goal, result.get());
	}

	@Test
	void testFindByIdNotFound() {
		when(goalRepository.findById(1L)).thenReturn(Optional.empty());

		Optional<Goal> result = goalService.findById(1L);

		verify(goalRepository, times(1)).findById(1L);
		assertTrue(result.isEmpty());
	}

	@Test
	void testCreateGoal() {
		Topic topic = new Topic();
		LocalDateTime start = LocalDateTime.now();
		LocalDateTime end = start.plusDays(5);

		Goal created = goalService.create(topic, start, end);

		verify(goalRepository, times(1)).saveAndFlush(any(Goal.class));
		assertEquals(topic, created.getTopic());
		assertEquals(start, created.getStart());
		assertEquals(end, created.getEnd());
	}


	@Test
	void testUpdate() {
		Goal goal = new Goal();

		goalService.update(goal);

		verify(goalRepository, times(1)).saveAndFlush(goal);
	}

	@Test
	void testDeleteSuccess() {
		Goal goal = new Goal();
		Topic topic = new Topic();
		goal.setTopic(topic);
		when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));

		goalService.delete(1L);

		verify(goalRepository, times(1)).findById(1L);
		verify(topicRepository, times(1)).saveAndFlush(topic);
		verify(goalRepository, times(1)).deleteById(1L);
		assertNull(topic.getGoal());
	}

	@Test
	void testDeleteGoalWithoutTopic() {
		Goal goal = new Goal();
		goal.setTopic(null);
		when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));

		goalService.delete(1L);

		verify(goalRepository, times(1)).findById(1L);
		verify(topicRepository, never()).saveAndFlush(any());
		verify(goalRepository, times(1)).deleteById(1L);
	}

	@Test
	void testDeleteGoalNotFound() {
		when(goalRepository.findById(1L)).thenReturn(Optional.empty());

		EntityNotFoundException thrown = assertThrows(EntityNotFoundException.class, () -> goalService.delete(1L));

		verify(goalRepository, times(1)).findById(1L);
		assertEquals("Goal not found", thrown.getMessage());
	}
}
