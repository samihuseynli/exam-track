package examtrack.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import examtrack.exception.UsernameExistsException;
import examtrack.model.form.SignUpForm;
import examtrack.service.UserService;
import jakarta.validation.Valid;

/**
 * Controller responsible for handling user signup requests.
 * Renders the signup form and processes form submissions.
 */
@Controller
public class SignupController {
	private final UserService userService;

	@Autowired
	public SignupController(UserService userService) {
		this.userService = userService;
	}

	/**
	 * Handles GET requests to "/signup" by displaying the signup form.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "signup" to render the signup page
	 */
	@GetMapping("/signup")
	public String handle(Model model) {
		model.addAttribute("form", new SignUpForm());

		return "signup";
	}

	/**
	 * Handles POST requests to "/signup" by processing the submitted signup form.
	 * Validates form fields, attempts to create.html a new user, and handles
	 * a duplicate username scenario.
	 *
	 * @param form          the {@link SignUpForm} containing user-submitted data
	 * @param bindingResult holds the result of validation and binding for the signup form
	 * @return a redirect to the login page with "registered" on successful signup,
	 * or returns "signup" if validation errors occur or username is taken
	 */
	@PostMapping("/signup")
	public String process(@Valid @ModelAttribute("form") SignUpForm form, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "signup";
		}

		try {
			userService.create(form.getUsername(), form.getPassword());
		} catch (UsernameExistsException e) {
			bindingResult.addError(new FieldError("form", "username", form.getUsername(), false, null, null, "This username is already taken."));
			return "signup";
		}

		return "redirect:/login?registered";
	}
}
