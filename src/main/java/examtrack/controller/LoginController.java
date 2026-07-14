package examtrack.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * Controller responsible for rendering and handling the login page.
 * Maps requests to "/login" and provides feedback for login errors, logout,
 * and registration success.
 */
@Controller
public class LoginController {
	/**
	 * Handles GET requests to "/login" and populates the model with flags
	 * indicating whether there was a login error, a successful logout, or
	 * a recent registration.
	 *
	 * @param error      Optional query parameter present if a login error occurred
	 * @param logout     Optional query parameter present after a successful logout
	 * @param registered Optional query parameter present after successful registration
	 * @param model      the Spring MVC model to which attributes are added
	 * @return the logical view name "login" to render the login page
	 */
	@RequestMapping("/login")
	public String login(@RequestParam("error") Optional<String> error, @RequestParam("logout") Optional<String> logout, @RequestParam("registered") Optional<String> registered, Model model) {
		model.addAttribute("loginError", error.isPresent());
		model.addAttribute("logout", logout.isPresent());
		model.addAttribute("registered", registered.isPresent());

		return "login";
	}
}
