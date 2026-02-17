package com.ticketsystem.service.impl;

import com.ticketsystem.dto.request.CreateTicketRequest;
import com.ticketsystem.dto.request.UpdateTicketStatusRequest;
import com.ticketsystem.dto.response.TicketResponse;
import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.User;
import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.Role;
import com.ticketsystem.enums.TicketStatus;
import com.ticketsystem.exception.BusinessException;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.service.EmailService;
import com.ticketsystem.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The "Brain" of the application — all business logic lives here.
 * Controllers are thin and just delegate to this service.
 *
 * Key patterns used:
 *  - @Transactional: wraps DB operations in a transaction so either
 *    everything succeeds or everything rolls back on exception.
 *  - Entity → DTO mapping: converts entities before returning to controllers.
 *  - Business rule enforcement: validates status transitions, ownership, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    @Override
    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request, UserDetails currentUser) {
        User user = loadUser(currentUser.getUsername());

        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .department(request.getDepartment())
                .status(TicketStatus.OPEN)
                .createdBy(user)
                .build();

        Ticket saved = ticketRepository.save(ticket);
        log.info("Ticket #{} created by {} with priority {}", saved.getId(), user.getEmail(), saved.getPriority());

        // Non-blocking async emails — these return immediately
        emailService.sendTicketCreatedEmail(saved);

        // Business rule: CRITICAL tickets trigger admin alerts
        if (Priority.CRITICAL.equals(saved.getPriority())) {
            log.warn("CRITICAL ticket #{} submitted — alerting admins", saved.getId());
            userRepository.findByRole(Role.ADMIN)
                    .forEach(admin -> emailService.sendCriticalTicketAlert(saved, admin.getEmail()));
        }

        return toResponse(saved);
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id, UserDetails currentUser) {
        Ticket ticket = findTicket(id);
        User user = loadUser(currentUser.getUsername());

        // Regular users can only see their own tickets
        if (user.getRole() == Role.USER && !ticket.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You can only view your own tickets");
        }

        return toResponse(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketResponse> getMyTickets(UserDetails currentUser, Pageable pageable) {
        User user = loadUser(currentUser.getUsername());
        return ticketRepository.findByCreatedBy(user, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(TicketStatus status, Priority priority,
                                              Department department, Pageable pageable) {
        // Delegates to the @Query in the repository — null params are ignored in WHERE clause
        return ticketRepository.findWithFilters(status, priority, department, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> getUnassignedTickets() {
        return ticketRepository.findByAssignedToIsNull()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ----------------------------------------------------------------
    // ASSIGN
    // ----------------------------------------------------------------

    @Override
    @Transactional
    public TicketResponse assignTicket(Long ticketId, Long technicianId, UserDetails currentUser) {
        Ticket ticket = findTicket(ticketId);

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("User", technicianId));

        // Business rule: can only assign to technicians or admins
        if (technician.getRole() == Role.USER) {
            throw new BusinessException("Cannot assign ticket to a regular user. "
                    + "Only TECHNICIAN or ADMIN roles can be assigned.");
        }

        // Business rule: can only assign OPEN tickets
        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new BusinessException("Only OPEN tickets can be assigned. "
                    + "Current status: " + ticket.getStatus());
        }

        ticket.setAssignedTo(technician);
        ticket.setStatus(TicketStatus.IN_PROGRESS);

        Ticket saved = ticketRepository.save(ticket);
        log.info("Ticket #{} assigned to {}", ticketId, technician.getEmail());

        emailService.sendTicketAssignedEmail(saved, technician);

        return toResponse(saved);
    }

    // ----------------------------------------------------------------
    // STATUS UPDATE
    // ----------------------------------------------------------------

    @Override
    @Transactional
    public TicketResponse updateTicketStatus(Long ticketId, UpdateTicketStatusRequest request,
                                             UserDetails currentUser) {
        Ticket ticket = findTicket(ticketId);
        User user = loadUser(currentUser.getUsername());
        TicketStatus newStatus = request.getStatus();

        // Business rule: validate the transition using the Enum's own logic
        if (!ticket.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessException(
                    String.format("Invalid status transition: %s → %s. "
                            + "Check TicketStatus enum for valid transitions.",
                            ticket.getStatus(), newStatus));
        }

        // Business rule: only ADMINs can close tickets
        if (newStatus == TicketStatus.CLOSED && user.getRole() != Role.ADMIN) {
            throw new BusinessException("Only ADMIN users can close tickets.");
        }

        // Business rule: technicians can only update tickets assigned to them
        if (user.getRole() == Role.TECHNICIAN &&
                (ticket.getAssignedTo() == null || !ticket.getAssignedTo().getId().equals(user.getId()))) {
            throw new BusinessException("Technicians can only update tickets assigned to them.");
        }

        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(newStatus);

        if (request.getResolutionNotes() != null) {
            ticket.setResolutionNotes(request.getResolutionNotes());
        }

        // Record resolution timestamp
        if (newStatus == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
        }

        Ticket saved = ticketRepository.save(ticket);
        log.info("Ticket #{} status: {} → {}", ticketId, previousStatus, newStatus);

        // Email submitter when resolved
        if (newStatus == TicketStatus.RESOLVED) {
            emailService.sendTicketResolvedEmail(saved);
        }

        return toResponse(saved);
    }

    // ----------------------------------------------------------------
    // DELETE (Admin only)
    // ----------------------------------------------------------------

    @Override
    @Transactional
    public void deleteTicket(Long ticketId) {
        Ticket ticket = findTicket(ticketId);
        ticketRepository.delete(ticket);
        log.info("Ticket #{} deleted", ticketId);
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    private Ticket findTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", id));
    }

    private User loadUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    /**
     * Maps a Ticket entity to a TicketResponse DTO.
     * Never return entities from controllers — always map to DTOs.
     */
    private TicketResponse toResponse(Ticket ticket) {
        TicketResponse response = TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .department(ticket.getDepartment())
                .resolutionNotes(ticket.getResolutionNotes())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .build();

        if (ticket.getCreatedBy() != null) {
            response.setCreatedById(ticket.getCreatedBy().getId());
            response.setCreatedByName(ticket.getCreatedBy().getName());
            response.setCreatedByEmail(ticket.getCreatedBy().getEmail());
        }

        if (ticket.getAssignedTo() != null) {
            response.setAssignedToId(ticket.getAssignedTo().getId());
            response.setAssignedToName(ticket.getAssignedTo().getName());
        }

        return response;
    }
}
