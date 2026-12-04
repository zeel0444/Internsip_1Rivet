package com.onerivet.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Customer entity whose primary key is intentionally the same UUID used by the
 * auth-service (propagated via the UserRegisteredEvent).  This lets every
 * downstream service resolve a customer purely from the JWT subject claim
 * without an extra lookup table.
 *
 * Because the ID is assigned manually (not auto-generated) we implement
 * {@link Persistable} so Spring Data JPA calls persist() instead of merge()
 * for brand-new instances - regardless of the ID field already being set.
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer implements Persistable<UUID> {

    /** Same UUID as the auth-service user - sourced from the JWT 'sub' claim. */
    @Id
    private UUID id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Transient flag that distinguishes freshly-built instances (isNew=true)
     * from entities loaded from the database (@PostLoad sets it to false).
     * Spring Data JPA reads this via isNew() to decide persist vs merge.
     */
    @Transient
    @Builder.Default
    private boolean isNew = true;

    /** Called by Spring Data JPA - true  => persist(), false => merge(). */
    @Override
    public boolean isNew() {
        return isNew;
    }

    /** Flip the flag whenever Hibernate loads this entity from the DB. */
    @PostLoad
    void markNotNew() {
        this.isNew = false;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
