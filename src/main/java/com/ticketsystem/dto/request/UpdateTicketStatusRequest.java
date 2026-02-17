package com.ticketsystem.dto.request;

import com.ticketsystem.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateTicketStatusRequest {

    @NotNull(message = "Status is required")
    private TicketStatus status;

    // Optional notes the technician can add when resolving
    private String resolutionNotes;
}
