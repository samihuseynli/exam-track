package examtrack.repository;

import examtrack.model.entity.Topic;
import examtrack.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
	List<Topic> findByExamCourseOwner(User owner);
}
