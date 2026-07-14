package examtrack.repository;

import examtrack.model.entity.ExamTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamTemplateRepository extends JpaRepository<ExamTemplate, Long> {
}
