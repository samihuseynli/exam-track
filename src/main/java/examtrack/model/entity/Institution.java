package examtrack.model.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;

@Data
@Entity
public class Institution {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	@NotBlank
	@Length(min = 1, max = 255)
	private String name;

	@Column(columnDefinition = "TEXT")
	@Nullable
	private String description;

	@ManyToOne
	@JoinColumn(name = "owner_id", nullable = false,
		foreignKey = @ForeignKey(name = "fk_owner_institution"))
	private User owner;

	@ManyToMany
	private List<User> members;

	@OneToMany(mappedBy = "institution", cascade = CascadeType.REMOVE)
	private List<CourseTemplate> course_templates;

	@Override
	public String toString() {
		return name;
	}
}
