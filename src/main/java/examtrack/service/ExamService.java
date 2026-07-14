package examtrack.service;

import examtrack.model.entity.Course;
import examtrack.model.entity.Exam;
import examtrack.model.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Defines CRUD operations for {@link Exam} entities.
 * <p>
 * An Exam is always associated with a {@link Course}, and only the owner
 * of the course (and by extension the exam) may perform operations on it.
 * </p>
 */
public interface ExamService {
	/**
	 * Retrieves all exams whose associated course is owned by the specified user.
	 *
	 * @param owner the {@link User} who owns the courses whose exams should be fetched
	 * @return a {@code List} of {@link Exam} entities belonging to courses owned by {@code owner}
	 */
	List<Exam> findByOwner(User owner);

	/**
	 * Finds an {@link Exam} by its unique identifier.
	 *
	 * @param id the primary key of the exam to retrieve
	 * @return an {@link Optional} containing the {@link Exam} if found, or empty if not
	 */
	Optional<Exam> findById(Long id);

	/**
	 * Creates and persists a new {@link Exam} under the specified {@link Course}.
	 *
	 * @param course      the course to which the new exam will belong
	 * @param date        the scheduled date and time for the exam
	 * @param description a textual description or notes for the exam
	 * @return the saved {@link Exam} entity
	 */
	Exam create(Course course, LocalDateTime date, String description);

	/**
	 * Updates an existing {@link Exam} in the database. Any changes to fields
	 * (date, description, etc.) should have been applied to the passed {@code exam}
	 * instance before calling this method.
	 *
	 * @param exam the {@link Exam} entity with updated data
	 */
	void update(Exam exam);

	/**
	 * Deletes the specified {@link Exam} from the database.
	 *
	 * @param exam the {@link Exam} entity to remove
	 */
	void delete(Exam exam);
}
