package examtrack.service.impl;

import examtrack.model.entity.Course;
import examtrack.model.entity.Exam;
import examtrack.model.entity.Grade;
import examtrack.model.entity.User;
import examtrack.repository.GradeRepository;
import examtrack.service.GradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Service implementation of the {@link GradeService} interface,
 * providing CRUD operations for {@link Grade} entities. Delegates data access
 * to {@link GradeRepository} and handles conflict detection when creating exam grades.
 */
@Service
public class GradeServiceImpl implements GradeService {
	@Autowired
	private GradeRepository gradeRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Grade> findByOwner(User owner){
		List<Grade> grades = gradeRepository.findByCourseOwner(owner);
		grades.addAll(gradeRepository.findByExamCourseOwner(owner));
		return grades;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Grade> findById(Long id){
		return gradeRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Creates a grade tied to an exam. Supports Boolean, Character, and Long types.
	 * Throws {@link IllegalStateException} if a grade for the exam already exists.
	 * </p>
	 */
	@Override
	public Grade create(Exam exam, Object grade,
						LocalDateTime date, String description) throws IllegalStateException, IllegalArgumentException {
		Grade gradeEntity;
		gradeEntity = switch (grade) {
			case Long points -> Grade.createExamGrade(exam, points);
			case Character gradeCh -> Grade.createExamGrade(exam, gradeCh);
			case Boolean passed -> Grade.createExamGrade(exam, passed);
			default -> throw new IllegalArgumentException("Grade not supported");
		};

		gradeEntity.setDate(date);
		gradeEntity.setDescription(description);

		try {
			gradeRepository.saveAndFlush(gradeEntity);
		}
		catch (DataIntegrityViolationException e) {
			throw new IllegalStateException("Grade for the exam already exists", e);
		}

		return gradeEntity;
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Creates a grade tied to a course. Supports Boolean, Character, and Long types.
	 * </p>
	 */
	@Override
	public Grade create(Course course, Object grade,
						LocalDateTime date, String description){
		var gradeEntity =  switch (grade){
			case Long points -> Grade.createCourseGrade(course,points);
			case Character gradeCh -> Grade.createCourseGrade(course,gradeCh);
			case Boolean passed -> Grade.createCourseGrade(course,passed);
			default -> throw new IllegalArgumentException("Grade not supported");
		};

		gradeEntity.setDate(date);
		gradeEntity.setDescription(description);

		return gradeRepository.saveAndFlush(gradeEntity);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(Grade grade){
		gradeRepository.saveAndFlush(grade);
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Before deletion, if the grade is associated with an exam, clears the
	 * {@code exam.grade} reference to maintain referential integrity.
	 * </p>
	 */
	@Override
	public void delete(Grade grade){
		if(grade.isExamGrade()) {
			grade.getExam().setGrade(null);
		}
		gradeRepository.delete(grade);
	}
}
