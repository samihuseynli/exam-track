package examtrack.model.form;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CourseTemplateAcquireForm {
	@NotNull
	private Long courseId;
	@Valid
	@NotNull(message = "CourseForm must not be null")
	private CourseForm courseForm;
	@Valid
	private List<ExamForm> examForms;
}
