package com.ticketsystem;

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
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.service.EmailService;
import com.ticketsystem.service.impl.TicketServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TicketServiceImpl.
 *
 * Key testing concepts demonstrated:
 *  - @ExtendWith(MockitoExtension.class): enables Mockito without Spring context (fast!)
 *  - @Mock: creates mock objects (no real DB, no real email)
 *  - @InjectMocks: creates the real TicketServiceImpl with mocks injected
 *  - when().thenReturn(): controls what mocks return
 *  - assertThatThrownBy(): tests that exceptions are thrown correctly
 *  - verify(): confirms a method was called (or not called)
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock private TicketRepository ticketRepository;
    @Mock private UserRepository userRepository;
    @Mock private EmailService emailService;

    @InjectMocks
    private TicketServiceImpl ticketService;

    private User testUser;
    private User testAdmin;
    private User testTechnician;
    private Ticket testTicket;
    private UserDetails mockUserDetails;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L).name("Test User").email("user@test.com")
                .role(Role.USER).enabled(true).build();

        testAdmin = User.builder()
                .id(2L).name("Admin User").email("admin@test.com")
                .role(Role.ADMIN).enabled(true).build();

        testTechnician = User.builder()
                .id(3L).name("Tech User").email("tech@test.com")
                .role(Role.TECHNICIAN).enabled(true).build();

        testTicket = Ticket.builder()
                .id(1L).title("Test Ticket").description("Test description")
                .priority(Priority.MEDIUM).department(Department.IT)
                .status(TicketStatus.OPEN).createdBy(testUser).build();

        // Mock the UserDetails that Spring Security injects via @AuthenticationPrincipal
        mockUserDetails = mock(UserDetails.class);
        when(mockUserDetails.getUsername()).thenReturn("user@test.com");
    }

    // ----------------------------------------------------------------
    // CREATE TICKET TESTS
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should create a ticket successfully and send confirmation email")
    void createTicket_success() {
        CreateTicketRequest request = new CreateTicketRequest();
        request.setTitle("My Ticket");
        request.setDescription("Description");
        request.setPriority(Priority.MEDIUM);
        request.setDepartment(Department.IT);

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(testTicket);

        TicketResponse response = ticketService.createTicket(request, mockUserDetails);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);

        // Verify email was sent (not the actual email, just that the method was called)
        verify(emailService).sendTicketCreatedEmail(any(Ticket.class));
    }

    @Test
    @DisplayName("Should alert admins when a CRITICAL ticket is created")
    void createTicket_critical_alertsAdmins() {
        CreateTicketRequest request = new CreateTicketRequest();
        request.setTitle("CRITICAL Issue");
        request.setDescription("Everything is down");
        request.setPriority(Priority.CRITICAL);
        request.setDepartment(Department.IT);

        Ticket criticalTicket = Ticket.builder()
                .id(2L).title("CRITICAL Issue").priority(Priority.CRITICAL)
                .status(TicketStatus.OPEN).createdBy(testUser).build();

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(criticalTicket);
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(java.util.List.of(testAdmin));

        ticketService.createTicket(request, mockUserDetails);

        // CRITICAL tickets must alert admins
        verify(emailService).sendCriticalTicketAlert(any(Ticket.class), eq("admin@test.com"));
    }

    // ----------------------------------------------------------------
    // STATUS TRANSITION TESTS
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should reject invalid status transition OPEN → CLOSED")
    void updateStatus_invalidTransition_throwsException() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));

        UserDetails adminDetails = mock(UserDetails.class);
        when(adminDetails.getUsername()).thenReturn("admin@test.com");
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(testAdmin));

        UpdateTicketStatusRequest request = new UpdateTicketStatusRequest();
        request.setStatus(TicketStatus.CLOSED);  // Invalid: OPEN → CLOSED not allowed

        // This should throw because OPEN cannot transition directly to CLOSED
        assertThatThrownBy(() -> ticketService.updateTicketStatus(1L, request, adminDetails))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    @DisplayName("Should allow valid transition OPEN → IN_PROGRESS")
    void updateStatus_validTransition_succeeds() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));

        UserDetails techDetails = mock(UserDetails.class);
        when(techDetails.getUsername()).thenReturn("tech@test.com");
        when(userRepository.findByEmail("tech@test.com")).thenReturn(Optional.of(testTechnician));

        // Assign the ticket to the technician first
        testTicket.setAssignedTo(testTechnician);

        Ticket inProgress = Ticket.builder()
                .id(1L).status(TicketStatus.IN_PROGRESS).createdBy(testUser)
                .assignedTo(testTechnician).build();
        when(ticketRepository.save(any(Ticket.class))).thenReturn(inProgress);

        UpdateTicketStatusRequest request = new UpdateTicketStatusRequest();
        request.setStatus(TicketStatus.IN_PROGRESS);  // Valid: OPEN → IN_PROGRESS

        TicketResponse response = ticketService.updateTicketStatus(1L, request, techDetails);
        assertThat(response.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Should prevent regular users from closing tickets")
    void updateStatus_userTryingToClose_throwsException() {
        Ticket resolvedTicket = Ticket.builder()
                .id(1L).status(TicketStatus.RESOLVED).createdBy(testUser).build();

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(resolvedTicket));
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));

        UpdateTicketStatusRequest request = new UpdateTicketStatusRequest();
        request.setStatus(TicketStatus.CLOSED);

        assertThatThrownBy(() -> ticketService.updateTicketStatus(1L, request, mockUserDetails))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only ADMIN users can close tickets");
    }

    // ----------------------------------------------------------------
    // ASSIGNMENT TESTS
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should prevent assigning tickets to regular users")
    void assignTicket_toRegularUser_throwsException() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(testTicket));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));  // testUser is a USER role

        UserDetails adminDetails = mock(UserDetails.class);
        when(adminDetails.getUsername()).thenReturn("admin@test.com");
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(testAdmin));

        assertThatThrownBy(() -> ticketService.assignTicket(1L, 1L, adminDetails))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Cannot assign ticket to a regular user");
    }
}
