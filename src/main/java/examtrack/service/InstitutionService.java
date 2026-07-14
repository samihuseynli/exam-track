package examtrack.service;

import examtrack.model.entity.Institution;
import examtrack.model.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Defines CRUD operations for {@link Institution}.
 */
public interface InstitutionService {
	/**
	 * Finds all {@link Institution} entities owned by a specific {@link User}.
	 *
	 * @param owner The {@link User} who owns the institutions.
	 * @return A {@link List} of {@link Institution} entities owned by the user.
	 */
	List<Institution> findByOwner(User owner);

	/**
	 * Retrieves all {@link Institution} entities.
	 *
	 * @return A {@link List} of all {@link Institution} entities.
	 */
	List<Institution> findAll();

	/**
	 * Retrieves the list of {@link User} members for a given {@link Institution}.
	 *
	 * @param institution The {@link Institution} to retrieve members from.
	 * @return A {@link List} of {@link User} members of the institution.
	 */
	List<User> findMembers(Institution institution);

	/**
	 * Finds an {@link Institution} by its id.
	 *
	 * @param id The ID of the institution to find.
	 * @return An {@link Optional} containing the {@link Institution} if found, or empty otherwise.
	 */
	Optional<Institution> findById(long id);

	/**
	 * Checks if a specific {@link User} is a member of the given {@link Institution}.
	 *
	 * @param institution The {@link Institution} to check membership in.
	 * @param user        The {@link User} to check for membership.
	 * @return {@code true} if the user is a member, {@code false} otherwise.
	 */
	boolean contains(Institution institution, User user);

	/**
	 * Adds a {@link User} as a member to the specified {@link Institution}.
	 *
	 * @param member      The {@link User} to add as a member.
	 * @param institution The {@link Institution} to add the member to.
	 * @return {@code true} if the member was added successfully, {@code false} if the user was already a member.
	 */
	boolean addMember(User member, Institution institution);

	/**
	 * Removes a {@link User} from the specified {@link Institution}.
	 *
	 * @param member      The {@link User} to remove from the members.
	 * @param institution The {@link Institution} to remove the member from.
	 * @return {@code true} if the member was removed successfully, {@code false} if the user was not a member or is the owner.
	 */
	boolean removeMember(User member, Institution institution);

	/**
	 * Creates a new {@link Institution} with the given details and sets the owner as its initial member.
	 *
	 * @param owner       The {@link User} who will own the institution.
	 * @param name        The name of the institution.
	 * @param description A description for the institution.
	 * @return The newly created and persisted {@link Institution} entity.
	 */
	Institution create(User owner, String name, String description);

	/**
	 * Updates an existing {@link Institution}.
	 *
	 * @param institution The {@link Institution} entity with updated information.
	 */
	void update(Institution institution);

	/**
	 * Deletes an {@link Institution}.
	 *
	 * @param institution The {@link Institution} entity to delete.
	 */
	void delete(Institution institution);
}
