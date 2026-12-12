package com.mutshidzi.apptrack.tracker;

import com.mutshidzi.apptrack.user.AppUser;
import com.mutshidzi.apptrack.user.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JobApplicationController.
 * The repositories are Mockito "mocks" (fakes), so these tests check the controller's
 * logic only and do not need the database. A fake logged-in user is passed as the Principal.
 */
@ExtendWith(MockitoExtension.class)
class JobApplicationControllerTest {

    @Mock
    private JobApplicationRepository repository;

    @Mock
    private AppUserRepository users;

    private JobApplicationController controller;

    private final AppUser me = new AppUser("me@example.com", "Me", "{bcrypt}hash");
    private final Principal principal = () -> "me@example.com";

    @BeforeEach
    void setUp() {
        controller = new JobApplicationController(repository, users);
        when(users.findByEmailIgnoreCase("me@example.com")).thenReturn(Optional.of(me));
    }

    private JobApplication sample(String company) {
        JobApplication a = new JobApplication();
        a.setCompany(company);
        a.setProgramme("IT Graduate Programme 2027");
        a.setType(JobApplication.Type.GRADUATE_PROGRAMME);
        a.setDeadline(LocalDate.of(2027, 3, 31));
        a.setStatus(JobApplication.Status.NOT_APPLIED);
        return a;
    }

    @Test
    void listReturnsOnlyMyApplicationsSortedByDeadline() {
        List<JobApplication> mine = List.of(sample("Absa"), sample("Standard Bank"));
        when(repository.findAllByOwnerOrderByDeadlineAsc(me)).thenReturn(mine);

        assertEquals(mine, controller.list(principal));
    }

    @Test
    void getReturns200WhenTheApplicationIsMine() {
        JobApplication app = sample("Standard Bank");
        when(repository.findByIdAndOwner(1L, me)).thenReturn(Optional.of(app));

        ResponseEntity<JobApplication> response = controller.get(1L, principal);

        assertEquals(200, response.getStatusCode().value());
        assertSame(app, response.getBody());
    }

    @Test
    void getReturns404WhenMissingOrSomeoneElses() {
        when(repository.findByIdAndOwner(99L, me)).thenReturn(Optional.empty());

        assertEquals(404, controller.get(99L, principal).getStatusCode().value());
    }

    @Test
    void createSetsMeAsOwnerAndReturns201() {
        JobApplication app = sample("Capitec");
        when(repository.save(app)).thenReturn(app);

        ResponseEntity<JobApplication> response = controller.create(app, principal);

        assertEquals(201, response.getStatusCode().value());
        assertSame(me, app.getOwner());
        verify(repository).save(app);
    }

    @Test
    void updateCopiesNewValuesOntoMyApplication() {
        JobApplication existing = sample("Discovery");
        JobApplication changes = sample("Discovery");
        changes.setStatus(JobApplication.Status.INTERVIEW);
        changes.setNotes("Interview on 10 Feb");
        when(repository.findByIdAndOwner(5L, me)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        ResponseEntity<JobApplication> response = controller.update(5L, changes, principal);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(JobApplication.Status.INTERVIEW, existing.getStatus());
        assertEquals("Interview on 10 Feb", existing.getNotes());
    }

    @Test
    void updateReturns404AndSavesNothingWhenNotMine() {
        when(repository.findByIdAndOwner(42L, me)).thenReturn(Optional.empty());

        assertEquals(404, controller.update(42L, sample("Investec"), principal).getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void deleteReturns204WhenTheApplicationIsMine() {
        JobApplication app = sample("Absa");
        when(repository.findByIdAndOwner(3L, me)).thenReturn(Optional.of(app));

        assertEquals(204, controller.delete(3L, principal).getStatusCode().value());
        verify(repository).delete(app);
    }

    @Test
    void deleteReturns404AndDeletesNothingWhenNotMine() {
        when(repository.findByIdAndOwner(7L, me)).thenReturn(Optional.empty());

        assertEquals(404, controller.delete(7L, principal).getStatusCode().value());
        verify(repository, never()).delete(any());
    }
}
