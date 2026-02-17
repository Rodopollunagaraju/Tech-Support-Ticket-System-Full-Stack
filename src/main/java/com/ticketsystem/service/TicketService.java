package com.ticketsystem.service;

import com.ticketsystem.dto.request.CreateTicketRequest;
import com.ticketsystem.dto.request.UpdateTicketStatusRequest;
import com.ticketsystem.dto.response.TicketResponse;
import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface TicketService {

    TicketResponse createTicket(CreateTicketRequest request, UserDetails currentUser);

    TicketResponse getTicketById(Long id, UserDetails currentUser);

    Page<TicketResponse> getMyTickets(UserDetails currentUser, Pageable pageable);

    Page<TicketResponse> getAllTickets(TicketStatus status, Priority priority,
                                       Department department, Pageable pageable);

    List<TicketResponse> getUnassignedTickets();

    TicketResponse assignTicket(Long ticketId, Long technicianId, UserDetails currentUser);

    TicketResponse updateTicketStatus(Long ticketId, UpdateTicketStatusRequest request,
                                       UserDetails currentUser);

    void deleteTicket(Long ticketId);
}
