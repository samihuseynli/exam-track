package examtrack.model.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
@Entity
@Table
public class Topic {
	public Topic() {
	}

	public Topic(Exam exam, String title, @Nullable String description) {
		this.exam = exam;
		this.title = title;
		this.description = description;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;


	@Column
	@NotBlank
	@Length(min = 1, max = 255)
	private String title;

	@Column(columnDefinition = "TEXT")
	@Nullable
	private String description = null;


	@Column
	@NotNull
	private Double progress = 0.0;

	@ManyToOne
	@JoinColumn(name = "exam_id", nullable = false, foreignKey = @ForeignKey(name = "fk_topic_exam"))
	private Exam exam;


	@OneToOne(mappedBy = "topic", cascade = CascadeType.REMOVE)
	private Goal goal;
}
