package com.mutshidzi.apptrack.tracker;

import com.mutshidzi.apptrack.user.AppUser;
import com.mutshidzi.apptrack.user.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

/**
 * The web API for applications. Every address starts with /api/applications,
 * needs a logged-in user (see SecurityConfig), and only touches that user's own applications.
 *
 *   GET    /api/applications        list mine (soonest deadline first)
 *   GET    /api/applications/{id}   get one of mine
 *   POST   /api/applications        add one
 *   PUT    /api/applications/{id}   update one of mine
 *   DELETE /api/applications/{id}   delete one of mine
 */
@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationRepository repository;
    private final AppUserRepository users;

    public JobApplicationController(JobApplicationRepository repository, AppUserRepository users) {
        this.repository = repository;
        this.users = users;
    }

    /** Spring passes in the logged-in user as a Principal; its name is their email. */
    private AppUser currentUser(Principal principal) {
        return users.findByEmailIgnoreCase(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @GetMapping
    public List<JobApplication> list(Principal principal) {
        return repository.findAllByOwnerOrderByDeadlineAsc(currentUser(principal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplication> get(@PathVariable Long id, Principal principal) {
        return repository.findByIdAndOwner(id, currentUser(principal))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<JobApplication> create(@Valid @RequestBody JobApplication application,
                                                 Principal principal) {
        application.setOwner(currentUser(principal));
        JobApplication saved = repository.save(application);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplication> update(@PathVariable Long id,
                                                 @Valid @RequestBody JobApplication changes,
                                                 Principal principal) {
        return repository.findByIdAndOwner(id, currentUser(principal))
                .map(existing -> {
                    existing.setCompany(changes.getCompany());
                    existing.setProgramme(changes.getProgramme());
                    existing.setType(changes.getType());
                    existing.setLink(changes.getLink());
                    existing.setDeadline(changes.getDeadline());
                    existing.setStatus(changes.getStatus());
                    existing.setNotes(changes.getNotes());
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        return repository.findByIdAndOwner(id, currentUser(principal))
                .map(existing -> {
                    repository.delete(existing);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
