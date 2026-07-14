package examtrack.service.impl;

import examtrack.model.entity.Goal;
import examtrack.model.entity.Topic;
import examtrack.repository.GoalRepository;
import examtrack.repository.TopicRepository;
import examtrack.service.GoalService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Spring Service implementation of the {@link GoalService} interface,
 * providing CRUD operations for {@link Goal} entities. Delegates data access
 * to {@link GoalRepository}.
 * relationship upon deletion.
 */
@Service
public class GoalServiceImpl implements GoalService {
	@Autowired
	private GoalRepository goalRepository;

	@Autowired
	private TopicRepository topicRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Goal> findById(Long id) {
		return goalRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Goal create(Topic topic, LocalDateTime start, LocalDateTime end) {
		Goal goal = new Goal();
		goal.setTopic(topic);
		goal.setStart(start);
		goal.setEnd(end);
		return goalRepository.saveAndFlush(goal);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(Goal goal) {
		goalRepository.saveAndFlush(goal);
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Before deleting, this method clears the goal reference in Topic
	 * to ensure that the owning topic no longer holds a stale pointer to the
	 * to-be-deleted goal.
	 * </p>
	 *
	 * @throws EntityNotFoundException if no goal with the given ID exists
	 */
	@Override
	public void delete(Long id) {
		Goal goal = goalRepository.findById(id)
			.orElseThrow(() -> new EntityNotFoundException("Goal not found"));

		Topic topic = goal.getTopic();
		if (topic != null) {
			topic.setGoal(null);
			topicRepository.saveAndFlush(topic);
		}

		goalRepository.deleteById(id);
	}
}
