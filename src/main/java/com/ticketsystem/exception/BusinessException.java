package com.ticketsystem.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown for business rule violations, e.g.:
 *  - Invalid ticket status transition (OPEN → CLOSED is not allowed)
 *  - Email already registered
 *  - Technician trying to close a ticket (admin-only)
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
