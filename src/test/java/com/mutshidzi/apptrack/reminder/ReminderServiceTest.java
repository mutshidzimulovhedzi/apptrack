package com.mutshidzi.apptrack.reminder;

import com.mutshidzi.apptrack.tracker.JobApplication;
import com.mutshidzi.apptrack.tracker.JobApplicationRepository;
import com.mutshidzi.apptrack.user.AppUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit tests for ReminderService. Email sending and the database are mocked, so nothing is really sent. */
@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 1);

    @Mock
    private JobApplicationRepository repository;

    @Mock
    private JavaMailSender mailSender;

    private final AppUser thandi = new AppUser("thandi@example.com", "Thandi", "{bcrypt}x");
    private final AppUser sipho = new AppUser("sipho@example.com", "Sipho", "{bcrypt}x");

    private ReminderService service(String from) {
        return new ReminderService(repository, mailSender, from);
    }

    private JobApplication app(AppUser owner, String company, LocalDate deadline) {
        JobApplication a = new JobApplication();
        a.setOwner(owner);
        a.setCompany(company);
        a.setProgramme("Graduate Programme 2027");
        a.setType(JobApplication.Type.GRADUATE_PROGRAMME);
        a.setDeadline(deadline);
        a.setStatus(JobApplication.Status.NOT_APPLIED);
        return a;
    }

    @Test
    void dailyJobSendsOneEmailPerUser() {
        when(repository.findAllByStatusAndDeadlineIn(any(), any())).thenReturn(List.of(
                app(thandi, "Absa", TODAY.plusDays(1)),
                app(thandi, "Capitec", TODAY.plusDays(7)),
                app(sipho, "Investec", TODAY.plusDays(7))));

        int sent = service("apptrack@gmail.com").sendDailyReminders(TODAY);

        assertEquals(2, sent);
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(2)).send(captor.capture());
        SimpleMailMessage first = captor.getAllValues().get(0);
        assertArrayEquals(new String[] {"thandi@example.com"}, first.getTo());
        assertEquals("AppTrack: 2 application deadlines coming up", first.getSubject());
    }

    @Test
    void dailyJobSendsNothingWhenNothingIsDue() {
        when(repository.findAllByStatusAndDeadlineIn(any(), any())).thenReturn(List.of());

        assertEquals(0, service("apptrack@gmail.com").sendDailyReminders(TODAY));
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void dailyJobDoesNothingWhenEmailIsNotSetUp() {
        assertEquals(0, service("").sendDailyReminders(TODAY));
        verifyNoInteractions(repository, mailSender);
    }

    @Test
    void sendNowSendsNoEmailWhenNothingIsDueThisWeek() {
        when(repository.findAllByOwnerAndStatusAndDeadlineBetweenOrderByDeadlineAsc(any(), any(), any(), any()))
                .thenReturn(List.of());

        assertEquals(0, service("apptrack@gmail.com").sendUpcomingTo(thandi, TODAY));
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void emailTextSaysWhenEachDeadlineIs() {
        String body = ReminderService.buildBody("Thandi", List.of(
                app(thandi, "Absa", TODAY.plusDays(1)),
                app(thandi, "Capitec", TODAY.plusDays(7))), TODAY);

        assertTrue(body.startsWith("Hi Thandi,"));
        assertTrue(body.contains("Absa - Graduate Programme 2027"));
        assertTrue(body.contains("(tomorrow)"));
        assertTrue(body.contains("(in 7 days)"));
    }
}
