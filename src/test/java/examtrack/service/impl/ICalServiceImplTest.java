package examtrack.service.impl;

import examtrack.model.entity.*;
import examtrack.repository.UserRepository;
import examtrack.service.ExamService;
import examtrack.service.ICalService;
import examtrack.service.TopicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ExtendWith(SpringExtension.class)
class ICalServiceImplTest {

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private TopicService topicService;

    @MockitoBean
    private ExamService examService;

    @Autowired
    private ICalService iCalService;

    @TestConfiguration
    static class ICalServiceImplTestContextConfiguration {
        @Bean
        public ICalService iCalService(UserRepository userRepository, TopicService topicService, ExamService examService) {
            return new ICalServiceImpl(userRepository, topicService, examService);
        }
    }

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
    }

    @Test
    void testRegenerateUUID() {
        String originalUUID = testUser.getICalUUID();

        String newUUID = iCalService.regenerateUUID(testUser);

        verify(userRepository, times(1)).save(testUser);
        assertNotNull(newUUID);
        assertNotEquals(originalUUID, newUUID);
        assertEquals(newUUID, testUser.getICalUUID());
    }

    @Test
    void testGetICalUUID_whenExists() {
        String existingUUID = UUID.randomUUID().toString();
        testUser.setICalUUID(existingUUID);

        String resultUUID = iCalService.getICalUUID(testUser);

        assertEquals(existingUUID, resultUUID);
        verify(userRepository, never()).save(any());
    }

    @Test
    void testGetICalUUID_whenNotExists() {
        testUser.setICalUUID(null);

        String newUUID = iCalService.getICalUUID(testUser);

        assertNotNull(newUUID);
        assertEquals(newUUID, testUser.getICalUUID());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void testGetIcs_userNotFound() {
        String fakeUUID = "fake-uuid";
        when(userRepository.findByiCalUUID(fakeUUID)).thenReturn(Optional.empty());

        Exception exception = assertThrows(IllegalArgumentException.class, () -> iCalService.getIcs(fakeUUID));

        assertEquals("User not found for iCal UUID: " + fakeUUID, exception.getMessage());
    }

    @Test
    void testGetIcs_successWithData() {
        // --- GIVEN ---
        String uuid = UUID.randomUUID().toString();
        testUser.setICalUUID(uuid);

        Course course = new Course();
        course.setAbbreviation("BIE-PA1");

        Exam exam = new Exam();
        exam.setId(1L);
        exam.setCourse(course);
        exam.setDate(LocalDateTime.of(2025, 12, 20, 14, 0));
        exam.setDescription("Final exam for BIE-PA1.");

        Grade grade = new Grade();
        grade.setGrade('A');
        grade.setDescription("Excellent work");
        exam.setGrade(grade);

        Goal goal = new Goal();
        goal.setStart(LocalDateTime.of(2025, 12, 1, 0, 0));
        goal.setEnd(LocalDateTime.of(2025, 12, 5, 23, 59));

        Topic topic = new Topic();
        topic.setId(2L);
        topic.setTitle("Recursion");
        topic.setExam(exam);
        topic.setGoal(goal);
        topic.setProgress(50.0);
        topic.setDescription("Practice the recursion in c");

        exam.setTopics(List.of(topic));

        when(userRepository.findByiCalUUID(uuid)).thenReturn(Optional.of(testUser));
        when(examService.findByOwner(testUser)).thenReturn(List.of(exam));
        when(topicService.findByOwner(testUser)).thenReturn(List.of(topic));

        // --- WHEN ---
        String icsString = iCalService.getIcs(uuid);

        // --- THEN ---
        assertNotNull(icsString);

        // General calendar properties
        assertTrue(icsString.contains("BEGIN:VCALENDAR"));
        assertTrue(icsString.contains("PRODID:-//ExamTrack//iCal4j 4.1//EN"));
        assertTrue(icsString.contains("VERSION:2.0"));
        assertTrue(icsString.contains("CALSCALE:GREGORIAN"));
        assertTrue(icsString.contains("END:VCALENDAR"));

        // Exam Event
        assertTrue(icsString.contains("BEGIN:VEVENT"));
        assertTrue(icsString.contains("SUMMARY:Exam: BIE-PA1"));
        assertTrue(icsString.contains("UID:exam-1"));
        assertTrue(icsString.contains("DURATION:PT2H"));

        assertTrue(icsString.contains("DESCRIPTION:Final exam for BIE-PA1."));
        assertTrue(icsString.contains("Topics covered:"));
        assertTrue(icsString.contains("- Recursion"));
        assertTrue(icsString.contains("--- Grade Information ---"));
        assertTrue(icsString.contains("Letter Grade: A"));
        assertTrue(icsString.contains("Notes: Excellent work"));


        // Topic Event
        assertTrue(icsString.contains("SUMMARY:[BIE-PA1] Recursion"));
        assertTrue(icsString.contains("UID:topic-2"));
        assertTrue(icsString.contains("DESCRIPTION:Practice the recursion in c"));
        assertTrue(icsString.contains("Current Progress: 50.0%"));
        assertTrue(icsString.contains("Related Exam: BIE-PA1 on"));

        // Assert that the topic event has the exact start and end times from the goal.
        ZonedDateTime topicZonedStart = goal.getStart().atZone(ZoneId.systemDefault());
        ZonedDateTime topicZonedEnd = goal.getEnd().atZone(ZoneId.systemDefault());

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        assertTrue(icsString.contains("DTSTART:" + topicZonedStart.format(dateTimeFormatter)));
        assertTrue(icsString.contains("DTEND:" + topicZonedEnd.format(dateTimeFormatter)));
    }

    @Test
    void testGetIcs_noData() {
        String uuid = UUID.randomUUID().toString();
        testUser.setICalUUID(uuid);

        when(userRepository.findByiCalUUID(uuid)).thenReturn(Optional.of(testUser));
        when(examService.findByOwner(testUser)).thenReturn(Collections.emptyList());
        when(topicService.findByOwner(testUser)).thenReturn(Collections.emptyList());

        String icsString = iCalService.getIcs(uuid);

        assertNotNull(icsString);
        assertTrue(icsString.contains("BEGIN:VCALENDAR"));
        assertFalse(icsString.contains("BEGIN:VEVENT"));
        assertTrue(icsString.contains("END:VCALENDAR"));
    }
}
