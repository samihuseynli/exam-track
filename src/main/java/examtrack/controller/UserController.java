package examtrack.controller;

import examtrack.model.entity.User;
import examtrack.security.UserProvider;
import examtrack.service.ICalService;
import examtrack.service.InstitutionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Controller for user-specific actions, such as viewing user-related resources.
 */
@Controller
@RequestMapping("u/user")
@AllArgsConstructor
public class UserController {

	private final UserProvider userProvider;
	private final ICalService ICalService;
	private final InstitutionService institutionService;

	/**
	 * Handles GET requests to list all institutions owned by the authenticated user.
	 *
	 * @param model the Spring MVC model
	 * @return the view name for the institution list
	 */
	@GetMapping("/institution/")
	public String listInstitutions(Model model) {
		var user = getUser();

		model.addAttribute("institutions", institutionService.findByOwner(user));

		return "institution/list";
	}

	@GetMapping("/profile/")
	public String getOwnProfile(Model model) {
		var user = getUser();

		var uuid = ICalService.getICalUUID(user);

		final String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
		var url = baseUrl + "/ical/" + uuid;

		model.addAttribute("username", user.getUsername());
		model.addAttribute("icalUrl", url);

		return "user/profile";
	}

	private User getUser() {
		return ControllerUtility.getUser(userProvider);
	}
}
