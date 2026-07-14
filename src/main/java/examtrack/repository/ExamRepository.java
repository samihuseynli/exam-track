package examtrack.repository;

import examtrack.model.entity.Exam;
import examtrack.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
	List<Exam> findByCourseOwner(User user);
}
