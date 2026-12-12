package com.mutshidzi.apptrack.tracker;

import com.mutshidzi.apptrack.user.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Saves and loads JobApplication rows. Spring writes the SQL from the method names.
 * Every lookup is filtered by owner, so a user can only ever reach their own applications.
 */
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    /** One user's applications, soonest deadline first. */
    List<JobApplication> findAllByOwnerOrderByDeadlineAsc(AppUser owner);

    /** One application, but only if it belongs to this user. */
    Optional<JobApplication> findByIdAndOwner(Long id, AppUser owner);

    /** For the daily reminder job: everyone's applications with one of these statuses and deadlines. */
    List<JobApplication> findAllByStatusAndDeadlineIn(JobApplication.Status status, Collection<LocalDate> deadlines);

    /** One user's applications with this status and a deadline in the given range, soonest first. */
    List<JobApplication> findAllByOwnerAndStatusAndDeadlineBetweenOrderByDeadlineAsc(
            AppUser owner, JobApplication.Status status, LocalDate from, LocalDate to);
}
