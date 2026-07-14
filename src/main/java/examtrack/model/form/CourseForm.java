package examtrack.model.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourseForm {
	@NotBlank(message = "Course abbreviation must be defined.")
	@Size(max = 12, message = "Abbreviation cannot be longer than 12 characters.")
	private String abbreviation = null;

	@NotBlank(message = "Course name must be defined.")
	@Size( max = 128, message = "Course name cannot be longer than 128 characters.")
	private String name = null;
}
