package examtrack.controller;

import examtrack.model.entity.Exam;
import examtrack.model.form.ExamForm;
import examtrack.model.form.GradeForm;
import examtrack.service.ExamService;
import examtrack.service.GradeService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import examtrack.model.entity.Course;
import examtrack.model.entity.User;
import examtrack.model.form.CourseForm;
import examtrack.security.UserProvider;
import examtrack.service.CourseService;
import jakarta.validation.Valid;

/**
 * Controller responsible for handling all course-related web requests,
 * including listing courses, displaying course details, creating/editing/deleting courses,
 * and creating exams and grades within a specific course.
 */
@Controller
@RequestMapping("/u/course")
@AllArgsConstructor
public class CourseController {
	private final CourseService courseService;

	private final ExamService examService;

	private final GradeService gradeService;

	private final UserProvider userProvider;


	/**
	 * Handles GET requests to list all courses owned by the authenticated user.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "course/list" to render the course list
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@GetMapping("/")
	public String list(Model model) {
		var user = getUser();

		model.addAttribute("courses", courseService.findByOwner(user));

		return "course/list";
	}

	/**
	 * Handles GET requests to display the details of a specific course, including its exams and grades.
	 *
	 * @param id    the ID of the course to display
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "course/detail" to render course details
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/")
	public String detail(@PathVariable Long id, Model model) {
		Course course = getCourse(id);

		model.addAttribute("course", course);
		model.addAttribute("exams", course.getExams());
		model.addAttribute("grades", course.getGrades());

		return "course/detail";
	}

	/**
	 * Handles GET requests to display the form for creating a new course.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "course/create" to render the create form
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@GetMapping("/create")
	public String create(Model model) {
		if (userProvider.getUser() == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}

		model.addAttribute("courseForm", new CourseForm());

		return "course/create";
	}

	/**
	 * Handles POST requests to process the submission of a new course creation form.
	 *
	 * @param courseForm    the form object containing new course data
	 * @param bindingResult holds the result of validation and binding
	 * @param redirectModel used to pass URL parameters after redirect
	 * @return a redirect to the newly created course's detail view on success,
	 * or returns "course/create.html" if validation errors occur
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@PostMapping("/create")
	public String handleCreate(@Valid @ModelAttribute("courseForm") CourseForm courseForm, BindingResult bindingResult,
							   RedirectAttributes redirectModel) {
		if (bindingResult.hasErrors()) {
			return "course/create";
		}

		var user = getUser();

		Course course = courseService.create(user, courseForm.getAbbreviation(), courseForm.getName());

		redirectModel.addAttribute("id", course.getId());

		return "redirect:/u/course/{id}/";
	}

	/**
	 * Handles GET requests to display the form for creating a new exam within a specific course.
	 *
	 * @param id    the ID of the course in which to create the exam
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "exam/createFromCourse" to render the exam creation form
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/exam/create")
	public String createExam(@PathVariable Long id, Model model) {
		var course = getCourse(id);
		var examForm = new ExamForm();

		model.addAttribute("examForm", examForm);
		model.addAttribute("course", course);

		return "exam/createFromCourse";
	}

	/**
	 * Handles POST requests to process the submission of a new exam creation form
	 * for a specific course.
	 *
	 * @param id            the ID of the course in which to create the exam
	 * @param examForm      the form object containing new exam data
	 * @param bindingResult holds the result of validation and binding for the exam form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @param model the Spring MVC model to which attributes are added
	 * @return a redirect to the newly created exam's detail view on success,
	 * or returns "exam/createFromCourse" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/exam/create")
	public String handleCreateExam(@PathVariable Long id, @Valid @ModelAttribute("examForm") ExamForm examForm,
								   BindingResult bindingResult, RedirectAttributes redirectModel, Model model) {
		var course = getCourse(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("course", course);

			return "exam/createFromCourse";
		}


		Exam exam = examService.create(course, examForm.getDate(), examForm.getDescription());

		redirectModel.addAttribute("id", exam.getId());

		return "redirect:/u/exam/{id}/";
	}

	/**
	 * Handles GET requests to display the form for creating a new grade within a specific course.
	 *
	 * @param id    the ID of the course in which to create the grade
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "grade/createCourseGrade" to render the grade creation form
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/grade/create")
	public String createGrade(@PathVariable Long id, Model model) {
		var course = getCourse(id);

		model.addAttribute("gradeForm", new GradeForm());
		model.addAttribute("course", course);

		return "grade/createCourseGrade";
	}

	/**
	 * Handles POST requests to process the submission of a new grade creation form
	 * for a specific course.
	 *
	 * @param id            the ID of the course in which to create the grade
	 * @param gradeForm     the form object containing new grade data
	 * @param bindingResult holds the result of validation and binding for the grade form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @param model the Spring MVC model to which attributes are added
	 * @return a redirect back to "/u/course/{id}/" on success with a "grade_created" flash attribute,
	 * or returns "grade/createCourseGrade" with error messages if validation fails
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/grade/create")
	public String handleCreateGrade(@PathVariable Long id, @Valid @ModelAttribute("gradeForm") GradeForm gradeForm,
									BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		var course = getCourse(id);

		if (!gradeForm.isXORValidation()) {
			bindingResult.reject("gradeForm.xor", "Exactly one type of grade must be specified");
		}
		if (!gradeForm.isValidateGrade()) {
			bindingResult.rejectValue("grade", "gradeForm.invalid",
				"Grade has to be represented by one of the following characters: A, B, C, D, E, F");
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute("course", course);


			return "grade/createCourseGrade";
		}


		gradeService.create(course, gradeForm.getGradeValue(), gradeForm.getDate(), gradeForm.getDescription());

		redirectModel.addAttribute("id", course.getId());
		redirectModel.addFlashAttribute("grade_created", true);

		return "redirect:/u/course/{id}/";
	}

	/**
	 * Handles GET requests to display the form for editing an existing course.
	 *
	 * @param id    the ID of the course to edit
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "course/edit" to render the edit form pre-populated with course data
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Course course = getCourse(id);

		CourseForm courseForm = new CourseForm();
		courseForm.setAbbreviation(course.getAbbreviation());
		courseForm.setName(course.getName());

		model.addAttribute("course", course);
		model.addAttribute("courseForm", courseForm);

		return "course/edit";
	}

	/**
	 * Handles POST requests to process the submission of an existing course edit form.
	 *
	 * @param id            the ID of the course to update
	 * @param courseForm    the form object containing updated course data
	 * @param bindingResult holds the result of validation and binding for the edit form
	 * @param redirectModel used to pass URL parameters and flash attributes after redirect
	 * @param model         the Spring MVC model (used when returning to the form on validation errors)
	 * @return a redirect back to "/u/course/{id}/" on successful update with a "course_edited" flash attribute,
	 * or returns "course/edit" if validation errors occur (model will contain the original course)
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("courseForm") CourseForm courseForm,
							 BindingResult bindingResult, RedirectAttributes redirectModel, Model model) {
		Course course = getCourse(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("course", course);
			return "course/edit";
		}

		course.setAbbreviation(courseForm.getAbbreviation());
		course.setName(courseForm.getName());

		courseService.update(course);

		redirectModel.addAttribute("id", course.getId());
		redirectModel.addFlashAttribute("course_edited", true);

		return "redirect:/u/course/{id}/";
	}

	/**
	 * Handles POST requests to delete an existing course.
	 *
	 * @param id            the ID of the course to delete
	 * @param redirectModel used to pass flash attributes after redirect
	 * @return a redirect to "/u/course/" with a "course_deleted" flash attribute on success
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		Course course = getCourse(id);

		courseService.delete(course);

		redirectModel.addFlashAttribute("course_deleted", true);

		return "redirect:/u/course/";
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
	 * Retrieves a {@code Course} by ID and verifies that the authenticated user
	 * is the owner of that course.
	 *
	 * @param id the ID of the course to retrieve
	 * @return the retrieved {@code Course} if it exists and belongs to the current user
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no course with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not the owner of the course (HTTP 403)</li>
	 *                                 </ul>
	 */
	private Course getCourse(Long id) {
		return ControllerUtility.getCourse(id, userProvider, courseService);
	}
}
