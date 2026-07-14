package examtrack.service.impl;

import examtrack.model.entity.Exam;
import examtrack.model.entity.Topic;
import examtrack.model.entity.User;
import examtrack.repository.TopicRepository;
import examtrack.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

/**
 * Spring Service implementation of the {@link TopicService} interface,
 * providing CRUD operations for {@link Topic} entities. Delegates data access
 * to {@link TopicRepository}.
 */
@Service
public class TopicServiceImpl implements TopicService {
	@Autowired
	private TopicRepository topicRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Topic> findByOwner(User user) {
		return topicRepository.findByExamCourseOwner(user);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Topic> findById(Long id) {
		return topicRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Topic create(Exam exam, String title, String description, Double progress) {
		Topic topic = new Topic();
		topic.setExam(exam);
		topic.setTitle(title);
		topic.setDescription(description);
		topic.setProgress(progress);
		return topicRepository.saveAndFlush(topic);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(Topic topic) {
		topicRepository.saveAndFlush(topic);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void delete(Topic topic) {
		topicRepository.delete(topic);
	}

}
