package examtrack.service.impl;

import examtrack.model.entity.Institution;
import examtrack.model.entity.User;
import examtrack.repository.InstitutionRepository;
import examtrack.service.InstitutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Spring Service implementation of the {@link InstitutionService} interface,
 * handling creation, retrieval, updates, and deletion of institutions, as well as managing institution members.
 * Delegates data access to {@link InstitutionRepository}.
 */
@Service
public class InstitutionServiceImpl implements InstitutionService {

	@Autowired
	private InstitutionRepository institutionRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Institution> findByOwner(User owner) {
		return institutionRepository.findByOwner(owner);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Institution> findAll() {
		return institutionRepository.findAll();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<User> findMembers(Institution institution) {
		return institution.getMembers();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Institution> findById(long id) {
		return institutionRepository.findById(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean contains(Institution institution, User user) {
		return institutionRepository.existsByIdAndMembers_Id(institution.getId(), user.getId());
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean addMember(User member, Institution institution) {

		if (contains(institution, member)) {
			return false;
		}
		institution.getMembers().add(member);
		institutionRepository.saveAndFlush(institution);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean removeMember(User member, Institution institution) {
		if (institution.getOwner().getId().equals(member.getId())) {
			return false;
		}
		if (!contains(institution, member)) {
			return false;
		}

		var newMemberList = institution.getMembers().stream()
			.filter(m -> !m.getId().equals(member.getId())).collect(Collectors.toList());
		institution.setMembers(newMemberList);

		institutionRepository.saveAndFlush(institution);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Institution create(User owner, String name, String description) {
		var institution = new Institution();
		institution.setName(name);
		institution.setDescription(description);
		institution.setOwner(owner);
		institution.setMembers(Collections.singletonList(owner));
		return institutionRepository.saveAndFlush(institution);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(Institution institution) {
		institutionRepository.saveAndFlush(institution);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void delete(Institution institution) {
		institutionRepository.delete(institution);
	}
}
