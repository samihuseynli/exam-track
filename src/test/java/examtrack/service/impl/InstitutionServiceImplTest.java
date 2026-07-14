package examtrack.service.impl;

import examtrack.model.entity.Institution;
import examtrack.model.entity.User;
import examtrack.repository.InstitutionRepository;
import examtrack.service.CourseService;
import examtrack.service.InstitutionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
public class InstitutionServiceImplTest {
	@MockitoBean
	private InstitutionRepository institutionRepository;

	@Autowired
	private InstitutionService institutionService;

	private User user1 = new User(){
		{
			setId(1L);
			setUsername("User1");
			setPassword("Password1");
		}
	};
	private User user2 = new User(){
		{
			setId(2L);
			setUsername("User2");
			setPassword("Password2");
		}
	};
	private Institution institution1 = 		new Institution(){
		{
			setId(1L);
			setName("Institution1");
			setDescription("Description1");
			setOwner(user1);
			setMembers(new ArrayList<>(Collections.singletonList(user1)));
		}
	};

	private Institution institution2 = 		new Institution(){
		{
			setId(2L);
			setName("Institution2");
			setDescription("Description2");
			setOwner(user2);
			setMembers(new ArrayList<>(Collections.singletonList(user2)));
		}
	};

	private List<Institution> institutions = new ArrayList<>(List.of(institution1,institution2));

	@TestConfiguration
	static class InstitutionServiceImplTestContextConfiguration {
		@Bean
		public InstitutionService institutionService() {
			return new InstitutionServiceImpl();
		}
	}

	@BeforeEach
	public void setUp() {
		when(institutionRepository.saveAndFlush(any()))
			.thenAnswer(i -> {
				Institution institution =i.getArgument(0);
				boolean  exists = false;

				for (Institution inst : institutions) {
					if (institution.getId().equals(inst.getId())) {
						exists = true;
						inst = institution;
						break;
					}
				}
				if (!exists) {
					fail();
				}

				return institution;
			});

		when(institutionRepository.existsByIdAndMembers_Id(any(),any())).thenAnswer(i -> {
			for(Institution institution : institutions) {
				if(institution.getId().equals(i.getArgument(0))) {
					var members = institution.getMembers();
					for(User member : members) {
						if(member.getId().equals(i.getArgument(1))) {
							return true;
						}
					}
				}
			}
			return false;
		});
	}

	@Test
	void testMembership(){
		//Owners are members of its institutions
		assertTrue(institutionService.contains(institution1,user1));
		assertTrue(institutionService.contains(institution2,user2));

		//Users are already members
		assertFalse(institutionService.addMember(user1,institution1));
		assertFalse(institutionService.addMember(user2,institution2));

		//Are not members yet
		assertFalse(institutionService.contains(institution1,user2));
		assertFalse(institutionService.contains(institution2,user1));

		//Cannot add twice
		assertTrue(institutionService.addMember(user2,institution1));
		assertFalse(institutionService.addMember(user2,institution1));

		//Check membership
		assertTrue(institutionService.contains(institution1,user1));
		assertTrue(institutionService.contains(institution2,user2));
		assertTrue(institutionService.contains(institution1,user2));

		assertFalse(institutionService.contains(institution2,user1));

		//Cannot add twice
		assertTrue(institutionService.addMember(user1,institution2));
		assertFalse(institutionService.addMember(user1,institution2));

		//Check membership
		assertTrue(institutionService.contains(institution1,user1));
		assertTrue(institutionService.contains(institution2,user2));
		assertTrue(institutionService.contains(institution1,user2));
		assertTrue(institutionService.contains(institution2,user1));

		//Cannot remove twice
		assertTrue(institutionService.removeMember(user1,institution2));
		assertFalse(institutionService.removeMember(user1,institution2));

		//Check membership
		assertTrue(institutionService.contains(institution1,user1));
		assertTrue(institutionService.contains(institution2,user2));
		assertTrue(institutionService.contains(institution1,user2));

		assertFalse(institutionService.contains(institution2,user1));

		//Cannot remove twice
		assertTrue(institutionService.removeMember(user2,institution1));
		assertFalse(institutionService.removeMember(user2,institution1));

		//Check membership
		assertTrue(institutionService.contains(institution1,user1));
		assertTrue(institutionService.contains(institution2,user2));

		assertFalse(institutionService.contains(institution1,user2));
		assertFalse(institutionService.contains(institution2,user1));

		//Owners cannot be removed
		assertFalse(institutionService.removeMember(user1,institution1));
		assertFalse(institutionService.removeMember(user2,institution2));
	}

}
