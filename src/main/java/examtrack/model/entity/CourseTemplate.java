package examtrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;

@Data
@Entity
public class CourseTemplate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(targetEntity = User.class)
	@JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_course_template_owner_id"))
	private User owner;

	@Column
	@NotBlank
	@Length(min = 1, max = 12)
	private String abbreviation;

	@Column
	@NotBlank
	@Length(min = 1, max = 128)
	private String name;

	@ManyToOne(targetEntity = Institution.class, fetch = FetchType.EAGER)
	@JoinColumn(name = "institution_id", nullable = false, foreignKey = @ForeignKey(name = "fk_institution_id"))
	private Institution institution;

	@OneToMany(mappedBy = "course_template", cascade = CascadeType.REMOVE)
	private List<ExamTemplate> exam_templates;

	@Override
	public String toString() {
		return abbreviation;
	}
}
