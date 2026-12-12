package com.mutshidzi.apptrack.reminder;

import com.mutshidzi.apptrack.tracker.JobApplication;
import com.mutshidzi.apptrack.tracker.JobApplicationRepository;
import com.mutshidzi.apptrack.user.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Emails users about deadlines that are coming up for applications they have not submitted yet.
 *  - Automatically every morning (cron in application.properties): deadlines exactly 7 days and 1 day away.
 *  - On demand from the dashboard: everything due in the next 7 days.
 */
@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    static final ZoneId SA_TIME = ZoneId.of("Africa/Johannesburg");

    private final JobApplicationRepository repository;
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public ReminderService(JobApplicationRepository repository,
                           JavaMailSender mailSender,
                           @Value("${spring.mail.username:}") String fromAddress) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public boolean isMailConfigured() {
        return fromAddress != null && !fromAddress.isBlank();
    }

    /** Runs by itself every day at the time set in apptrack.reminders.cron. */
    @Scheduled(cron = "${apptrack.reminders.cron:0 0 8 * * *}", zone = "Africa/Johannesburg")
    @Transactional(readOnly = true)
    public void sendDailyReminders() {
        int emails = sendDailyReminders(LocalDate.now(SA_TIME));
        log.info("Daily reminders: {} email(s) sent", emails);
    }

    /** @return how many emails were sent */
    int sendDailyReminders(LocalDate today) {
        if (!isMailConfigured()) {
            log.warn("Reminders skipped: email is not set up (spring.mail.username is empty)");
            return 0;
        }
        List<JobApplication> due = repository.findAllByStatusAndDeadlineIn(
                JobApplication.Status.NOT_APPLIED, List.of(today.plusDays(1), today.plusDays(7)));

        // One email per user, listing all of their due applications.
        Map<String, List<JobApplication>> byEmail = new LinkedHashMap<>();
        Map<String, AppUser> owners = new LinkedHashMap<>();
        for (JobApplication app : due) {
            AppUser owner = app.getOwner();
            if (owner == null) {
                continue; // created before accounts existed
            }
            byEmail.computeIfAbsent(owner.getEmail(), k -> new java.util.ArrayList<>()).add(app);
            owners.putIfAbsent(owner.getEmail(), owner);
        }

        int sent = 0;
        for (Map.Entry<String, List<JobApplication>> entry : byEmail.entrySet()) {
            if (send(owners.get(entry.getKey()), entry.getValue(), today)) {
                sent++;
            }
        }
        return sent;
    }

    /**
     * The dashboard's "Email me my upcoming deadlines" button.
     * @return how many applications were in the email (0 = nothing due, so no email was sent)
     * @throws IllegalStateException if email is not set up, MailException if sending failed
     */
    @Transactional(readOnly = true)
    public int sendUpcomingTo(AppUser user, LocalDate today) {
        if (!isMailConfigured()) {
            throw new IllegalStateException("Email is not set up");
        }
        List<JobApplication> upcoming = repository.findAllByOwnerAndStatusAndDeadlineBetweenOrderByDeadlineAsc(
                user, JobApplication.Status.NOT_APPLIED, today, today.plusDays(7));
        if (upcoming.isEmpty()) {
            return 0;
        }
        mailSender.send(buildMessage(user, upcoming, today));
        return upcoming.size();
    }

    private boolean send(AppUser user, List<JobApplication> apps, LocalDate today) {
        try {
            mailSender.send(buildMessage(user, apps, today));
            return true;
        } catch (MailException e) {
            log.error("Could not send reminder to {}: {}", user.getEmail(), e.getMessage());
            return false;
        }
    }

    SimpleMailMessage buildMessage(AppUser user, List<JobApplication> apps, LocalDate today) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(user.getEmail());
        message.setSubject(apps.size() == 1
                ? "AppTrack: 1 application deadline coming up"
                : "AppTrack: " + apps.size() + " application deadlines coming up");
        message.setText(buildBody(user.getName(), apps, today));
        return message;
    }

    static String buildBody(String name, List<JobApplication> apps, LocalDate today) {
        StringBuilder body = new StringBuilder();
        body.append("Hi ").append(name).append(",\n\n");
        body.append("These applications are still marked \"Not applied\" and their deadlines are close:\n\n");
        for (JobApplication app : apps) {
            long days = ChronoUnit.DAYS.between(today, app.getDeadline());
            String when = days == 0 ? "TODAY" : days == 1 ? "tomorrow" : "in " + days + " days";
            body.append("- ").append(app.getCompany()).append(" - ").append(app.getProgramme())
                .append("\n  Deadline: ").append(app.getDeadline()).append(" (").append(when).append(")\n");
            if (app.getLink() != null && !app.getLink().isBlank()) {
                body.append("  Apply: ").append(app.getLink()).append("\n");
            }
            body.append("\n");
        }
        body.append("Good luck!\nAppTrack\n");
        return body.toString();
    }
}
