package com.mutshidzi.apptrack.tracker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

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
 * The repository is replaced by a Mockito "mock" (a fake), so these tests
 * check the controller's logic only and do not need the database.
 */
@ExtendWith(MockitoExtension.class)
class JobApplicationControllerTest {

    @Mock
    private JobApplicationRepository repository;

    private JobApplicationController controller;

    @BeforeEach
    void setUp() {
        controller = new JobApplicationController(repository);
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
    void listReturnsApplicationsSortedByDeadline() {
        List<JobApplication> sorted = List.of(sample("Absa"), sample("Standard Bank"));
        when(repository.findAllByOrderByDeadlineAsc()).thenReturn(sorted);

        assertEquals(sorted, controller.list());
    }

    @Test
    void getReturns200WhenApplicationExists() {
        JobApplication app = sample("Standard Bank");
        when(repository.findById(1L)).thenReturn(Optional.of(app));

        ResponseEntity<JobApplication> response = controller.get(1L);

        assertEquals(200, response.getStatusCode().value());
        assertSame(app, response.getBody());
    }

    @Test
    void getReturns404WhenApplicationMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(404, controller.get(99L).getStatusCode().value());
    }

    @Test
    void createSavesAndReturns201() {
        JobApplication app = sample("Capitec");
        when(repository.save(app)).thenReturn(app);

        ResponseEntity<JobApplication> response = controller.create(app);

        assertEquals(201, response.getStatusCode().value());
        verify(repository).save(app);
    }

    @Test
    void updateCopiesNewValuesOntoExistingApplication() {
        JobApplication existing = sample("Discovery");
        JobApplication changes = sample("Discovery");
        changes.setStatus(JobApplication.Status.INTERVIEW);
        changes.setNotes("Interview on 10 Feb");
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        ResponseEntity<JobApplication> response = controller.update(5L, changes);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(JobApplication.Status.INTERVIEW, existing.getStatus());
        assertEquals("Interview on 10 Feb", existing.getNotes());
    }

    @Test
    void updateReturns404AndSavesNothingWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertEquals(404, controller.update(42L, sample("Investec")).getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void deleteReturns204WhenApplicationExists() {
        when(repository.existsById(3L)).thenReturn(true);

        assertEquals(204, controller.delete(3L).getStatusCode().value());
        verify(repository).deleteById(3L);
    }

    @Test
    void deleteReturns404AndDeletesNothingWhenMissing() {
        when(repository.existsById(7L)).thenReturn(false);

        assertEquals(404, controller.delete(7L).getStatusCode().value());
        verify(repository, never()).deleteById(any());
    }
}
