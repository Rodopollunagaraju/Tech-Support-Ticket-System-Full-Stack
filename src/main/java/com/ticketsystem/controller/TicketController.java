package com.ticketsystem.controller;

import com.ticketsystem.dto.request.CreateTicketRequest;
import com.ticketsystem.dto.request.UpdateTicketStatusRequest;
import com.ticketsystem.dto.response.ApiResponse;
import com.ticketsystem.dto.response.TicketResponse;
import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.TicketStatus;
import com.ticketsystem.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * The "Front Desk" — receives HTTP requests, validates, delegates to TicketService.
 * Controllers should contain NO business logic. If you find yourself writing an if-else
 * here, it probably belongs in the Service.
 *
 * @AuthenticationPrincipal UserDetails currentUser → Spring injects the authenticated
 * user from the SecurityContext automatically. No need to parse the JWT in the controller.
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Create, view, assign, and manage support tickets")
public class TicketController {

    private final TicketService ticketService;

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    @PostMapping
    @Operation(summary = "Submit a new ticket",
               description = "Any authenticated user can submit a ticket. "
                           + "CRITICAL priority triggers email alerts to admins.")
    public ResponseEntity<ApiResponse<TicketResponse>> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {

        TicketResponse ticket = ticketService.createTicket(request, currentUser);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ticket created successfully", ticket));
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    @GetMapping("/my")
    @Operation(summary = "Get my tickets",
               description = "Returns a paginated list of tickets submitted by the current user.")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getMyTickets(
            @AuthenticationPrincipal UserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TicketResponse> tickets = ticketService.getMyTickets(currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Get all tickets with optional filters",
               description = "Admins and Technicians only. Supports filtering by status, priority, and department. "
                           + "All filters are optional — combine them freely.")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getAllTickets(
            @Parameter(description = "Filter by status") @RequestParam(required = false) TicketStatus status,
            @Parameter(description = "Filter by priority") @RequestParam(required = false) Priority priority,
            @Parameter(description = "Filter by department") @RequestParam(required = false) Department department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<TicketResponse> tickets = ticketService.getAllTickets(status, priority, department, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @GetMapping("/unassigned")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Get unassigned tickets",
               description = "Returns all OPEN tickets with no assigned technician. "
                           + "Technicians can use this to self-assign work.")
    public ResponseEntity<ApiResponse<List<TicketResponse>>> getUnassignedTickets() {
        return ResponseEntity.ok(ApiResponse.success(ticketService.getUnassignedTickets()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single ticket by ID",
               description = "Regular users can only view their own tickets. "
                           + "Admins and Technicians can view any ticket.")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {

        TicketResponse ticket = ticketService.getTicketById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(ticket));
    }

    // ----------------------------------------------------------------
    // ASSIGN
    // ----------------------------------------------------------------

    @PutMapping("/{ticketId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Assign ticket to a technician",
               description = "Sets the assignedTo field and transitions status to IN_PROGRESS. "
                           + "Sends notification email to the technician.")
    public ResponseEntity<ApiResponse<TicketResponse>> assignTicket(
            @PathVariable Long ticketId,
            @RequestParam Long technicianId,
            @AuthenticationPrincipal UserDetails currentUser) {

        TicketResponse ticket = ticketService.assignTicket(ticketId, technicianId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket assigned successfully", ticket));
    }

    // ----------------------------------------------------------------
    // STATUS UPDATE
    // ----------------------------------------------------------------

    @PutMapping("/{ticketId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Update ticket status",
               description = "Enforces valid workflow transitions: OPEN→IN_PROGRESS→RESOLVED→CLOSED. "
                           + "Only ADMINs can CLOSE tickets. Sends resolution email when RESOLVED.")
    public ResponseEntity<ApiResponse<TicketResponse>> updateStatus(
            @PathVariable Long ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {

        TicketResponse ticket = ticketService.updateTicketStatus(ticketId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket status updated", ticket));
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a ticket (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.ok(ApiResponse.success("Ticket deleted successfully", null));
    }
}
