package examtrack.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.UUID;

import java.util.List;

@Data
@Entity
@Table(uniqueConstraints = {@UniqueConstraint(name = "uc_user_username", columnNames = {"username"})})
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	@NotBlank
	@Length(min = 6, max = 32)
	private String username;

	@Column
	@NotBlank
	@Length(min = 6, max = 255)
	private String password;

	@Column
	@UUID
	private String iCalUUID;

	@Column
	@NotNull
	private Role role = Role.USER;

	@OneToMany(mappedBy = "owner", cascade = CascadeType.REMOVE)
	private List<Course> courses;

	@OneToMany(mappedBy = "owner")
	private List<Institution> institutions;

	@Getter
	@RequiredArgsConstructor
	public enum Role {
		USER("USER"), ADMIN("ADMIN"), INSTITUTION("INSTITUTION");

		private final String roleName;
	}
}
