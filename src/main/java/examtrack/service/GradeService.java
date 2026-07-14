package examtrack.service;

import examtrack.model.entity.Course;
import examtrack.model.entity.Exam;
import examtrack.model.entity.Grade;
import examtrack.model.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Defines CRUD operations for {@link Grade} entities.
 * <p>
 * A {@link Grade} may be associated either with an {@link Exam} or a {@link Course},
 * and only the owner of the corresponding course/exam may perform operations on it.
 * </p>
 */
public interface GradeService {
	/**
	 * Retrieves all grades belonging to courses or exams owned by the specified user.
	 *
	 * @param owner the {@link User} whose grades should be fetched
	 * @return a {@code List} of {@link Grade} entities owned by {@code owner}
	 */
	List<Grade> findByOwner(User owner);

	/**
	 * Finds a {@link Grade} by its unique identifier.
	 *
	 * @param id the primary key of the grade to retrieve
	 * @return an {@link Optional} containing the {@link Grade} if found, or empty if not
	 */
	Optional<Grade> findById(Long id);

	/**
	 * Creates and persists a new {@link Grade} associated with the specified {@link Exam}.
	 * The {@code grade} parameter may be a {@code Long} (points), {@code Character} (letter),
	 * or {@code Boolean} (pass/fail). Throws an exception if the type is not supported
	 * or if a grade for the exam already exists.
	 *
	 * @param exam        the {@link Exam} to which the new grade will belong
	 * @param grade       the grade value (Long, Character, or Boolean)
	 * @param date        the date/time when the grade is recorded
	 * @param description a textual description or notes for the grade
	 * @return the saved {@link Grade} entity
	 * @throws IllegalArgumentException if the provided grade type is not supported
	 * @throws IllegalStateException    if a grade for the exam already exists
	 */
	Grade create(Exam exam, Object grade, LocalDateTime date, String description);

	/**
	 * Creates and persists a new {@link Grade} associated with the specified {@link Course}.
	 * The {@code grade} parameter may be a {@code Long} (points), {@code Character} (letter),
	 * or {@code Boolean} (pass/fail). Throws an exception if the type is not supported.
	 *
	 * @param course      the {@link Course} to which the new grade will belong
	 * @param grade       the grade value (Long, Character, or Boolean)
	 * @param date        the date/time when the grade is recorded
	 * @param description a textual description or notes for the grade
	 * @return the saved {@link Grade} entity
	 * @throws IllegalArgumentException if the provided grade type is not supported
	 */
	Grade create(Course course, Object grade, LocalDateTime date, String description);

	/**
	 * Updates an existing {@link Grade} in the database. Any changes to fields
	 * (value, date, description, etc.) should have been applied to the passed {@code grade}
	 * instance before calling this method.
	 *
	 * @param grade the {@link Grade} entity with updated data
	 */
	void update(Grade grade);

	/**
	 * Deletes the specified {@link Grade} from the database.
	 * If the grade is associated with an {@link Exam}, clears the {@code exam.grading} relationship first.
	 *
	 * @param grade the {@link Grade} entity to remove
	 */
	void delete(Grade grade);
}
