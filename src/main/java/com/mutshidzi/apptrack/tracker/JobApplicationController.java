package com.mutshidzi.apptrack.tracker;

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

import java.util.List;

/**
 * The web API for applications. Every address starts with /api/applications.
 *
 *   GET    /api/applications        list all (soonest deadline first)
 *   GET    /api/applications/{id}   get one
 *   POST   /api/applications        add one
 *   PUT    /api/applications/{id}   update one
 *   DELETE /api/applications/{id}   delete one
 */
@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationRepository repository;

    // Spring passes in the repository automatically (dependency injection).
    public JobApplicationController(JobApplicationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<JobApplication> list() {
        return repository.findAllByOrderByDeadlineAsc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplication> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<JobApplication> create(@Valid @RequestBody JobApplication application) {
        JobApplication saved = repository.save(application);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplication> update(@PathVariable Long id,
                                                 @Valid @RequestBody JobApplication changes) {
        return repository.findById(id)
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
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
