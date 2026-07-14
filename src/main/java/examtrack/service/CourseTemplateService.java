package examtrack.service;

import examtrack.model.entity.CourseTemplate;
import examtrack.model.entity.Institution;
import examtrack.model.entity.User;

import java.util.Optional;

/**
 * Defines CRUD operations for {@link CourseTemplate}.
 */
public interface CourseTemplateService {
	/**
	 * Finds a {@link CourseTemplate} by its id.
	 *
	 * @param id The ID of the course template to find.
	 * @return An {@link Optional} containing the {@link CourseTemplate} if found, or empty otherwise.
	 */
	Optional<CourseTemplate> findById(long id);

	/**
	 * Creates a new {@link CourseTemplate} with the given details.
	 *
	 * @param owner        The {@link User} who owns this course template.
	 * @param institution  The {@link Institution} this course template belongs to.
	 * @param abbreviation The abbreviation for the course template.
	 * @param name         The full name of the course template.
	 * @return The newly created {@link CourseTemplate} entity.
	 */
	CourseTemplate create(User owner, Institution institution, String abbreviation, String name);

	/**
	 * Updates an existing {@link CourseTemplate}.
	 *
	 * @param courseTemplate The {@link CourseTemplate} entity with updated information.
	 */
	void update(CourseTemplate courseTemplate);

	/**
	 * Deletes a {@link CourseTemplate}.
	 *
	 * @param courseTemplate The {@link CourseTemplate} entity to delete.
	 */
	void delete(CourseTemplate courseTemplate);
}
