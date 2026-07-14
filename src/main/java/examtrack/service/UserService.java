package examtrack.service;

import java.util.Optional;
import examtrack.exception.UsernameExistsException;
import examtrack.model.entity.User;

/**
 * Defines user-related operations such as lookup, password updates, and user creation.
 * <p>
 * Implementations should enforce uniqueness of usernames and handle password hashing.
 * </p>
 */
public interface UserService {
	/**
	 * Finds a {@link User} by their username.
	 *
	 * @param username the unique username to search for
	 * @return an {@link Optional} containing the {@link User} if found, or empty if not
	 */
	Optional<User> findByUsername(String username);

	/**
	 * Updates the password for the given {@link User}.
	 * <p>
	 * The new password should be stored as a securely hashed value.
	 * </p>
	 *
	 * @param user        the {@link User} whose password is being updated
	 * @param newPassword the raw new password to hash and save
	 */
	void updatePassword(User user, String newPassword);

	/**
	 * Creates a new {@link User} with the default role {@code USER}.
	 *
	 * @param username the desired unique username for the new user
	 * @param password the raw password, which will be hashed before storing
	 * @return the newly created {@link User} entity
	 * @throws UsernameExistsException if the username is already in use
	 */
	User create(String username, String password) throws UsernameExistsException;

	/**
	 * Creates a new {@link User} with the specified role.
	 *
	 * @param username the desired unique username for the new user
	 * @param password the raw password, which will be hashed before storing
	 * @param role     the role to assign to the new user (e.g., USER, ADMIN)
	 * @return the newly created {@link User} entity
	 * @throws UsernameExistsException if the username is already in use
	 */
	User create(String username, String password, User.Role role) throws UsernameExistsException;
}
