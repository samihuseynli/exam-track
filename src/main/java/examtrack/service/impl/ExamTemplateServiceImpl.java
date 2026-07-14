package examtrack.service.impl;

import examtrack.model.entity.CourseTemplate;
import examtrack.model.entity.ExamTemplate;
import examtrack.repository.ExamTemplateRepository;
import examtrack.service.ExamTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Implementation of the {@link ExamTemplateService} interface that provides CRUD
 * operations for {@link ExamTemplate} entities. Delegates data access to
 * {@link ExamTemplateRepository}.
 */
@Service
public class ExamTemplateServiceImpl implements ExamTemplateService {

	@Autowired
	private ExamTemplateRepository examTemplateRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<ExamTemplate> findById(long id) {
		return examTemplateRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ExamTemplate create(CourseTemplate courseTemplate, LocalDateTime date, String description) {
		var examTemplate = new ExamTemplate();
		examTemplate.setDescription(description);
		examTemplate.setDate(date);
		examTemplate.setCourse_template(courseTemplate);
		return examTemplateRepository.save(examTemplate);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(ExamTemplate examTemplate) {
		examTemplateRepository.saveAndFlush(examTemplate);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void delete(ExamTemplate examTemplate) {
		examTemplateRepository.delete(examTemplate);
	}
}
