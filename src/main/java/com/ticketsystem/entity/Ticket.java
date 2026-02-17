package com.ticketsystem.entity;

import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Core domain entity.
 *
 * Relationships:
 *  - createdBy  → Many tickets belong to one User (the submitter)
 *  - assignedTo → Many tickets can be assigned to one Technician (nullable)
 *
 * Auditing:
 *  @CreatedDate and @LastModifiedDate are automatically populated by
 *  Spring Data JPA when @EnableJpaAuditing is on the main class.
 *  You never manually set these fields.
 */
@Entity
@Table(name = "tickets")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TicketStatus status = TicketStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Department department;

    // ----------------------------------------------------------------
    // Relationships
    // ----------------------------------------------------------------

    /**
     * The employee who submitted this ticket.
     * LAZY loading = JPA only fetches the User when you actually access it,
     * preventing unnecessary DB queries on every ticket fetch.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    /**
     * The technician currently assigned to this ticket.
     * Nullable — a new ticket starts unassigned.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    // ----------------------------------------------------------------
    // Audit fields — automatically managed by Spring Data JPA
    // ----------------------------------------------------------------

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Optional: timestamp when the ticket moved to RESOLVED status.
     * Useful for SLA reporting (how long did it take to resolve?).
     */
    private LocalDateTime resolvedAt;

    // ----------------------------------------------------------------
    // Additional context
    // ----------------------------------------------------------------

    /**
     * Notes added by the technician as they work on the ticket.
     * In a real system this would be a separate TicketComment entity,
     * but a single field works well for a portfolio project.
     */
    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;
}
