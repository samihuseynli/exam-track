package examtrack.repository;

import examtrack.model.entity.Institution;
import examtrack.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InstitutionRepository extends JpaRepository<Institution, Long> {
	List<Institution> findByOwner(User owner);
	boolean existsByIdAndMembers_Id(Long id, Long members_id);
}
