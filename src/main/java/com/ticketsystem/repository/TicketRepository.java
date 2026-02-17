package com.ticketsystem.repository;

import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.User;
import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * The "Librarian" layer.
 *
 * Spring Data JPA generates efficient SQL from each method name at startup.
 * Derived queries (findByX) are zero-boilerplate.
 * Complex queries use @Query with JPQL (object-oriented SQL).
 *
 * Pagination is built-in: pass a Pageable to any method and you get
 * a Page<T> back with total count, page info, and the content slice.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // --- Core filters (used by the /tickets search endpoint) ---

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByPriority(Priority priority);

    List<Ticket> findByDepartment(Department department);

    // The "enterprise" query Gemini mentioned — combine priority + status
    List<Ticket> findByPriorityAndStatus(Priority priority, TicketStatus status);

    // --- User-scoped queries ---

    // Regular user: "show me my tickets"
    Page<Ticket> findByCreatedBy(User user, Pageable pageable);

    // Technician: "show me what I'm assigned to"
    Page<Ticket> findByAssignedTo(User technician, Pageable pageable);

    // Unassigned tickets — technicians claim from this pool
    List<Ticket> findByAssignedToIsNull();

    // --- Complex/multi-filter query ---

    /**
     * Flexible search combining status, priority, and department.
     * All three params are optional — null values are ignored in the WHERE clause.
     *
     * This is JPQL (Java Persistence Query Language):
     *   - Works with entity class names and field names, not table/column names
     *   - Portable across databases (H2, PostgreSQL, MySQL)
     */
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:department IS NULL OR t.department = :department)")
    Page<Ticket> findWithFilters(
            @Param("status") TicketStatus status,
            @Param("priority") Priority priority,
            @Param("department") Department department,
            Pageable pageable
    );

    // --- Analytics queries (useful for an admin dashboard) ---

    long countByStatus(TicketStatus status);

    long countByPriority(Priority priority);

    long countByCreatedBy(User user);

    // Dashboard stat: how many CRITICAL tickets are still open?
    long countByPriorityAndStatus(Priority priority, TicketStatus status);
}
