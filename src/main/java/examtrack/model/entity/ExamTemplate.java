package examtrack.model.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Data
@Entity
public class ExamTemplate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	@NotNull
	private LocalDateTime date;

	@Column(columnDefinition = "TEXT")
	@Nullable
	private String description = null;

	@ManyToOne(targetEntity = CourseTemplate.class,fetch = FetchType.EAGER)
	@JoinColumn(name = "related_course_template_id", nullable = false, foreignKey = @ForeignKey(name = "fk_course_template_id"))
	private CourseTemplate course_template;

	@Override
	public String toString() {
		return date.toString();
	}
}
