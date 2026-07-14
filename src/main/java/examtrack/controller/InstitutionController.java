package examtrack.controller;

import examtrack.model.entity.Institution;
import examtrack.model.entity.User;
import examtrack.model.form.CourseForm;
import examtrack.model.form.InstitutionForm;
import examtrack.security.UserProvider;
import examtrack.service.CourseTemplateService;
import examtrack.service.InstitutionService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller for handling web requests related to {@link Institution} entities.
 * Access is restricted for management tasks, while general authenticated users can
 * view and join institutions.
 */
@Controller
@RequestMapping("u/institution")
@AllArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_INSTITUTION')")
public class InstitutionController {

	private final UserProvider userProvider;
	private final InstitutionService institutionService;
	private final CourseTemplateService courseTemplateService;

	/**
	 * Displays a list of all available institutions.
	 *
	 * @param model The Spring MVC model.
	 * @return The view name for the institution list.
	 */
	@GetMapping("/")
	@PreAuthorize("isAuthenticated()")
	public String list(Model model) {
		model.addAttribute("institutions", institutionService.findAll());

		return "institution/list";
	}

	/**
	 * Displays the detail page for a specific institution, including its course templates and members.
	 *
	 * @param id    The ID of the institution.
	 * @param model The Spring MVC model.
	 * @return The view name for the institution detail page.
	 */
	@GetMapping("/{id}/")
	@PreAuthorize("isAuthenticated()")
	public String detail(@PathVariable Long id, Model model) {
		Institution institution = readInstitution(id);
		var courseTemplates = institution.getCourse_templates();

		model.addAttribute("institution", institution);
		model.addAttribute("courseTemplates", courseTemplates);
		model.addAttribute("isOwner", isInstitutionOwner(institution, userProvider));
		model.addAttribute("isMember", institutionService.contains(institution, getUser()));

		return "institution/detail";
	}

	/**
	 * Displays the form for creating a new institution.
	 *
	 * @param model The Spring MVC model.
	 * @return The view name for the institution creation form.
	 */
	@GetMapping("/create")
	public String create(Model model) {
		if (userProvider.getUser() == null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}

		model.addAttribute("institutionForm", new InstitutionForm());

		return "institution/create";
	}

	/**
	 * Handles the submission for creating a new institution.
	 *
	 * @param institutionForm The form object with institution data.
	 * @param bindingResult   Holds validation results.
	 * @param redirectModel   Used for passing attributes on redirect.
	 * @return A redirect to the new institution's detail page or back to the form on error.
	 */
	@PostMapping("/create")
	public String handleCreate(@Valid @ModelAttribute("institutionForm") InstitutionForm institutionForm,
							   BindingResult bindingResult,
							   RedirectAttributes redirectModel) {
		if (bindingResult.hasErrors()) {
			return "institution/create";
		}

		var user = getUser();

		Institution institution = institutionService.create(user, institutionForm.getName(), institutionForm.getDescription());

		redirectModel.addAttribute("id", institution.getId());

		return "redirect:/u/institution/{id}/";
	}

	/**
	 * Displays the form for creating a new course template within an institution.
	 *
	 * @param id    The ID of the institution.
	 * @param model The Spring MVC model.
	 * @return The view name for the course template creation form.
	 */
	@GetMapping("/{id}/courseTemplate/create")
	public String createCourseTemplate(@PathVariable Long id, Model model) {
		var institution = readInstitution(id);

		if (!institutionService.contains(institution, getUser())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}

		model.addAttribute("courseTemplateForm", new CourseForm());
		model.addAttribute("institution", institution);

		return "courseTemplate/create";
	}

	/**
	 * Handles the submission for creating a new course template.
	 *
	 * @param id            The ID of the institution.
	 * @param courseForm    The form with course template data.
	 * @param bindingResult Holds validation results.
	 * @param redirectModel Used for passing attributes on redirect.
	 * @return A redirect to the new course template's detail page or back to the form on error.
	 */
	@PostMapping("/{id}/courseTemplate/create")
	public String handleCreateCourseTemplate(@PathVariable Long id,@Valid @ModelAttribute("courseTemplateForm") CourseForm courseForm,
											 BindingResult bindingResult, Model model ,RedirectAttributes redirectModel) {
		var user = getUser();
		var institution = readInstitution(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("institution", institution);

			return "courseTemplate/create";
		}


		if(!institutionService.contains(institution,user)){
			throw new  ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}

		var courseTemplate = courseTemplateService.create(user, institution,
			courseForm.getAbbreviation(), courseForm.getName());

		redirectModel.addAttribute("id", courseTemplate.getId());

		return "redirect:/u/courseTemplate/{id}/";
	}

	/**
	 * Displays the form for editing an existing institution.
	 *
	 * @param id    The ID of the institution to edit.
	 * @param model The Spring MVC model.
	 * @return The view name for the institution edit form.
	 */
	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		Institution institution = getInstitution(id);

