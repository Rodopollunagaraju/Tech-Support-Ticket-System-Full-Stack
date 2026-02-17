package com.ticketsystem.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Wraps every API response in a consistent envelope:
 * {
 *   "success": true,
 *   "message": "Ticket created successfully",
 *   "data": { ...ticket... },
 *   "timestamp": "2024-01-15T10:30:00"
 * }
 *
 * This is a hallmark of professional API design — clients can always
 * rely on the same structure regardless of the endpoint.
 *
 * @JsonInclude(NON_NULL) → fields with null values are omitted from JSON.
 * So error responses don't show "data: null" and success responses
 * don't show "errors: null".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private String error;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    // Factory methods for cleaner call sites

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(message)
                .build();
    }
}
