package examtrack.controller;

import examtrack.model.entity.Goal;
import examtrack.model.form.GoalForm;
import examtrack.security.UserProvider;
import examtrack.service.GoalService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller responsible for handling all goal-related web requests,
 * including editing and deleting goals. Relies on {@code GoalService}
 * for CRUD operations and {@code UserProvider} for authentication.
 */
@Controller
@RequestMapping("u/goal")
@AllArgsConstructor
public class GoalController {
	private final GoalService goalService;

	private final UserProvider userProvider;

	/**
	 * Handles GET requests to display the form for editing an existing goal.
	 *
	 * @param id    the ID of the goal to edit
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "goal/edit" to render the edit form pre-populated with goal data
	 * @throws org.springframework.web.server.ResponseStatusException if:
	 *                                                                <ul>
	 *                                                                  <li>the user is not authenticated (HTTP 401)</li>
	 *                                                                  <li>no goal with the given ID exists (HTTP 404)</li>
	 *                                                                  <li>the current user is not the owner of the goal's topic/exam/course (HTTP 403)</li>
	 *                                                                </ul>
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Goal goal = getGoal(id);
		GoalForm goalForm = new GoalForm();

		goalForm.setStart(goal.getStart());
		goalForm.setEnd(goal.getEnd());

		model.addAttribute("goal", goal);
		model.addAttribute("goalForm", goalForm);

		return "goal/edit";
	}

	/**
	 * Handles POST requests to process the submission of an existing goal edit form.
	 *
	 * @param id            the ID of the goal to update
	 * @param goalForm      the form object containing updated goal data
	 * @param bindingResult holds the result of validation and binding for the edit form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @param model the Spring MVC model to which attributes are added
	 * @return a redirect back to "/u/topic/{id}/" on successful update with a "goal_updated" flash attribute,
	 * or redirects back to "/u/goal/{id}/edit" with error messages if validation fails
	 * @throws org.springframework.web.server.ResponseStatusException if:
	 *                                                                <ul>
	 *                                                                  <li>the user is not authenticated (HTTP 401)</li>
	 *                                                                  <li>no goal with the given ID exists (HTTP 404)</li>
	 *                                                                  <li>the current user is not the owner of the goal's topic/exam/course (HTTP 403)</li>
	 *                                                                </ul>
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("goalForm") GoalForm goalForm,
							 BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		Goal goal = getGoal(id);

		if (!goalForm.isValid()) {
			bindingResult.reject("goalForm.date","Start date must be before end date");
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute("goal", goal);

			return "goal/edit";
		}

		goal.setStart(goalForm.getStart());
		goal.setEnd(goalForm.getEnd());

		goalService.update(goal);

		redirectModel.addAttribute("id", goal.getTopic().getId());
		redirectModel.addFlashAttribute("goal_updated", true);

		return "redirect:/u/topic/{id}/";
	}

	/**
	 * Handles POST requests to delete an existing goal.
	 *
	 * @param id            the ID of the goal to delete
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @return a redirect to "/u/topic/{id}/" with a "goal_deleted" flash attribute on success
	 * @throws org.springframework.web.server.ResponseStatusException if:
	 *                                                                <ul>
	 *                                                                  <li>the user is not authenticated (HTTP 401)</li>
	 *                                                                  <li>no goal with the given ID exists (HTTP 404)</li>
	 *                                                                  <li>the current user is not the owner of the goal's topic/exam/course (HTTP 403)</li>
	 *                                                                </ul>
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		Goal goal = getGoal(id);
		goalService.delete(goal.getId());

		redirectModel.addAttribute("id", goal.getTopic().getId());
		redirectModel.addFlashAttribute("goal_deleted", true);

		return "redirect:/u/topic/{id}/";
	}

	/**
	 * Retrieves a {@code Goal} by ID and verifies that the authenticated user
	 * is authorized to access and modify it.
	 *
	 * @param id the ID of the goal to retrieve
	 * @return the retrieved {@code Goal} if it exists and belongs to the current user's hierarchy
	 * @throws org.springframework.web.server.ResponseStatusException if:
	 *                                                                <ul>
	 *                                                                  <li>the user is not authenticated (HTTP 401)</li>
	 *                                                                  <li>no goal with the given ID exists (HTTP 404)</li>
	 *                                                                  <li>the current user is not the owner of the goal's topic/exam/course (HTTP 403)</li>
	 *                                                                </ul>
	 */
	private Goal getGoal(Long id) {
		return ControllerUtility.getGoal(id, userProvider, goalService);
	}
}
