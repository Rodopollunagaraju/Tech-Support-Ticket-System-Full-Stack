package com.ticketsystem.enums;

import java.util.Set;
import java.util.Map;

/**
 * Defines the lifecycle of a support ticket.
 *
 * Valid transitions:
 *   OPEN → IN_PROGRESS (technician claims ticket)
 *   IN_PROGRESS → RESOLVED (technician marks done)
 *   RESOLVED → CLOSED (admin closes ticket)
 *   RESOLVED → IN_PROGRESS (reopened if problem persists)
 */
public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED_TRANSITIONS = Map.of(
        OPEN,        Set.of(IN_PROGRESS),
        IN_PROGRESS, Set.of(RESOLVED),
        RESOLVED,    Set.of(CLOSED, IN_PROGRESS),
        CLOSED,      Set.of()  // Terminal state — no further transitions
    );

    /**
     * Returns true if transitioning from this status to `next` is valid.
     */
    public boolean canTransitionTo(TicketStatus next) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, Set.of()).contains(next);
    }
}
