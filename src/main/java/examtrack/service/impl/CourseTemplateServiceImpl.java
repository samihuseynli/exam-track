package examtrack.service.impl;

import examtrack.model.entity.CourseTemplate;
import examtrack.model.entity.Institution;
import examtrack.model.entity.User;
import examtrack.repository.CourseTemplateRepository;
import examtrack.service.CourseTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementation of the {@link CourseTemplateService} interface that provides CRUD
 * operations for {@link CourseTemplate} entities. Delegates data access to
 * {@link CourseTemplateRepository}.
 */
@Service
public class CourseTemplateServiceImpl implements CourseTemplateService {

	@Autowired
	private CourseTemplateRepository courseTemplateRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<CourseTemplate> findById(long id) {
		return courseTemplateRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public CourseTemplate create(User owner, Institution institution, String abbreviation, String name) {
		var courseTemplate = new CourseTemplate();
		courseTemplate.setOwner(owner);
		courseTemplate.setAbbreviation(abbreviation);
		courseTemplate.setName(name);
		courseTemplate.setInstitution(institution);
		return courseTemplateRepository.save(courseTemplate);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(CourseTemplate courseTemplate) {
		courseTemplateRepository.saveAndFlush(courseTemplate);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void delete(CourseTemplate courseTemplate) {
		courseTemplateRepository.delete(courseTemplate);
	}
}
