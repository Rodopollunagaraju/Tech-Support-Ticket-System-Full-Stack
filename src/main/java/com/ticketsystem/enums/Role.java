package com.ticketsystem.enums;

public enum Role {
    USER,           // Regular employee — can submit tickets, view their own
    TECHNICIAN,     // IT staff — can claim and resolve tickets
    ADMIN           // Full access — manage users, view all, close tickets
}
