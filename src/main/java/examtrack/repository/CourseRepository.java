package examtrack.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import examtrack.model.entity.Course;
import examtrack.model.entity.User;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
	List<Course> findByOwner(User owner);
}
