package examtrack.model.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamForm {
	@NotNull(message = "Course must be selected")
	private Long courseId = null;

	@NotNull(message = "Exam date must be filled")
	private LocalDateTime date = null;

	private String description = null;
}
