package examtrack.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.stereotype.Service;
import examtrack.service.UserService;

@Service
public class UserDetailsPasswordServiceImpl implements UserDetailsPasswordService {
	@Autowired
	private UserService userService;

	@Override
	public UserDetails updatePassword(UserDetails user, String newPassword) {
		userService.updatePassword(((examtrack.security.UserDetails) user).getUser(), newPassword);

		return user;
	}
}
