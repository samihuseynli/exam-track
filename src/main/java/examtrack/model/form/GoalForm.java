package examtrack.model.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GoalForm {
	@NotNull(message = "Start date must be filled")
	private LocalDateTime start = null;
 
	@NotNull(message = "End date must be filled")
	private LocalDateTime end = null;

	@AssertTrue(message = "Start date must be before end date")
	public boolean isValid() {
		if (start == null || end == null) {
			return false;
		}
		return start.isBefore(end);
	}
}
