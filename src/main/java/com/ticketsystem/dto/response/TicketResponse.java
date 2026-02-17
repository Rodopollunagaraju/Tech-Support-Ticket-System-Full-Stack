package com.ticketsystem.dto.response;

import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * What the client receives when querying tickets.
 * Notice: we return the User's name/email, NOT the whole User entity.
 * This prevents accidentally leaking the hashed password or other sensitive fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {
    private Long id;
    private String title;
    private String description;
    private TicketStatus status;
    private Priority priority;
    private Department department;
    private String resolutionNotes;

    // Flattened user info — safe to expose
    private Long createdById;
    private String createdByName;
    private String createdByEmail;

    // Nullable — ticket may not be assigned yet
    private Long assignedToId;
    private String assignedToName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}
