package examtrack.service;

import examtrack.model.entity.Exam;
import examtrack.model.entity.Topic;
import examtrack.model.entity.User;

/**
 * Defines operations for generating and retrieving iCalendar (ICS) data for a user's exams and topics.
 * This allows users to subscribe to their schedule in external calendar applications.
 */
public interface ICalService {
	/**
	 * Retrieves the unique iCalendar subscription UUID for a given {@link User}.
	 * If the user does not have a UUID yet, a new one is generated and persisted.
	 *
	 * @param user The {@link User} for whom to retrieve the UUID.
	 * @return The user's unique iCalendar UUID as a String.
	 */
	String getICalUUID(User user);

	/**
	 * Generates a new iCalendar UUID for a given {@link User}, replacing any existing one.
	 * It is useful for invalidating old calendar URLs.
	 *
	 * @param user The {@link User} for whom to generate a new UUID.
	 * @return The newly generated iCalendar UUID as a String.
	 */
	String regenerateUUID(User user);

	/**
	 * Generates and returns the iCalendar (ICS) file content as a String for a given subscription UUID.
	 * The calendar will contain all relevant {@link Exam} and {@link Topic} events for the associated user.
	 *
	 * @param uuid The unique iCalendar subscription UUID.
	 * @return A String containing the full ICS calendar data.
	 * @throws IllegalArgumentException if no user is found for the given UUID.
	 */
	String getIcs(String uuid);

}
