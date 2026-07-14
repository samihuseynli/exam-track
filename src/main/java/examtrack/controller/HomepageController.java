package examtrack.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller responsible for rendering the application’s homepage.
 * Maps the root URL ("/") to the "index" view.
 */
@Controller
public class HomepageController {

	/**
	 * Handles GET requests to the root URL ("/") and returns the
	 * logical view name "index" to render the homepage.
	 *
	 * @return the view name "index"
	 */
	@GetMapping("/")
	public String handle() {
		return "index";
	}
}
