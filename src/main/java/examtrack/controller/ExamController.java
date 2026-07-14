package examtrack.controller;


import examtrack.model.entity.Exam;
import examtrack.model.entity.Topic;
import examtrack.model.entity.User;
import examtrack.model.form.ExamForm;
import examtrack.model.form.GradeForm;
import examtrack.model.form.TopicForm;
import examtrack.security.UserProvider;
import examtrack.service.ExamService;
import examtrack.service.GradeService;
import examtrack.service.TopicService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Controller responsible for handling all exam-related web requests,
 * including listing exams, displaying exam details, managing upcoming exams,
 * creating/editing/deleting exams, and creating topics and grades within an exam.
 */
@Controller
@RequestMapping("/u/exam")
@AllArgsConstructor
public class ExamController {

	private final ExamService examService;

	private final GradeService gradeService;

	private final TopicService topicService;

	private final UserProvider userProvider;


	/**
	 * Handles GET requests to list all exams owned by the authenticated user.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "exam/list" to render the exam list
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@GetMapping("/")
	public String list(Model model) {
		model.addAttribute("exams", examService.findByOwner(getUser()));
		return "exam/list";
	}

	/**
	 * Handles GET requests to display the details of a specific exam, including its topics.
	 *
	 * @param id    the ID of the exam to display
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "exam/detail" to render exam details
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/")
	public String detail(@PathVariable Long id, Model model) {
		var exam = getExam(id);

		model.addAttribute("exam", exam);
		model.addAttribute("topics", exam.getTopics());

		return "exam/detail";
	}

	/**
	 * Handles GET requests to display upcoming exams for the authenticated user.
	 * Filters out past exams and sorts the remaining exams by date.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "exam/upcoming" to render upcoming exams
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@GetMapping("/upcoming")
	public String getUpcomingExams(Model model) {
		LocalDateTime today = LocalDateTime.now();
		List<Exam> exams = examService.findByOwner(getUser());
		exams.removeIf(exam -> exam.getDate().isBefore(today));
		sortDates(exams);
		model.addAttribute("exams", exams);
		model.addAttribute("date", today);
		return "exam/upcoming";
	}

	/**
	 * Handles GET requests to display the form for creating a new topic within a specific exam.
	 *
	 * @param id    the ID of the exam in which to create the topic
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "topic/create" to render the topic creation form
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/topic/create")
	public String createTopic(@PathVariable Long id, Model model) {
		var exam = getExam(id);

		TopicForm topicForm = new TopicForm();

		model.addAttribute("topicForm", topicForm);
		model.addAttribute("exam", exam);

		return "topic/create";
	}

	/**
	 * Handles POST requests to process the submission of a new topic creation form
	 * for a specific exam.
	 *
	 * @param id            the ID of the exam in which to create the topic
	 * @param topicForm     the form object containing new topic data
	 * @param bindingResult holds the result of validation and binding for the topic form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @param model the Spring MVC model to which attributes are added
	 * @return a redirect to the newly created topic's detail view on success,
	 * or returns "topic/create" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/topic/create")
	public String handleCreateTopic(@PathVariable Long id, @Valid @ModelAttribute("topicForm") TopicForm topicForm,
									BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		Exam exam = getExam(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("exam", exam);

			return "topic/create";
		}

		Topic topic = topicService.create(exam, topicForm.getTitle(), topicForm.getDescription(), topicForm.getProgress());

		redirectModel.addAttribute("id", topic.getId());

		return "redirect:/u/topic/{id}/";
	}

	/**
	 * Handles GET requests to display the form for creating a new grade within a specific exam.
	 * If a grade already exists for this exam, throws HTTP 400 (Bad Request).
	 *
	 * @param id    the ID of the exam in which to create the grade
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "grade/createExamGrade" to render the grade creation form
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                   <li>a grade already exists for this exam (HTTP 400)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/grade/create")
	public String createGrade(@PathVariable Long id, Model model) {
		var exam = getExam(id);

		if (exam.getGrade() != null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		model.addAttribute("gradeForm", new GradeForm());
		model.addAttribute("exam", exam);

		return "grade/createExamGrade";
	}

	/**
	 * Handles POST requests to process the submission of a new grade creation form
	 * for a specific exam. If a grade already exists, throws HTTP 400 (Bad Request).
	 *
	 * @param id            the ID of the exam in which to create the grade
	 * @param gradeForm     the form object containing new grade data
	 * @param bindingResult holds the result of validation and binding for the grade form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @param model the Spring MVC model to which attributes are added
	 * @return a redirect back to "/u/exam/{id}/" on success with a "grade_created" flash attribute,
	 * or returns "grade/createExamGrade" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                   <li>a grade already exists for this exam (HTTP 400)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/grade/create")
	public String handleCreateGrade(@PathVariable Long id, @Valid @ModelAttribute("gradeForm") GradeForm gradeForm,
									BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {

		Exam exam = getExam(id);
		if (!gradeForm.isXORValidation()) {
			bindingResult.reject("gradeForm.xor", "Exactly one type of grade must be specified");
		}
		if (!gradeForm.isValidateGrade()) {
			bindingResult.rejectValue("grade", "gradeForm.invalid",
				"Grade has to be represented by one of the following characters: A, B, C, D, E, F");
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute("exam", exam);

			return "grade/createExamGrade";
		}


		if (exam.getGrade() != null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		gradeService.create(exam, gradeForm.getGradeValue(), gradeForm.getDate(), gradeForm.getDescription());

		redirectModel.addAttribute("id", exam.getId());
		redirectModel.addFlashAttribute("grade_created", true);

		return "redirect:/u/exam/{id}/";
	}

	/**
	 * Handles GET requests to display the form for editing an existing exam.
	 *
	 * @param id    the ID of the exam to edit
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "exam/edit" to render the edit form pre-populated with exam data
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Exam exam = getExam(id);
		ExamForm examForm = new ExamForm();

		examForm.setCourseId(exam.getCourse().getId());
		examForm.setDate(exam.getDate());
		examForm.setDescription(exam.getDescription());

		model.addAttribute("examForm", examForm);
		model.addAttribute("id", id);

		return "exam/edit";
	}

	/**
	 * Handles POST requests to process the submission of an existing exam edit form.
	 *
	 * @param id            the ID of the exam to update
	 * @param examForm      the form object containing updated exam data
	 * @param bindingResult holds the result of validation and binding for the edit form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @return a redirect back to "/u/exam/{id}/" on successful update with an "exam_edited" flash attribute,
	 * or redirects back to "/u/exam/{id}/edit" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("examForm") ExamForm examForm,
							 BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		Exam exam = getExam(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("id", id);

			return "exam/edit";
		}

		exam.setDate(examForm.getDate());
		exam.setDescription(examForm.getDescription());

		examService.update(exam);

		redirectModel.addAttribute("id", id);
		redirectModel.addFlashAttribute("exam_edited", true);

		return "redirect:/u/exam/{id}/";
	}

	/**
	 * Handles POST requests to delete an existing exam.
	 *
	 * @param id            the ID of the exam to delete
	 * @param redirectModel used to pass flash attributes after redirect
	 * @return a redirect to "/u/course/{courseId}/" with an "exam_deleted" flash attribute on success
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		var exam = getExam(id);

		redirectModel.addAttribute("id", exam.getCourse().getId());
		redirectModel.addFlashAttribute("exam_deleted", true);

		examService.delete(exam);

		return "redirect:/u/course/{id}/";
	}

	/**
	 * Retrieves the authenticated {@code User} from the {@code UserProvider}.
	 *
	 * @return the currently authenticated {@code User}
	 * @throws ResponseStatusException if no user is authenticated (HTTP 401)
	 */
	private User getUser() {
		return userProvider.getUser();
	}

	/**
	 * Retrieves an {@code Exam} by ID and verifies that the authenticated user
	 * is the owner of the exam's course.
	 *
	 * @param id the ID of the exam to retrieve
	 * @return the retrieved {@code Exam} if it exists and belongs to the current user
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no exam with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the exam's course (HTTP 403)</li>
	 *                                 </ul>
	 */
	private Exam getExam(Long id) {
		return ControllerUtility.getExam(id, userProvider, examService);
	}

	/**
	 * Sorts the list of exams by their scheduled date in ascending order.
	 *
	 * @param exams the list of exams to sort
	 */
	private static void sortDates(List<Exam> exams) {
		exams.sort(Comparator.comparing(Exam::getDate));
	}
}
