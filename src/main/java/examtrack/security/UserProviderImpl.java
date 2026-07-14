package examtrack.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import examtrack.model.entity.User;

@Component
public class UserProviderImpl implements UserProvider {
	@Override
	public User getUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
			return null;
		}

		UserDetails details = (UserDetails) authentication.getPrincipal();

		return details.getUser();
	}
	
}
