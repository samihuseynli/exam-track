package examtrack.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import examtrack.exception.UsernameExistsException;
import examtrack.model.entity.User;
import examtrack.repository.UserRepository;
import examtrack.service.UserService;

/**
 * Spring Service implementation of the {@link UserService} interface,
 * handling user lookup, password updates, and user creation. Delegates
 * data access to {@link UserRepository} and uses {@link PasswordEncoder}
 * to securely hash passwords. Throws {@link UsernameExistsException} when
 * attempting to create.html a user with a duplicate username.
 */
@Service
public class UserServiceImpl implements UserService {
	@Autowired
	private UserRepository repository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<User> findByUsername(String username) {
		User user = repository.findByUsername(username);

		if (user == null) {
			return Optional.empty();
		}

		return Optional.of(user);
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Hashes the new password before saving the {@code user} entity.
	 * </p>
	 */
	@Override
	public void updatePassword(User user, String newPassword) {
		String hash = passwordEncoder.encode(newPassword);
		user.setPassword(hash);
		repository.saveAndFlush(user);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public User create(String username, String password) throws UsernameExistsException {
		return create(username, password, User.Role.USER);
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Attempts to save a new {@code User} entity with the specified role.
	 * Catches {@link DataIntegrityViolationException} to detect duplicate
	 * usernames and rethrows as {@link UsernameExistsException}.
	 * </p>
	 */
	@Override
	public User create(String username, String password, User.Role role) throws UsernameExistsException {
		User entity = new User();
		entity.setUsername(username);
		entity.setPassword(passwordEncoder.encode(password));
		entity.setRole(role);

		try {
			return repository.saveAndFlush(entity);
		} catch (DataIntegrityViolationException e) {
			throw new UsernameExistsException(e);
		}
	}
}
