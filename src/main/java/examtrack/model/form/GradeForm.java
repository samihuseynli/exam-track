package examtrack.model.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GradeForm {
	private static final String VALID_GRADE_CHARACTERS = "ABCDEF";

	private Character grade=null;
	@Min(value = 0,message = "Points have to be represented by non-negative numbers")
	private Long points=null;
	private Boolean passed=null;
	private String description=null;
	@NotNull(message = "Date must not be empty")
	private LocalDateTime date=null;


	@AssertTrue(message = "Exactly one type of grade must be specified")
	public boolean isXORValidation(){

		return ((grade != null ? 1 : 0 ) +
			(points != null ? 1 : 0) +
			(passed != null ? 1 : 0) ) == 1 ;
	}

	@AssertTrue(message = "Grade has to be represented by one of the following characters: A, B, C, D, E, F")
	public boolean isValidateGrade(){
		if(grade == null){
			return true;
		}
		return VALID_GRADE_CHARACTERS.contains(grade.toString());
	}

	public Object getGradeValue(){
		if(grade != null){
			return grade;
		}
		else if(points != null){
			return points;
		}
		return passed;
	}
	public void setGrade(Character grade) {
		this.grade = grade == null ? null : Character.toUpperCase(grade);
	}

	public void setGradeValue(Object gradeValue) {
		switch (gradeValue){
			case Long points -> this.setPoints(points);
			case Boolean passed -> this.setPassed(passed);
			case Character grade -> this.setGrade(grade);
			default -> throw new IllegalArgumentException("Grade not supported");
		}
	}
}
