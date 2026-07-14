package examtrack.controller;

import examtrack.model.entity.*;
import examtrack.security.UserProvider;
import examtrack.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;

/**
 * Utility class containing shared methods for controller operations,
 * such as building error messages and fetching domain entities with
 * authorization checks. All methods are static and intended to be used
 * across multiple controllers.
 */
public class ControllerUtility {

	private final static String USER_UNAUTHORIZED = "User is unauthorized";

	private final static String NOT_FOUND = " is not found";
	private final static String FORBIDDEN = " access denied";


	/**
	 * Retrieves the currently authenticated user via the provided {@code UserProvider}.
	 *
	 * @param userProvider the provider that resolves the current user
	 * @return the authenticated {@code User} object
	 * @throws ResponseStatusException if no user is authenticated (HTTP 401)
	 */
	public static User getUser(UserProvider userProvider) throws ResponseStatusException {
		var user = userProvider.getUser();
		if (user == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, USER_UNAUTHORIZED);
		}
		return user;
	}

	/**
	 * Fetches a {@code Course} by its ID and verifies that the authenticated user
	 * is the owner of that course.
	 *
	 * @param id             the ID of the course to retrieve
	 * @param userProvider   the provider to retrieve the current user
	 * @param courseService  the service used to look up courses in the database
	 * @return the {@code Course} object if it exists and belongs to the current user
	 * @throws ResponseStatusException if:
	 *         <ul>
	 *           <li>the user is not authenticated (HTTP 401)</li>
	 *           <li>no course with the given ID exists (HTTP 404)</li>
	 *           <li>the current user is not the owner of the found course (HTTP 403)</li>
	 *         </ul>
	 */
	public static Course getCourse(Long id, UserProvider userProvider,
								   CourseService courseService) throws ResponseStatusException {
		var user = getUser(userProvider);

		var optionalCourse = courseService.findById(id);

		if (optionalCourse.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course" + NOT_FOUND);
		}
		if (!optionalCourse.get().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Course" + FORBIDDEN);
		}

		return optionalCourse.get();
	}

	/**
	 * Fetches an {@code Exam} by its ID and verifies that the authenticated user
	 * is the owner of the course to which this exam belongs.
	 *
	 * @param id            the ID of the exam to retrieve
	 * @param userProvider  the provider to retrieve the current user
	 * @param examService   the service used to look up exams in the database
	 * @return the {@code Exam} object if it exists and belongs to a course owned by the current user
	 * @throws ResponseStatusException if:
	 *         <ul>
	 *           <li>the user is not authenticated (HTTP 401)</li>
	 *           <li>no exam with the given ID exists (HTTP 404)</li>
	 *           <li>the current user does not own the course of the found exam (HTTP 403)</li>
	 *         </ul>
	 */
	public static Exam getExam(Long id, UserProvider userProvider,
							   ExamService examService) throws ResponseStatusException {
		User user = getUser(userProvider);

		var optionalExam = examService.findById(id);

		if (optionalExam.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam" + NOT_FOUND);
		}
		if (!optionalExam.get().getCourse().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Exam" + FORBIDDEN);
		}

		return optionalExam.get();
	}

	/**
	 * Fetches a {@code Grade} by its ID and verifies that the authenticated user
	 * is authorized to access it—either as the owner of the exam or the owner of the course,
	 * depending on which association is present.
	 *
	 * @param id            the ID of the grade to retrieve
	 * @param userProvider  the provider to retrieve the current user
	 * @param gradeService  the service used to look up grades in the database
	 * @return the {@code Grade} object if it exists and is accessible by the current user
	 * @throws ResponseStatusException if:
	 *         <ul>
	 *           <li>the user is not authenticated (HTTP 401)</li>
	 *           <li>no grade with the given ID exists (HTTP 404)</li>
	 *           <li>the current user does not own the associated exam’s course or the course directly (HTTP 403)</li>
	 *         </ul>
	 */
	public static Grade getGrade(Long id, UserProvider userProvider,
								 GradeService gradeService) throws ResponseStatusException {
		User user = getUser(userProvider);

		var optionalGrade = gradeService.findById(id);

		if (optionalGrade.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}

		if (optionalGrade.get().getExam() != null
			&& !optionalGrade.get().getExam().getCourse().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		} else if (optionalGrade.get().getCourse() != null
			&& !optionalGrade.get().getCourse().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}

		return optionalGrade.get();
	}

	/**
	 * Fetches a {@code Topic} by its ID and verifies that the authenticated user
	 * is the owner of the course to which the exam (containing this topic) belongs.
	 *
	 * @param id            the ID of the topic to retrieve
	 * @param userProvider  the provider to retrieve the current user
	 * @param topicService  the service used to look up topics in the database
	 * @return the {@code Topic} object if it exists and belongs to a course owned by the current user
	 * @throws ResponseStatusException if:
	 *         <ul>
	 *           <li>the user is not authenticated (HTTP 401)</li>
	 *           <li>no topic with the given ID exists (HTTP 404)</li>
	 *           <li>the current user does not own the course of the exam that contains the topic (HTTP 403)</li>
	 *         </ul>
	 */
	public static Topic getTopic(Long id, UserProvider userProvider,
								 TopicService topicService) throws ResponseStatusException {
		var user = getUser(userProvider);

		var optionalTopic = topicService.findById(id);
		if (optionalTopic.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic" + NOT_FOUND);
		}
		if (!optionalTopic.get().getExam().getCourse().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Topic" + FORBIDDEN);
		}

		return optionalTopic.get();
	}

	/**
	 * Fetches a {@code Goal} by its ID and verifies that the authenticated user
	 * is the owner of the course to which the exam (containing the topic for this goal) belongs.
	 *
	 * @param id            the ID of the goal to retrieve
	 * @param userProvider  the provider to retrieve the current user
	 * @param goalService   the service used to look up goals in the database
	 * @return the {@code Goal} object if it exists and belongs to a course owned by the current user
	 * @throws ResponseStatusException if:
	 *         <ul>
	 *           <li>the user is not authenticated (HTTP 401)</li>
	 *           <li>no goal with the given ID exists (HTTP 404)</li>
	 *           <li>the current user does not own the course of the exam that contains the topic for this goal (HTTP 403)</li>
	 *         </ul>
	 */
	public static Goal getGoal(Long id, UserProvider userProvider,
							   GoalService goalService) throws ResponseStatusException {
		var user = getUser(userProvider);

		var optionalGoal = goalService.findById(id);
		if (optionalGoal.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal" + NOT_FOUND);
		}
		if (!optionalGoal.get().getTopic().getExam().getCourse().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Goal" + FORBIDDEN);
		}

		return optionalGoal.get();
	}

	/**
	 * Fetches an {@code Institution} by its ID and verifies that the authenticated user
	 * is the owner.
	 *
	 * @param id                   the ID of the institution to retrieve
	 * @param userProvider         the provider to retrieve the current user
	 * @param institutionService   the service used to look up institutions
	 * @return the {@code Institution} object if it exists and is owned by the user
	 * @throws ResponseStatusException if the institution is not found (404) or the user is not the owner (403)
	 */
	public static Institution getInstitution(Long id, UserProvider userProvider,
											 InstitutionService institutionService) throws ResponseStatusException {
		var user = getUser(userProvider);
		var institution = readInstitution(id,institutionService);

		if (!isInstitutionOwner(institution,user)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Institution" + FORBIDDEN);
		}

		return institution;
	}

	/**
	 * Fetches an {@code Institution} by its ID without performing any authorization checks.
	 *
	 * @param id                 the ID of the institution to retrieve
	 * @param institutionService the service used to look up institutions
	 * @return the {@code Institution} object if found
	 * @throws ResponseStatusException if no institution with the given ID exists (HTTP 404)
	 */
	public static Institution readInstitution(Long id, InstitutionService institutionService){
		var optionalInstitution = institutionService.findById(id);

		if (optionalInstitution.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Institution" + NOT_FOUND);
		}

		return optionalInstitution.get();
	}

	/**
	 * Checks if the given {@link User} is the owner of the specified {@link Institution}.
	 * @param institution The institution to check
	 * @param user The user to check
	 * @return true if the user is the owner, false otherwise
	 */
	public static boolean isInstitutionOwner( Institution institution,User user){
		return institution.getOwner().getId().equals(user.getId());
	}

	/**
	 * Checks if the currently authenticated user is the owner of the specified {@link Institution}.
	 * @param institution The institution to check
	 * @param userProvider The provider to retrieve the current user
	 * @return true if the current user is the owner, false otherwise
	 */
	public static boolean isInstitutionOwner( Institution institution,UserProvider userProvider){
		var user = userProvider.getUser();

		return isInstitutionOwner(institution,user);
	}

	/**
	 * Fetches a {@code CourseTemplate} by ID and verifies that the authenticated user
	 * is authorized to access it (either as direct owner or as owner of the parent institution).
	 *
	 * @param id                    the ID of the course template to retrieve
	 * @param userProvider          the provider to retrieve the current user
	 * @param courseTemplateService the service used to look up course templates
	 * @return the {@code CourseTemplate} object if found and accessible
	 * @throws ResponseStatusException if not found (404) or access is denied (403)
	 */
	public static CourseTemplate getCourseTemplate(Long id, UserProvider userProvider,
												   CourseTemplateService courseTemplateService) throws ResponseStatusException {
		var user = getUser(userProvider);
		var courseTemplate = readCourseTemplate(id,courseTemplateService);

		if(!courseTemplate.getOwner().getId().equals(user.getId())
		   && !courseTemplate.getInstitution().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "CourseTemplate" + FORBIDDEN);
		}

		return courseTemplate;
	}

	/**
	 * Fetches a {@code CourseTemplate} by its ID without performing any authorization checks.
	 *
	 * @param id                    the ID of the course template to retrieve
	 * @param courseTemplateService the service used to look up course templates
	 * @return the {@code CourseTemplate} object if found
	 * @throws ResponseStatusException if no course template with the given ID exists (HTTP 404)
	 */
	public static CourseTemplate readCourseTemplate(Long id,
											  CourseTemplateService courseTemplateService) throws ResponseStatusException {
		var optionalCourseTemplate = courseTemplateService.findById(id);

		if (optionalCourseTemplate.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CourseTemplate" + NOT_FOUND);
		}

		return optionalCourseTemplate.get();
	}

	/**
	 * Fetches an {@code ExamTemplate} by ID and verifies that the authenticated user
	 * is authorized to access it (as owner of the parent course template or its institution).
	 *
	 * @param id                  the ID of the exam template to retrieve
	 * @param userProvider        the provider to retrieve the current user
	 * @param examTemplateService the service used to look up exam templates
	 * @return the {@code ExamTemplate} object if found and accessible
	 * @throws ResponseStatusException if not found (404) or access is denied (403)
	 */
	public static ExamTemplate getExamTemplate(Long id, UserProvider userProvider,
							   ExamTemplateService examTemplateService) throws ResponseStatusException {
		User user = getUser(userProvider);

		var optionalExamTemplate = examTemplateService.findById(id);

		if (optionalExamTemplate.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ExamTemplate" + NOT_FOUND);
		}
		if (!optionalExamTemplate.get().getCourse_template().getOwner().getId().equals(user.getId())
		        && !optionalExamTemplate.get().getCourse_template().getInstitution().getOwner().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ExamTemplate" + FORBIDDEN);
		}

		return optionalExamTemplate.get();
	}
}
