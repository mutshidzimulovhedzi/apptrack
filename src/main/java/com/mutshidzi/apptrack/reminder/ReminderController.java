package com.mutshidzi.apptrack.reminder;

import com.mutshidzi.apptrack.user.AppUser;
import com.mutshidzi.apptrack.user.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

/** POST /api/reminders/send-now : email me my "Not applied" deadlines in the next 7 days. */
@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private static final Logger log = LoggerFactory.getLogger(ReminderController.class);

    private final ReminderService reminders;
    private final AppUserRepository users;

    public ReminderController(ReminderService reminders, AppUserRepository users) {
        this.reminders = reminders;
        this.users = users;
    }

    @PostMapping("/send-now")
    public ResponseEntity<Map<String, Object>> sendNow(Principal principal) {
        AppUser me = users.findByEmailIgnoreCase(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!reminders.isMailConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Email is not set up on the server yet"));
        }
        try {
            int count = reminders.sendUpcomingTo(me, LocalDate.now(ReminderService.SA_TIME));
            return ResponseEntity.ok(Map.of("applications", count, "sentTo", me.getEmail()));
        } catch (MailException e) {
            log.error("Reminder email failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "The email could not be sent. Check the Gmail app password."));
        }
    }
}
