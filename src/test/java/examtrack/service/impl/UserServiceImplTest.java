package examtrack.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import examtrack.model.entity.User;
import examtrack.repository.UserRepository;
import examtrack.service.UserService;

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
public class UserServiceImplTest {
	@MockitoBean
	private UserRepository userRepository;

	@Autowired
	private UserService userService;

	@TestConfiguration
	static class UserServiceImplTestContextConfiguration {
		@Bean
		public PasswordEncoder passwordEncoder() {
			return new PasswordEncoder() {
				@Override
				public String encode(CharSequence rawPassword) {
					return rawPassword.toString();
				}
		
				@Override
				public boolean matches(CharSequence rawPassword, String encodedPassword) {
					return rawPassword.equals(encodedPassword);
				}
			};
		}

		@Bean
		public UserService userService() {
			return new UserServiceImpl();
		}
	}

	@BeforeEach
	void setUp() {
		when(userRepository.saveAndFlush(any())).thenAnswer(new Answer<User>() {
			@Override
			public User answer(InvocationOnMock invocation) throws Throwable {
				return (User) invocation.getArgument(0);
			}
		});
	}

	@Test
	void testFindByUsername() {
		User expected = new User();

		when(userRepository.findByUsername("test")).thenReturn(expected);

		Optional<User> actual = userService.findByUsername("test");

		verify(userRepository, times(1)).findByUsername("test");

		assertTrue(actual.isPresent());
		assertSame(expected, actual.get());
	}

	@Test
	void testTestFindByUsernameNotFound() {
		when(userRepository.findByUsername(anyString())).thenReturn(null);

		Optional<User> actual = userService.findByUsername("test");

		verify(userRepository, times(1)).findByUsername("test");

		assertTrue(actual.isEmpty());
	}

	@Test
	void testUpdatePassword() {
		User testUser = new User();
		testUser.setPassword("test");

		userService.updatePassword(testUser, "newpw");

		verify(userRepository, times(1)).saveAndFlush(testUser);
	}

	@Test
	void testCreateWithoutRole() {
		User actual = userService.create("test", "testpw");

		verify(userRepository, times(1)).saveAndFlush(any());

		assertEquals("test", actual.getUsername());
		assertEquals("testpw", actual.getPassword());
		assertEquals(User.Role.USER, actual.getRole());
	}

	@Test
	void testCreateWithRole() {
		User actual = userService.create("test", "testpw", User.Role.ADMIN);

		verify(userRepository, times(1)).saveAndFlush(any());

		assertEquals("test", actual.getUsername());
		assertEquals("testpw", actual.getPassword());
		assertEquals(User.Role.ADMIN, actual.getRole());
	}
}