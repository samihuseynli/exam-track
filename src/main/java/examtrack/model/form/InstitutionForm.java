package examtrack.model.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InstitutionForm {
	@NotBlank(message = "Institution name must be defined.")
	@Size(max = 255, message = "Institution name cannot be longer than 255 characters.")
	private String name = null;

	private String description = null;
}
