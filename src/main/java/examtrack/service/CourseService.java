package examtrack.service;

import java.util.List;
import java.util.Optional;

import examtrack.model.entity.Course;
import examtrack.model.entity.User;
import examtrack.model.form.CourseTemplateAcquireForm;

/**
 * Defines CRUD operations for {@link Course} entities.
 * <p>
 * A Course is always associated with a {@link User} (its owner), and only
 * the owner may perform operations on it.
 * </p>
 */
public interface CourseService {
	/**
	 * Retrieves all courses owned by the specified user.
	 *
	 * @param owner the {@link User} whose courses will be fetched
	 * @return a {@code List} of {@link Course} entities owned by the given user
	 */
	List<Course> findByOwner(User owner);

	/**
	 * Finds a course by its unique identifier.
	 *
	 * @param id the ID of the {@link Course} to find
	 * @return an {@link Optional} containing the {@link Course} if found, or empty if not
	 */
	Optional<Course> findById(Long id);

	/**
	 * Creates a new course with the specified owner, abbreviation, and name.
	 * Persists the new course entity and returns the saved instance.
	 *
	 * @param owner        the {@link User} who will own the new course
	 * @param abbreviation the short abbreviation for the course
	 * @param name         the full name of the course
	 * @return the saved {@link Course} entity
	 */
	Course create(User owner, String abbreviation, String name);

	Course create(User owner, CourseTemplateAcquireForm courseTemplateAcquireForm);

	/**
	 * Updates an existing course by saving the provided course entity.
	 * If the course does not exist, this operation will behave like a save.
	 *
	 * @param course the {@link Course} entity with updated fields to persist
	 */
	void update(Course course);

	/**
	 * Deletes the specified course entity from the database.
	 *
	 * @param course the {@link Course} entity to delete
	 */
	void delete(Course course);
}