		InstitutionForm institutionForm = new InstitutionForm();
		institutionForm.setDescription(institution.getDescription());
		institutionForm.setName(institution.getName());

		model.addAttribute("institution", institution);
		model.addAttribute("institutionForm", institutionForm);

		return "institution/edit";
	}

	/**
	 * Handles the submission of the institution edit form.
	 *
	 * @param id              The ID of the institution to edit.
	 * @param institutionForm The form with updated data.
	 * @param bindingResult   Holds validation results.
	 * @param redirectModel   Used for passing attributes on redirect.
	 * @param model           The Spring MVC model.
	 * @return A redirect to the institution's detail page on success, or back to the edit form on error.
	 */
	@PostMapping("/{id}/edit")
	public String handleEdit(@PathVariable Long id, @Valid @ModelAttribute("institutionForm") InstitutionForm institutionForm,
							 BindingResult bindingResult, RedirectAttributes redirectModel, Model model) {
		Institution institution = getInstitution(id);

		if (bindingResult.hasErrors()) {
			model.addAttribute("institution", institution);
			return "institution/edit";
		}

		institution.setDescription(institutionForm.getDescription());
		institution.setName(institutionForm.getName());

		institutionService.update(institution);

		redirectModel.addAttribute("id", institution.getId());
		redirectModel.addFlashAttribute("institution_edited", true);

		return "redirect:/u/institution/{id}/";
	}

	/**
	 * Handles the deletion of an institution.
	 *
	 * @param id            The ID of the institution to delete.
	 * @param redirectModel Used for passing attributes on redirect.
	 * @return A redirect to the institution list page.
	 */
	@PostMapping("/{id}/delete")
	public String handleDelete(@PathVariable Long id, RedirectAttributes redirectModel) {
		Institution institution = getInstitution(id);

		institutionService.delete(institution);

		redirectModel.addFlashAttribute("institution_deleted", true);

		return "redirect:/u/institution/";
	}

	/**
	 * Handles the request for the current user to join an institution.
	 *
	 * @param id            The ID of the institution to join.
	 * @param redirectModel Used for passing attributes on redirect.
	 * @return A redirect to the institution's detail page.
	 */
	@PostMapping("/{id}/addmember")
	public String handleAddMember(@PathVariable Long id,
								  RedirectAttributes redirectModel) {
		User user = getUser();
		Institution institution = readInstitution(id);

		redirectModel.addAttribute("id", institution.getId());

		if (!institutionService.addMember(user, institution)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		redirectModel.addFlashAttribute("member_added", true);

		return "redirect:/u/institution/{id}/";
	}

	/**
	 * Handles the request for the current user to leave an institution.
	 *
	 * @param id            The ID of the institution to leave.
	 * @param redirectModel Used for passing attributes on redirect.
	 * @return A redirect to the institution's detail page or list page if the owner leaves.
	 */
	@PostMapping("/{id}/removemember")
	public String handleRemoveMember(@PathVariable Long id,
									 RedirectAttributes redirectModel) {
		User user = getUser();
		Institution institution = readInstitution(id);

		redirectModel.addAttribute("id", institution.getId());

		if (!institutionService.removeMember(user, institution)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		if(institution.getOwner().getId().equals(user.getId())) {
			throw new  ResponseStatusException(HttpStatus.BAD_REQUEST);
		}

		redirectModel.addFlashAttribute("member_removed", true);

		return "redirect:/u/institution/{id}/";
	}

	private User getUser() {
		return ControllerUtility.getUser(userProvider);
	}

	/**
	 * Retrieves an {@link Institution} by ID and verifies that the authenticated user
	 * is the owner.
	 *
	 * @param id the ID of the institution to retrieve
	 * @return the retrieved {@link Institution} if it exists and belongs to the current user
	 * @throws org.springframework.web.server.ResponseStatusException if the user is not authenticated (HTTP 401),
	 *                                                                no institution with the given ID exists (HTTP 404),
	 *                                                                or the current user is not the owner of the institution (HTTP 403)
	 */
	private Institution getInstitution(Long id) {
		return ControllerUtility.getInstitution(id, userProvider, institutionService);
	}

	/**
	 * Retrieves an {@link Institution} by ID without performing ownership checks.
	 *
	 * @param institutionId the ID of the institution to retrieve
	 * @return the retrieved {@link Institution} if it exists
	 * @throws org.springframework.web.server.ResponseStatusException if no institution with the given ID exists (HTTP 404)
	 */
	private Institution readInstitution(Long institutionId) {
		return ControllerUtility.readInstitution(institutionId, institutionService);
	}

	/**
	 * Checks if the currently authenticated user is the owner of the specified {@link Institution}.
	 *
	 * @param institution  The institution to check.
	 * @param userProvider The provider to retrieve the current user.
	 * @return {@code true} if the current user is the owner, {@code false} otherwise.
	 */
	private boolean isInstitutionOwner(Institution institution, UserProvider userProvider) {
		return ControllerUtility.isInstitutionOwner(institution, userProvider);
	}
}
