package com.mutshidzi.apptrack.tracker;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mutshidzi.apptrack.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One bursary, internship or graduate programme the user has applied (or plans to apply) for.
 * Each instance is saved as one row in the "job_applications" table.
 */
@Entity
@Table(name = "job_applications")
public class JobApplication {

    /** What kind of opportunity this is. */
    public enum Type {
        BURSARY,
        INTERNSHIP,
        GRADUATE_PROGRAMME,
        VACATION_WORK
    }

    /** Where the application is in the process, from first to last step. */
    public enum Status {
        NOT_APPLIED,
        APPLIED,
        ASSESSMENT,
        INTERVIEW,
        OFFER,
        REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Company is required")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String company;

    @NotBlank(message = "Programme name is required")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String programme;

    @NotNull(message = "Type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Type type;

    @Size(max = 500)
    @Column(length = 500)
    private String link;

    @NotNull(message = "Deadline is required")
    @Column(nullable = false)
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.NOT_APPLIED;

    @Size(max = 2000)
    @Column(length = 2000)
    private String notes;

    /** The user this application belongs to. Never sent to the browser. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /** Runs automatically just before a new row is saved. */
    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) {
            status = Status.NOT_APPLIED;
        }
    }

    /** Runs automatically just before an existing row is updated. */
    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ----- Getters and setters -----

    public Long getId() { return id; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getProgramme() { return programme; }
    public void setProgramme(String programme) { this.programme = programme; }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
