package examtrack.model.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
public class Exam {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Getter
	@Column
	@NotNull
	private LocalDateTime date;

	@Column(columnDefinition = "TEXT")
	@Nullable
	private String description = null;

	@ManyToOne(targetEntity = Course.class)
	@JoinColumn(name = "related_course_id", nullable = false, foreignKey = @ForeignKey(name = "fk_course_id"))
	private Course course;

	@OneToOne(mappedBy = "exam", cascade = CascadeType.REMOVE)
	private Grade grade;

	@OneToMany(mappedBy = "exam", cascade = CascadeType.ALL)
	private List<Topic> topics;
}
