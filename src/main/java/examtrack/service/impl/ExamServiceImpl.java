package examtrack.service.impl;

import examtrack.model.entity.Course;
import examtrack.model.entity.Exam;
import examtrack.model.entity.User;
import examtrack.repository.ExamRepository;
import examtrack.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Service implementation of the {@link ExamService} interface,
 * providing CRUD operations for {@link Exam} entities. Delegates data access
 * to {@link ExamRepository}.
 */
@Service
public class ExamServiceImpl implements ExamService {
	@Autowired
	private ExamRepository examRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Exam> findByOwner(User owner) {
		return examRepository.findByCourseOwner(owner);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Exam create(Course course, LocalDateTime date, String description) {
		Exam exam = new Exam();
		exam.setCourse(course);
		exam.setDate(date);
		exam.setDescription(description);
		return examRepository.saveAndFlush(exam);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Exam> findById(Long id) {
		return examRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(Exam exam) {
		examRepository.saveAndFlush(exam);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void delete(Exam exam) {
		examRepository.delete(exam);
	}
}
