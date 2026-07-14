package examtrack.repository;

import examtrack.model.entity.Grade;
import examtrack.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {
	List<Grade> findByCourseOwner(User user);
	List<Grade> findByExamCourseOwner(User user);
}
