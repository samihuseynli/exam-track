package examtrack.service;

import examtrack.model.entity.CourseTemplate;
import examtrack.model.entity.ExamTemplate;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Defines CRUD operations for {@link ExamTemplate}.
 */
public interface ExamTemplateService {
	/**
	 * Finds an {@link ExamTemplate} by its id.
	 *
	 * @param id The ID of the exam template to find.
	 * @return An {@link Optional} containing the {@link ExamTemplate} if found, or empty otherwise.
	 */
	Optional<ExamTemplate> findById(long id);

	/**
	 * Creates a new {@link ExamTemplate} with the given details.
	 *
	 * @param courseTemplate The {@link CourseTemplate} this exam template is associated with.
	 * @param date           The date and time of the exam template.
	 * @param description    A description for the exam template.
	 * @return The newly created and persisted {@link ExamTemplate} entity.
	 */
	ExamTemplate create(CourseTemplate courseTemplate, LocalDateTime date, String description);

	/**
	 * Updates an existing {@link ExamTemplate}.
	 *
	 * @param examTemplate The {@link ExamTemplate} entity with updated information.
	 */
	void update(ExamTemplate examTemplate);

	/**
	 * Deletes an {@link ExamTemplate}.
	 *
	 * @param examTemplate The {@link ExamTemplate} entity to delete.
	 */
	void delete(ExamTemplate examTemplate);
}
