package examtrack.service;

import examtrack.model.entity.Exam;
import examtrack.model.entity.Topic;
import examtrack.model.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Defines CRUD operations for {@link Topic} entities.
 * <p>
 * A {@link Topic} is always associated with an {@link Exam}, which in turn belongs to a {@link User}.
 * Only the owner of the exam (and by extension the topic) may perform operations on it.
 * </p>
 */
public interface TopicService {
	/**
	 * Retrieves all topics whose associated exam’s course is owned by the specified user.
	 *
	 * @param user the {@link User} whose topics should be fetched
	 * @return a {@code List} of {@link Topic} entities owned by {@code user}
	 */
	List<Topic> findByOwner(User user);

	/**
	 * Finds a {@link Topic} by its unique identifier.
	 *
	 * @param id the primary key of the topic to retrieve
	 * @return an {@link Optional} containing the {@link Topic} if found, or empty if not
	 */
	Optional<Topic> findById(Long id);

	/**
	 * Creates and persists a new {@link Topic} under the specified {@link Exam}.
	 *
	 * @param exam        the {@link Exam} to which the new topic will belong
	 * @param title       the title of the topic
	 * @param description a textual description or notes for the topic
	 * @param progress    the current progress of the topic (e.g., percentage completed)
	 * @return the saved {@link Topic} entity
	 */
	Topic create(Exam exam, String title, String description, Double progress);

	/**
	 * Updates an existing {@link Topic} in the database. Any changes to fields
	 * (title, description, progress, etc.) should have been applied to the passed {@code topic}
	 * instance before calling this method.
	 *
	 * @param topic the {@link Topic} entity with updated data
	 */
	void update(Topic topic);

	/**
	 * Deletes the specified {@link Topic} from the database.
	 *
	 * @param topic the {@link Topic} entity to remove
	 */
	void delete(Topic topic);
}
