package examtrack.controller;

import examtrack.model.entity.Topic;
import examtrack.model.entity.User;
import examtrack.model.form.GoalForm;
import examtrack.model.form.TopicForm;
import examtrack.security.UserProvider;
import examtrack.service.GoalService;
import examtrack.service.TopicService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller responsible for handling all topic-related web requests,
 * including listing topics, displaying topic details, creating goals under a topic,
 * editing topics, and deleting topics. Delegates authorization and entity retrieval
 * to {@code ControllerUtility}.
 */
@Controller
@RequestMapping("u/topic")
@AllArgsConstructor
public class TopicController {

	private final UserProvider userProvider;

	private final TopicService topicService;

	private final GoalService goalService;


	/**
	 * Handles GET requests to list all topics owned by the authenticated user.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "topic/list" to render the topic list
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@GetMapping("/")
	public String list(Model model) {
		User user = getUser();

		var topics = topicService.findByOwner(user);

		model.addAttribute("topics", topics);

		return "topic/list";
	}

	/**
	 * Handles GET requests to display detailed information about a specific topic.
	 *
	 * @param id    the ID of the topic to display
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "topic/detail" to render topic details
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's course/exam (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/")
	public String detail(@PathVariable Long id, Model model) {
		model.addAttribute("topic", getTopic(id));

		return "topic/detail";
	}

	/**
	 * Handles GET requests to display the form for creating a new goal under a specific topic.
	 *
	 * @param id    the ID of the topic under which to create the goal
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "goal/create" to render the goal creation form
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's exam/course (HTTP 403)</li>
	 *                                   <li>a goal already exists for this topic (HTTP 400)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/goal/create")
	public String createGoal(@PathVariable Long id, Model model) {
		var topic = getTopic(id);

		if (topic.getGoal() != null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		model.addAttribute("topic", topic);
		model.addAttribute("goalForm", new GoalForm());

		return "goal/create";
	}

	/**
	 * Handles POST requests to process the submission of a new goal creation form for a topic.
	 *
	 * @param id            the ID of the topic under which the goal is being created
	 * @param goalForm      the form object containing new goal data
	 * @param bindingResult holds the result of validation and binding for the goal form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @return a redirect to "/u/topic/{id}/" on successful creation with a "goal_created" flash attribute,
	 * or returns "goal/create" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's exam/course (HTTP 403)</li>
	 *                                   <li>a goal already exists for this topic (HTTP 400)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/goal/create")
	public String handleCreateGoal(@PathVariable Long id, @Valid @ModelAttribute("goalForm") GoalForm goalForm,
								   BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		var topic = getTopic(id);

		if (!goalForm.isValid()) {
			bindingResult.reject("goalForm.date","Start date must be before end date");
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute("topic", topic);

			return "goal/create";
		}

		if (topic.getGoal() != null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		goalService.create(topic, goalForm.getStart(), goalForm.getEnd());

		redirectModel.addAttribute("id", topic.getId());
		redirectModel.addFlashAttribute("goal_created", true);

		return "redirect:/u/topic/{id}/";
	}

	/**
	 * Handles GET requests to display the form for editing an existing topic.
	 *
	 * @param id    the ID of the topic to edit
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "topic/edit" to render the edit form pre-populated with topic data
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's exam/course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Topic topic = getTopic(id);

		TopicForm topicForm = new TopicForm();

		topicForm.setTitle(topic.getTitle());
		topicForm.setDescription(topic.getDescription());
		topicForm.setProgress(topic.getProgress());

		model.addAttribute("id", topic.getId());
		model.addAttribute("topicForm", topicForm);

		return "topic/edit";
	}

	/**
	 * Handles POST requests to process the submission of an existing topic edit form.
	 *
	 * @param id            the ID of the topic to update
	 * @param topicForm     the form object containing updated topic data
	 * @param bindingResult holds the result of validation and binding for the edit form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @return a redirect to "/u/topic/{id}/" on successful update with a "topic_updated" flash attribute,
	 * or redirects back to "/u/topic/{id}/edit" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's exam/course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("topicForm") TopicForm topicForm,
							 BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		Topic topic = getTopic(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("id", topic.getId());

			return "topic/edit";
		}


		topic.setTitle(topicForm.getTitle());
		topic.setDescription(topicForm.getDescription());
		topic.setProgress(topicForm.getProgress());

		topicService.update(topic);

		redirectModel.addAttribute("id", topic.getId());
		redirectModel.addFlashAttribute("topic_updated", true);

		return "redirect:/u/topic/{id}/";
	}

	/**
	 * Handles POST requests to delete an existing topic.
	 *
	 * @param id            the ID of the topic to delete
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @return a redirect to "/u/exam/{id}/" (the parent exam’s detail page) with a "topic_deleted" flash attribute
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's exam/course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		Topic topic = getTopic(id);

		redirectModel.addAttribute("id", topic.getExam().getId());
		redirectModel.addFlashAttribute("topic_deleted", true);

		topicService.delete(topic);

		return "redirect:/u/exam/{id}/";
	}

	/**
	 * Retrieves the authenticated {@code User} from the {@code UserProvider}.
	 *
	 * @return the currently authenticated {@code User}
	 * @throws ResponseStatusException if no user is authenticated (HTTP 401)
	 */
	private User getUser() {
		return ControllerUtility.getUser(userProvider);
	}

	/**
	 * Retrieves a {@code Topic} by ID and verifies that the authenticated user
	 * is the owner of the topic's exam/course.
	 *
	 * @param id the ID of the topic to retrieve
	 * @return the retrieved {@code Topic} if it exists and belongs to the current user
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no topic with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the topic's exam/course (HTTP 403)</li>
	 *                                 </ul>
	 */
	private Topic getTopic(Long id) {
		return ControllerUtility.getTopic(id, userProvider, topicService);
	}
}
