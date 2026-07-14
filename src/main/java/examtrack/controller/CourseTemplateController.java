package examtrack.controller;

import examtrack.model.entity.Course;
import examtrack.model.entity.CourseTemplate;
import examtrack.model.form.CourseForm;
import examtrack.model.form.CourseTemplateAcquireForm;
import examtrack.model.form.ExamForm;
import examtrack.security.UserProvider;
import examtrack.service.CourseService;
import examtrack.service.CourseTemplateService;
import examtrack.service.ExamTemplateService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;

/**
 * Controller for handling web requests related to {@link CourseTemplate} entities.
 * Access is restricted to users with 'ADMIN' or 'INSTITUTION' roles for most operations,
 * with specific authorization for acquiring templates.
 */
@Controller
@RequestMapping("/u/courseTemplate")
@AllArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_INSTITUTION')")
public class CourseTemplateController {
	private final CourseTemplateService courseTemplateService;

	private final ExamTemplateService examTemplateService;

	private final UserProvider userProvider;

	private final CourseService courseService;


	/**
	 * Displays the detail page for a specific course template, including its exam templates.
	 *
	 * @param id    the ID of the course template to display
	 * @param model the Spring MVC model
	 * @return the view name for the course template detail page
	 */
	@GetMapping("/{id}/")
	public String detail(@PathVariable Long id, Model model) {
		CourseTemplate courseTemplate = getCourseTemplate(id);

		model.addAttribute("courseTemplate", courseTemplate);
		model.addAttribute("examTemplates", courseTemplate.getExam_templates());

		return "courseTemplate/detail";
	}

	/**
	 * Displays the form for a user to acquire a course template, which creates a new
	 * {@link Course} and associated {@link examtrack.model.entity.Exam}s based on the template.
	 *
	 * @param id    the ID of the course template to acquire
	 * @param model the Spring MVC model
	 * @return the view name for the course template acquisition page
	 */
	@PreAuthorize("isAuthenticated()")
	@GetMapping("/{id}/acquire")
	public String acquire(@PathVariable Long id, Model model) {
		CourseTemplate courseTemplate = readCourseTemplate(id);

		var courseTemplateAcquireForm = new CourseTemplateAcquireForm();
		courseTemplateAcquireForm.setCourseId(id);

		var courseForm = new CourseForm();
		courseForm.setName(courseTemplate.getName());
		courseForm.setAbbreviation(courseTemplate.getAbbreviation());
		courseTemplateAcquireForm.setCourseForm(courseForm);

		var examForms = new ArrayList<ExamForm>();
		courseTemplate.getExam_templates().forEach(examTemplate ->
			examForms.add(new ExamForm() {{
				setDate(examTemplate.getDate());
				setDescription(examTemplate.getDescription());
				setCourseId(examTemplate.getCourse_template().getId());
			}}));
		courseTemplateAcquireForm.setExamForms(examForms);

		model.addAttribute("courseTemplateAcquireForm", courseTemplateAcquireForm);

		return "courseTemplate/acquire";
	}

	/**
	 * Handles the submission of the course template acquisition form, creating the new course
	 * and associated entities for the currently authenticated user.
	 *
	 * @param courseTemplateAcquireForm the form object with all the data
	 * @param bindingResult             holds validation results
	 * @param redirectModel             used for passing attributes on redirect
	 * @param model                     the Spring MVC model
	 * @return a redirect to the new course's detail page on success, or back to the form on error
	 */
	@PreAuthorize("isAuthenticated()")
	@PostMapping("/acquire")
	public String acquireHandler(
		@Valid @ModelAttribute("courseTemplateAcquireForm") CourseTemplateAcquireForm courseTemplateAcquireForm,
		BindingResult bindingResult, RedirectAttributes redirectModel, Model model) {

		if (bindingResult.hasErrors()) {
			model.addAttribute("courseTemplateAcquireForm", courseTemplateAcquireForm);
			return "courseTemplate/acquire";
		}

		var user = userProvider.getUser();

		if(courseTemplateAcquireForm.getExamForms()==null)
			courseTemplateAcquireForm.setExamForms(new ArrayList<>());

		var course = courseService.create(user,courseTemplateAcquireForm);
		redirectModel.addAttribute("id", course.getId());

		redirectModel.addFlashAttribute("course_acquired", true);

		return "redirect:/u/course/{id}/";
	}

