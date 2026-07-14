package examtrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Goal {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(targetEntity = Topic.class)
	@JoinColumn(name = "topic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_topic_id"))
	private Topic topic;

	@Column
	@NotNull
	private LocalDateTime start;

	@Column
	@NotNull
	private LocalDateTime end;
}
