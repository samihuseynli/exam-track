package examtrack.model.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignUpForm {
	@NotBlank(message = "Username cannot be empty.")
	@Size(min = 6, max = 32, message = "Username must be between 6 and 32 characters long.")
	private String username = null;

	@NotBlank(message = "Password cannot be empty.")
	@Size(min = 6, message = "Password must be at least 6 characters long.")
	private String password = null;
}
