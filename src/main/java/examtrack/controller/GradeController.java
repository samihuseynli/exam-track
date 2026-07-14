package examtrack.controller;

import examtrack.model.entity.Grade;
import examtrack.model.form.GradeForm;
import examtrack.security.UserProvider;
import examtrack.service.GradeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller responsible for handling all grade-related web requests,
 * including listing grades, displaying grade details, editing grades,
 * and deleting grades. Delegates authorization checks to {@code ControllerUtility}.
 */
@Controller
@RequestMapping("/u/grade")
@AllArgsConstructor
public class GradeController {
	private final GradeService gradeService;

	private final UserProvider userProvider;


	/**
	 * Handles GET requests to list all grades owned by the authenticated user.
	 *
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "grade/list" to render the grade list
	 * @throws ResponseStatusException if the user is not authenticated (HTTP 401)
	 */
	@GetMapping("/")
	public String list(Model model) {
		List<Grade> grades = this.gradeService.findByOwner(userProvider.getUser());

		model.addAttribute("grades", grades);

		return "grade/list";
	}

	/**
	 * Handles GET requests to display detailed information about a specific grade.
	 *
	 * @param id    the ID of the grade to display
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "grade/detail" to render grade details
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no grade with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not authorized to view the grade (HTTP 403)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/")
	public String detail(@PathVariable Long id, Model model) {
		var grade = getGrade(id);
		model.addAttribute("grade", grade);
		return "grade/detail";
	}

	/**
	 * Handles GET requests to display the form for editing an existing grade.
	 * Chooses the appropriate view (exam grade or course grade) based on grade type.
	 *
	 * @param id    the ID of the grade to edit
	 * @param model the Spring MVC model to which attributes are added
	 * @return the logical view name "grade/editExamGrade" or "grade/editCourseGrade"
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no grade with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not authorized to edit the grade (HTTP 403)</li>
	 *                                   <li>the grade type is neither exam nor course (HTTP 500)</li>
	 *                                 </ul>
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Grade grade = getGrade(id);
		GradeForm gradeForm = new GradeForm();

		gradeForm.setDate(grade.getDate());
		gradeForm.setDescription(grade.getDescription());

		model.addAttribute("gradeId", id);

		if (grade.isExamGrade()) {
			gradeForm.setGradeValue(grade.getGradeValue());

			model.addAttribute("gradeForm", gradeForm);
			model.addAttribute("id", grade.getExam().getId());

			return "grade/editExamGrade";
		}

		if (grade.isCourseGrade()) {
			gradeForm.setGradeValue(grade.getGradeValue());

			model.addAttribute("gradeForm", gradeForm);
			model.addAttribute("id", grade.getCourse().getId());

			return "grade/editCourseGrade";
		}

		throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
	}

	/**
	 * Handles POST requests to process the submission of an existing grade edit form.
	 * Updates the corresponding fields based on the dynamic grade type.
	 *
	 * @param id            the ID of the grade to update
	 * @param gradeForm     the form object containing updated grade data
	 * @param bindingResult holds the result of validation and binding for the edit form
	 * @param redirectModel used to pass flash attributes and URL parameters after redirect
	 * @return a redirect to "/u/grade/{id}/" on successful update with a "grade_updated" flash attribute,
	 * or returns "grade/editExamGrade" or "grade/editCourseGrade" on validation failure, depending on the grade type
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no grade with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not authorized to update the grade (HTTP 403)</li>
	 *                                   <li>the grade value type is invalid (HTTP 400)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id,
							 @Valid @ModelAttribute("gradeForm") GradeForm gradeForm,
							 BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		var gradeEntity = getGrade(id);

		if (!gradeForm.isXORValidation()) {
			bindingResult.reject("gradeForm.xor", "Exactly one type of grade must be specified");
		}
		if (!gradeForm.isValidateGrade()) {
			bindingResult.rejectValue("grade", "gradeForm.invalid",
				"Grade has to be represented by one of the following characters: A, B, C, D, E, F");
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute("gradeId", id);

			if (gradeEntity.isExamGrade()) {
				model.addAttribute("id", gradeEntity.getExam().getId());
				return "grade/editExamGrade";
			}
			else if (gradeEntity.isCourseGrade()) {
				model.addAttribute("id", gradeEntity.getCourse().getId());
				return "grade/editCourseGrade";
			}
			else{
				throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
			}
		}

		var gradeValue = gradeForm.getGradeValue();

		gradeEntity.setDate(gradeForm.getDate());
		gradeEntity.setDescription(gradeForm.getDescription());

		switch (gradeValue) {
			case Long points -> gradeEntity.setPoints(points);
			case Character grade -> gradeEntity.setGrade(grade);
			case Boolean passed -> gradeEntity.setPassed(passed);
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		gradeService.update(gradeEntity);

		redirectModel.addFlashAttribute("grade_updated", true);
		redirectModel.addAttribute("id", id);

		return "redirect:/u/grade/{id}/";
	}

	/**
	 * Handles POST requests to delete an existing grade.
	 *
	 * @param id            the ID of the grade to delete
	 * @param redirectModel used to pass flash attributes and URL parameters after redirect
	 * @return a redirect to the parent entity's detail page (course or exam) with a "grade_deleted" flash attribute
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no grade with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not authorized to delete the grade (HTTP 403)</li>
	 *                                 </ul>
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		var grade = getGrade(id);

		var url = getRedirectBackURL(grade, redirectModel);

		gradeService.delete(grade);

		redirectModel.addFlashAttribute("grade_deleted", true);

		return url;
	}

	/**
	 * Determines the appropriate redirect URL after a grade is deleted,
	 * based on whether it belongs to a course or an exam.
	 *
	 * @param grade         the grade entity being deleted
	 * @param redirectModel used to pass URL parameters after redirect
	 * @return a redirect string to either "/u/course/{id}/" or "/u/exam/{id}/"
	 * @throws ResponseStatusException if the grade is neither a course grade nor an exam grade (HTTP 500)
	 */
	private String getRedirectBackURL(Grade grade, RedirectAttributes redirectModel) {
		if (grade.isCourseGrade()) {
			redirectModel.addAttribute("id", grade.getCourse().getId());
			return "redirect:/u/course/{id}/";
		} else if (grade.isExamGrade()) {
			redirectModel.addAttribute("id", grade.getExam().getId());
			return "redirect:/u/exam/{id}/";
		}
		throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
	}

	/**
	 * Retrieves a {@code Grade} by ID and verifies that the authenticated user
	 * is authorized to access and modify it.
	 *
	 * @param id the ID of the grade to retrieve
	 * @return the retrieved {@code Grade} if it exists and belongs to the current user
	 * @throws ResponseStatusException if:
	 *                                 <ul>
	 *                                   <li>the user is not authenticated (HTTP 401)</li>
	 *                                   <li>no grade with the given ID exists (HTTP 404)</li>
	 *                                   <li>the current user is not authorized to access the grade (HTTP 403)</li>
	 *                                 </ul>
	 */
	private Grade getGrade(Long id) {
		return ControllerUtility.getGrade(id, userProvider, gradeService);
	}
}
