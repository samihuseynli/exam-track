package examtrack.service.impl;

import examtrack.model.entity.Exam;
import examtrack.model.entity.Grade;
import examtrack.model.entity.Topic;
import examtrack.model.entity.User;
import examtrack.repository.UserRepository;
import examtrack.service.ExamService;
import examtrack.service.ICalService;
import examtrack.service.TopicService;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.TimeZone;
import net.fortuna.ical4j.model.TimeZoneRegistry;
import net.fortuna.ical4j.model.TimeZoneRegistryFactory;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.component.VTimeZone;
import net.fortuna.ical4j.model.property.*;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ICalServiceImpl implements ICalService {

	private static final String PROD_ID = "-//ExamTrack//iCal4j 4.1//EN";
	private static final String EXAM_UID_PREFIX = "exam-";
	private static final String TOPIC_UID_PREFIX = "topic-";

	private final UserRepository userRepository;
	private final TopicService topicService;
	private final ExamService examService;

	public ICalServiceImpl(UserRepository userRepository, TopicService topicService, ExamService examService) {
		this.userRepository = userRepository;
		this.topicService = topicService;
		this.examService = examService;
	}

	/** {@inheritDoc} */
	@Override
	public String getICalUUID(final User user) {
		return Optional.ofNullable(user.getICalUUID()).orElseGet(() -> regenerateUUID(user));
	}

	/** {@inheritDoc} */
	@Override
	public String regenerateUUID(final User user) {
		String uuid = UUID.randomUUID().toString();
		user.setICalUUID(uuid);
		userRepository.save(user);
		return uuid;
	}

	/** {@inheritDoc} */
	@Override
	public String getIcs(final String uuid) {
		final User user = userRepository.findByiCalUUID(uuid)
			.orElseThrow(() -> new IllegalArgumentException("User not found for iCal UUID: " + uuid));

		final Calendar calendar = new Calendar();
		calendar.add(new ProdId(PROD_ID));
		calendar.add(ImmutableVersion.VERSION_2_0);
		calendar.add(ImmutableCalScale.GREGORIAN);

		final ZoneId zoneId = ZoneId.systemDefault();
		final TimeZoneRegistry registry = TimeZoneRegistryFactory.getInstance().createRegistry();
		final TimeZone tz = registry.getTimeZone(zoneId.getId());
		final VTimeZone vTimeZone = tz.getVTimeZone();
		calendar.add(vTimeZone);

		addExamEventsToCalendar(calendar, user, zoneId);
		addTopicEventsToCalendar(calendar, user);

		return calendar.toString();
	}

	/**
	 * Iterates through the user's exams and adds them as VEvents to the calendar.
	 * Each event includes description, covered topics, and grade information.
	 *
	 * @param calendar The calendar to add events to
	 * @param user The user whose exams to add
	 * @param zoneId The timezone for the events
	 */
	private void addExamEventsToCalendar(final Calendar calendar, final User user, final ZoneId zoneId) {
		final List<Exam> exams = examService.findByOwner(user);
		for (final Exam exam : exams) {
			final StringBuilder descriptionBuilder = new StringBuilder();
			if (exam.getDescription() != null && !exam.getDescription().isBlank()) {
				descriptionBuilder.append(exam.getDescription()).append("\n");
			}

			if (exam.getTopics() != null && !exam.getTopics().isEmpty()) {
				descriptionBuilder.append("\nTopics covered:\n");
				exam.getTopics().forEach(topic ->
					descriptionBuilder.append("- ").append(topic.getTitle()).append("\n")
				);
			}

			descriptionBuilder.append(formatGradeDetails(exam.getGrade()));

			final ZonedDateTime zonedStart = exam.getDate().atZone(zoneId);
			final VEvent examEvent = createTimedEvent(
				zonedStart,
				"Exam: " + exam.getCourse().getAbbreviation(),
				descriptionBuilder.toString(),
				EXAM_UID_PREFIX + exam.getId().toString()
			);
			calendar.add(examEvent);
		}
	}

	/**
	 * Iterates through the user's topics and adds them as VEvents to the calendar.
	 * Each event represents the goal of the topic.
	 *
	 * @param calendar The calendar to add events to
	 * @param user The user whose topics to add
	 */
	private void addTopicEventsToCalendar(final Calendar calendar, final User user) {
		final List<Topic> topics = topicService.findByOwner(user);
		final DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);

		for (final Topic topic : topics) {
			final LocalDateTime startDate = topic.getGoal().getStart();
			final LocalDateTime endDate = topic.getGoal().getEnd();
			final Exam relatedExam = topic.getExam();

			final String baseSummary = String.format("[%s] %s", relatedExam.getCourse().getAbbreviation(), topic.getTitle());

			final StringBuilder descriptionBuilder = new StringBuilder();
			if (topic.getDescription() != null && !topic.getDescription().isBlank()) {
				descriptionBuilder.append(topic.getDescription()).append("\n\n");
			}
			descriptionBuilder.append("Current Progress: ").append(topic.getProgress()).append("%\n");
			descriptionBuilder.append("Related Exam: ").append(relatedExam.getCourse().getAbbreviation())
				.append(" on ").append(relatedExam.getDate().format(formatter));

			final VEvent topicEvent = createRangedEvent(
				startDate,
				endDate,
				baseSummary,
				descriptionBuilder.toString(),
				TOPIC_UID_PREFIX + topic.getId().toString()
			);
			calendar.add(topicEvent);
		}
	}

	/**
	 * Helper method
	 * Creates a VEvent that spans a specific date range (from start to end).
	 *
	 * @param startDate The start date and time of the event
	 * @param endDate The end date and time of the event
	 * @param summary The event summary (title)
	 * @param description The event description
	 * @param uid The unique identifier for the event
	 * @return The created VEvent
	 */
	private VEvent createRangedEvent(final LocalDateTime startDate,
									 final LocalDateTime endDate,
									 final String summary,
									 final String description,
									 final String uid) {
		final VEvent event = new VEvent();
		event.add(new DtStart<>(startDate));
		event.add(new DtEnd<>(endDate));
		event.add(new Summary(summary));
		event.add(new Description(description));
		event.add(new Uid(uid));
		return event;
	}

	/**
	 * Helper method
	 * Creates a VEvent for a specific point in time with a default duration.
	 *
	 * @param startDateTime The start date and time of the event
	 * @param summary The event summary (title)
	 * @param description The event description
	 * @param uid The unique identifier for the event
	 * @return The created VEvent
	 */
	private VEvent createTimedEvent(final ZonedDateTime startDateTime,
									final String summary,
									final String description,
									final String uid) {
		final VEvent event = new VEvent();
		event.add(new DtStart<>(startDateTime));
		event.add(new Duration(java.time.Duration.ofHours(2)));
		event.add(new Summary(summary));
		event.add(new Description(description));
		event.add(new Uid(uid));
		return event;
	}

	/**
	 * Helper method
	 * Formats the details of a {@link Grade} into a string.
	 * Handles different grade types (letter, pass/fail, points).
	 *
	 * @param grade The grade to format
	 * @return A formatted string with grade details, or an empty string if the grade is null
	 */
	private String formatGradeDetails(final Grade grade) {
		if (grade == null) {
			return "";
		}

		StringBuilder gradeDetails = new StringBuilder("\n\n--- Grade Information ---\n");

		if (grade.isGrade()) {
			gradeDetails.append("Letter Grade: ").append(grade.getGradeStringValue());
		} else if (grade.isPassed()) {
			gradeDetails.append("Status: ").append(grade.getGradeStringValue());
		} else {
			gradeDetails.append("Points: ").append(grade.getGradeStringValue());
		}

		if (grade.getDescription() != null && !grade.getDescription().isBlank()) {
			gradeDetails.append("\nNotes: ").append(grade.getDescription());
		}

		return gradeDetails.toString();
	}
}
