package com.mutshidzi.apptrack.tracker;

import com.mutshidzi.apptrack.user.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
