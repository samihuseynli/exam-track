package examtrack.model.form;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TopicForm {
	@NotBlank(message = "Topic title must be filled")
	private String title = null;
	private String description = null;
	@Min(value = 0,message = "Progress cannot be negative")
	@Max(value = 100, message = "Progress cannot exceed 100")
	@NotNull(message = "Progress must be specified")
	private Double progress = 0.0;
}
