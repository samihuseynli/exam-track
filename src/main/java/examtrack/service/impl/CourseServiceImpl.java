package examtrack.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import examtrack.model.entity.Exam;
import examtrack.model.form.CourseTemplateAcquireForm;
import examtrack.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import examtrack.model.entity.Course;
import examtrack.model.entity.User;
import examtrack.repository.CourseRepository;
import examtrack.service.CourseService;

/**
 * Implementation of the {@link CourseService} interface that provides CRUD
 * operations for {@link Course} entities. Delegates data access to
 * {@link CourseRepository}.
 */
@Service
public class CourseServiceImpl implements CourseService {
	@Autowired
	private CourseRepository repository;
	@Autowired
	private ExamRepository examRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Course> findByOwner(User owner) {
		return repository.findByOwner(owner);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Course> findById(Long id) {
		return repository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Course create(User owner, String abbreviation, String name) {
		Course entity = new Course();
		entity.setOwner(owner);
		entity.setAbbreviation(abbreviation);
		entity.setName(name);

		return repository.saveAndFlush(entity);
	}

	@Override
	public Course create(User owner, CourseTemplateAcquireForm courseTemplateAcquireForm) {
		var course = new Course();
		var courseForm = courseTemplateAcquireForm.getCourseForm();

		course.setOwner(owner);
		course.setAbbreviation(courseForm.getAbbreviation());
		course.setName(courseForm.getName());

		var courseResult = repository.save(course);

		var exams = courseTemplateAcquireForm.getExamForms().stream()
			.map(examForm -> {
				var exam = new Exam();
				exam.setCourse(courseResult);
				exam.setDate(examForm.getDate());
				exam.setDescription(examForm.getDescription());
				return exam;
			}).collect(Collectors.toList());

		examRepository.saveAll(exams);

		course.setExams(exams);

		return repository.saveAndFlush(course);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(Course course) {
		repository.saveAndFlush(course);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void delete(Course course) {
		repository.delete(course);
	}
}