	/**
	 * Displays the form for creating a new exam template within a specific course template.
	 *
	 * @param id    the ID of the parent course template
	 * @param model the Spring MVC model
	 * @return the view name for creating an exam template
	 */
	@GetMapping("/{id}/examTemplate/create")
	public String createExamTemplate(@PathVariable Long id, Model model) {
		var courseTemplate = getCourseTemplate(id);
		var examTemplateForm = new ExamForm();

		model.addAttribute("examTemplateForm", examTemplateForm);
		model.addAttribute("courseTemplate", courseTemplate);

		return "examTemplate/createFromCourseTemplate";
	}

	/**
	 * Handles the submission for creating a new exam template.
	 *
	 * @param id            the ID of the parent course template
	 * @param examForm      the form with the new exam template's data
	 * @param bindingResult holds validation results
	 * @param redirectModel used for passing attributes on redirect
	 * @return a redirect to the new exam template's detail page on success, or back to the form on error
	 */
	@PostMapping("/{id}/examTemplate/create")
	public String handleCreateExamTemplate(@PathVariable Long id, @Valid @ModelAttribute("examTemplateForm") ExamForm examForm,
										   BindingResult bindingResult, Model model, RedirectAttributes redirectModel) {
		var courseTemplate = getCourseTemplate(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("courseTemplate", courseTemplate);

			return "examTemplate/createFromCourseTemplate";
		}

		var examTemplate = examTemplateService.create(courseTemplate, examForm.getDate(), examForm.getDescription());

		redirectModel.addAttribute("id", examTemplate.getId());

		return "redirect:/u/examTemplate/{id}/";
	}

	/**
	 * Displays the form for editing an existing course template.
	 *
	 * @param id    the ID of the course template to edit
	 * @param model the Spring MVC model
	 * @return the view name for editing a course template
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		var courseTemplate = getCourseTemplate(id);

		var courseTemplateForm = new CourseForm();
		courseTemplateForm.setAbbreviation(courseTemplate.getAbbreviation());
		courseTemplateForm.setName(courseTemplate.getName());

		model.addAttribute("courseTemplate", courseTemplate);
		model.addAttribute("courseTemplateForm", courseTemplateForm);

		return "courseTemplate/edit";
	}

	/**
	 * Handles the submission of the course template edit form.
	 *
	 * @param id            the ID of the course template to edit
	 * @param courseForm    the form with updated data
	 * @param bindingResult holds validation results
	 * @param redirectModel used for passing attributes on redirect
	 * @param model         the Spring MVC model
	 * @return a redirect to the course template's detail page on success, or back to the edit form on error
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("courseTemplateForm") CourseForm courseForm,
							 BindingResult bindingResult, RedirectAttributes redirectModel, Model model) {
		var courseTemplate = getCourseTemplate(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("courseTemplate", courseTemplate);
			return "courseTemplate/edit";
		}

		courseTemplate.setAbbreviation(courseForm.getAbbreviation());
		courseTemplate.setName(courseForm.getName());

		courseTemplateService.update(courseTemplate);

		redirectModel.addAttribute("id", courseTemplate.getId());
		redirectModel.addFlashAttribute("course_template_edited", true);

		return "redirect:/u/courseTemplate/{id}/";
	}

	/**
	 * Handles the deletion of a course template.
	 *
	 * @param id            the ID of the course template to delete
	 * @param redirectModel used for passing attributes on redirect
	 * @return a redirect to the parent institution's detail page
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		var courseTemplate = getCourseTemplate(id);

		var institutionId = courseTemplate.getInstitution().getId();

		courseTemplateService.delete(courseTemplate);

		redirectModel.addFlashAttribute("course_template_deleted", true);
		redirectModel.addAttribute("id", institutionId);

		return "redirect:/u/institution/{id}/";
	}

	/**
	 * Retrieves a course template by ID with an ownership check.
	 */
	private CourseTemplate getCourseTemplate(Long id) {
		return ControllerUtility.getCourseTemplate(id, userProvider, courseTemplateService);
	}

	/**
	 * Retrieves a course template by ID without an ownership check.
	 */
	private CourseTemplate readCourseTemplate(Long id) {
		return ControllerUtility.readCourseTemplate(id, courseTemplateService);
	}
}
