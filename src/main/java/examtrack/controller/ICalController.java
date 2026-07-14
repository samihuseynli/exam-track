package examtrack.controller;

import examtrack.security.UserProvider;
import examtrack.service.ICalService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Controller responsible for generating and serving iCalendar (ICS) files.
 * Provides endpoints for users to get their unique calendar subscription UUID
 * and for calendar clients to fetch the ICS data.
 */
@Controller
@AllArgsConstructor
public class ICalController {
	private final ICalService ICalService;

	private final UserProvider userProvider;

	@GetMapping("/u/ical/")
	public ResponseEntity<String> getUUID() {
		var user = ControllerUtility.getUser(userProvider);
		return ResponseEntity.ok().body(ICalService.getICalUUID(user));
	}

	@GetMapping("/u/ical/regenerate")
	public ResponseEntity<String> regenerateUUID() {
		var user = ControllerUtility.getUser(userProvider);
		return ResponseEntity.ok().body(ICalService.regenerateUUID(user));
	}

	@GetMapping("/ical/{uuid}")
	public ResponseEntity<String> getTimetable(@PathVariable("uuid") String uuid) {
		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"timetable.ics\"")
			.contentType(MediaType.valueOf("text/calendar; charset=utf-8"))
			.body(ICalService.getIcs(uuid));
	}

}
