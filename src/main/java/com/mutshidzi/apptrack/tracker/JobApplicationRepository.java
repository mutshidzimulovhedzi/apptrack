package com.mutshidzi.apptrack.tracker;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Saves and loads JobApplication rows. Spring writes the SQL for us:
 * save(), findById(), findAll(), deleteById() all come from JpaRepository.
 */
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    /** All applications, soonest deadline first. Spring builds the query from the method name. */
    List<JobApplication> findAllByOrderByDeadlineAsc();
}
