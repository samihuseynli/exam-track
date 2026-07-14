package examtrack.repository;

import examtrack.model.entity.CourseTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseTemplateRepository extends JpaRepository<CourseTemplate, Long> {
}
