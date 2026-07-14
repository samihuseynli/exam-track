package examtrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;

@Data
@Entity
public class Course {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(targetEntity = User.class)
	@JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_course_owner_id"))
	private User owner;

	@OneToMany(mappedBy = "course", cascade = CascadeType.REMOVE)
	private List<Exam> exams;

	@OneToMany(mappedBy = "course", cascade = CascadeType.REMOVE)
	private List<Grade> grades;

	@Column
	@NotBlank
	@Length(min = 1, max = 12)
	private String abbreviation;

	@Column
	@NotBlank
	@Length(min = 1, max = 128)
	private String name;
}
