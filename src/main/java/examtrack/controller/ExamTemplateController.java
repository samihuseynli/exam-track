package examtrack.controller;


import examtrack.model.entity.*;
import examtrack.model.form.ExamForm;
import examtrack.security.UserProvider;
import examtrack.service.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

/**
 * Controller for handling web requests related to {@link ExamTemplate} entities.
 * Restricted to users with 'ADMIN' or 'INSTITUTION' roles. Manages viewing details,
 * editing, and deleting exam templates.
 */
@Controller
@RequestMapping("/u/examTemplate")
@AllArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_INSTITUTION')")
public class ExamTemplateController {

	private final ExamTemplateService examTemplateService;

	private final UserProvider userProvider;


	/**
	 * Displays the detail page for a specific exam template.
	 *
	 * @param id    the ID of the exam template to display
	 * @param model the Spring MVC model
	 * @return the view name for the exam template detail page
	 */
	@GetMapping("/{id}/")
	public String detail(@PathVariable Long id, Model model) {
		var examTemplate = getExamTemplate(id);

		model.addAttribute("examTemplate", examTemplate);

		return "examTemplate/detail";
	}

	/**
	 * Displays the form for editing an existing exam template.
	 *
	 * @param id    the ID of the exam template to edit
	 * @param model the Spring MVC model
	 * @return the view name for editing an exam template
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		var examTemplate = getExamTemplate(id);
		var examForm = new ExamForm();

		examForm.setCourseId(examTemplate.getCourse_template().getId());
		examForm.setDate(examTemplate.getDate());
		examForm.setDescription(examTemplate.getDescription());

		model.addAttribute("examForm", examForm);
		model.addAttribute("id", id);

		return "examTemplate/edit";
	}


	/**
	 * Handles the submission of the exam template edit form.
	 *
	 * @param id            the ID of the exam template to edit
	 * @param examForm      the form with updated data
	 * @param bindingResult holds validation results
	 * @param redirectModel used for passing attributes on redirect
	 * @return a redirect to the exam template's detail page on success, or back to the edit form on error
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("examForm") ExamForm examForm,
							 BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("id", id);

			return "examTemplate/edit";
		}

		var examTemplate = getExamTemplate(id);
		examTemplate.setDate(examForm.getDate());
		examTemplate.setDescription(examForm.getDescription());

		examTemplateService.update(examTemplate);

		redirectModel.addAttribute("id", id);
		redirectModel.addFlashAttribute("exam_template_edited", true);

		return "redirect:/u/examTemplate/{id}/";
	}

	/**
	 * Handles the deletion of an exam template.
	 *
	 * @param id            the ID of the exam template to delete
	 * @param redirectModel used for passing attributes on redirect
	 * @return a redirect to the parent course template's detail page
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		var examTemplate = getExamTemplate(id);

		redirectModel.addAttribute("id", examTemplate.getCourse_template().getId());
		redirectModel.addFlashAttribute("exam_template_deleted", true);

		examTemplateService.delete(examTemplate);

		return "redirect:/u/courseTemplate/{id}/";
	}


	/**
	 * Retrieves an exam template by ID with an ownership check.
	 */
	private ExamTemplate getExamTemplate(Long id) {
		return ControllerUtility.getExamTemplate(id, userProvider, examTemplateService);
	}

}
