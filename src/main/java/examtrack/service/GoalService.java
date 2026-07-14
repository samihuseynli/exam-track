package examtrack.service;

import examtrack.model.entity.Goal;
import examtrack.model.entity.Topic;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Defines CRUD operations for {@link Goal} entities.
 * <p>
 * A {@link Goal} is always associated with a {@link Topic}.
 * </p>
 */
public interface GoalService {
	/**
	 * Finds a {@link Goal} by its unique identifier.
	 *
	 * @param id the primary key of the goal to retrieve
	 * @return an {@link Optional} containing the {@link Goal} if found, or empty if not
	 */
	Optional<Goal> findById(Long id);

	/**
	 * Creates and persists a new {@link Goal} under the specified {@link Topic}.
	 *
	 * @param topic the topic to which the new goal will belong
	 * @param start the start date/time of the goal
	 * @param end   the end date/time of the goal
	 * @return the saved {@link Goal} entity
	 */
	Goal create(Topic topic, LocalDateTime start, LocalDateTime end);

	/**
	 * Updates an existing {@link Goal} in the database. Any changes to fields
	 * (start, end, etc.) should have been applied to the passed {@code goal}
	 * instance before calling this method.
	 *
	 * @param goal the {@link Goal} entity with updated data
	 */
	void update(Goal goal);

	/**
	 * Deletes the {@link Goal} with the specified ID.
	 * <p>
	 * Before deletion, any bidirectional relationships
	 * should be cleared to maintain referential integrity.
	 * </p>
	 *
	 * @param id the primary key of the goal to delete
	 */
	void delete(Long id);
}
