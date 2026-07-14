package examtrack.service.impl;

import examtrack.model.entity.Exam;
import examtrack.model.entity.Topic;
import examtrack.model.entity.User;
import examtrack.repository.TopicRepository;
import examtrack.service.TopicService;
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
public class TopicServiceImplTest {

	@MockitoBean
	private TopicRepository topicRepository;

	@Autowired
	private TopicService topicService;

	@TestConfiguration
	static class TopicServiceImplTestContextConfiguration {
		@Bean
		public TopicService topicService() {
			return new TopicServiceImpl();
		}
	}

	@BeforeEach
	void setUp() {
		when(topicRepository.saveAndFlush(any())).thenAnswer((Answer<Topic>) invocation -> (Topic) invocation.getArgument(0));

		when(topicRepository.saveAndFlush(any())).thenAnswer((Answer<Topic>) invocation -> (Topic) invocation.getArgument(0));
	}

	@Test
	void testFindByOwner() {
		User user = new User();
		Topic topic1 = new Topic();
		Topic topic2 = new Topic();
		when(topicRepository.findByExamCourseOwner(user)).thenReturn(Arrays.asList(topic1, topic2));

		List<Topic> result = topicService.findByOwner(user);

		verify(topicRepository, times(1)).findByExamCourseOwner(user);
		assertEquals(2, result.size());
	}

	@Test
	void testFindById() {
		Topic topic = new Topic();
		when(topicRepository.findById(1L)).thenReturn(Optional.of(topic));

		Optional<Topic> result = topicService.findById(1L);

		verify(topicRepository, times(1)).findById(1L);
		assertTrue(result.isPresent());
		assertSame(topic, result.get());
	}

	@Test
	void testFindByIdNotFound() {
		when(topicRepository.findById(any(Long.class))).thenReturn(Optional.empty());

		Optional<Topic> result = topicService.findById(99L);

		verify(topicRepository, times(1)).findById(99L);
		assertTrue(result.isEmpty());
	}

	@Test
	void testCreate() {
		Exam exam = new Exam();
		String title = "Antiderivative";
		String description = "Differentiable function F whose derivative is equal to the original function f";
		Double progress = 50.0;

		Topic created = topicService.create(exam, title, description, progress);

		verify(topicRepository, times(1)).saveAndFlush(any());
		assertEquals(exam, created.getExam());
		assertEquals(title, created.getTitle());
		assertEquals(description, created.getDescription());
		assertEquals(progress, created.getProgress());
	}

	@Test
	void testUpdate() {
		Topic topic = new Topic();
		topicService.update(topic);

		verify(topicRepository, times(1)).saveAndFlush(topic);
	}

	@Test
	void testDelete() {
		Topic topic = new Topic();
		topicService.delete(topic);

		verify(topicRepository, times(1)).delete(topic);
	}
}
