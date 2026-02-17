package com.ticketsystem.service;

import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Handles all email notifications.
 *
 * @Async on each method means the email is sent in a background thread.
 * The HTTP response returns to the client immediately — they don't wait
 * for the SMTP handshake to complete. Requires @EnableAsync on the main class.
 *
 * In production, consider replacing JavaMailSender with SendGrid, AWS SES,
 * or Mailgun for better deliverability and tracking.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    // ----------------------------------------------------------------
    // Ticket lifecycle emails
    // ----------------------------------------------------------------

    /**
     * Sent to the submitter when their ticket is created.
     */
    @Async
    public void sendTicketCreatedEmail(Ticket ticket) {
        String subject = "[Ticket #" + ticket.getId() + "] Created: " + ticket.getTitle();
        String body = String.format("""
                Hello %s,

                Your support ticket has been submitted successfully.

                  Ticket ID : #%d
                  Title     : %s
                  Priority  : %s
                  Department: %s
                  Status    : %s

                Our team will review your ticket and get back to you shortly.
                You can track your ticket status by logging into the support portal.

                Thank you,
                IT Support Team
                """,
                ticket.getCreatedBy().getName(),
                ticket.getId(),
                ticket.getTitle(),
                ticket.getPriority(),
                ticket.getDepartment(),
                ticket.getStatus()
        );
        sendEmail(ticket.getCreatedBy().getEmail(), subject, body);
    }

    /**
     * Sent to the technician when they are assigned a ticket.
     */
    @Async
    public void sendTicketAssignedEmail(Ticket ticket, User technician) {
        String subject = "[Ticket #" + ticket.getId() + "] Assigned to you: " + ticket.getTitle();
        String body = String.format("""
                Hello %s,

                A ticket has been assigned to you.

                  Ticket ID : #%d
                  Title     : %s
                  Priority  : %s
                  Department: %s
                  Submitted by: %s (%s)

                Please log in to the support portal to begin working on this ticket.

                IT Support System
                """,
                technician.getName(),
                ticket.getId(),
                ticket.getTitle(),
                ticket.getPriority(),
                ticket.getDepartment(),
                ticket.getCreatedBy().getName(),
                ticket.getCreatedBy().getEmail()
        );
        sendEmail(technician.getEmail(), subject, body);
    }

    /**
     * Sent to the submitter when their ticket is resolved.
     */
    @Async
    public void sendTicketResolvedEmail(Ticket ticket) {
        String subject = "[Ticket #" + ticket.getId() + "] Resolved: " + ticket.getTitle();
        String body = String.format("""
                Hello %s,

                Your support ticket has been resolved.

                  Ticket ID      : #%d
                  Title          : %s
                  Resolution Notes: %s

                If your issue persists, please reply to this email or submit a new ticket.

                Thank you for your patience,
                IT Support Team
                """,
                ticket.getCreatedBy().getName(),
                ticket.getId(),
                ticket.getTitle(),
                ticket.getResolutionNotes() != null ? ticket.getResolutionNotes() : "No notes provided"
        );
        sendEmail(ticket.getCreatedBy().getEmail(), subject, body);
    }

    /**
     * Sent to all admins when a CRITICAL ticket is submitted.
     * This is the "alert" business logic Gemini mentioned.
     */
    @Async
    public void sendCriticalTicketAlert(Ticket ticket, String adminEmail) {
        String subject = "🚨 CRITICAL TICKET #" + ticket.getId() + ": " + ticket.getTitle();
        String body = String.format("""
                CRITICAL PRIORITY ALERT

                A critical ticket has been submitted and requires immediate attention.

                  Ticket ID   : #%d
                  Title       : %s
                  Description : %s
                  Submitted by: %s (%s)
                  Department  : %s

                Please log in to the admin portal to assign and handle this ticket immediately.

                IT Support System — Automated Alert
                """,
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCreatedBy().getName(),
                ticket.getCreatedBy().getEmail(),
                ticket.getDepartment()
        );
        sendEmail(adminEmail, subject, body);
    }

    // ----------------------------------------------------------------
    // Internal helper
    // ----------------------------------------------------------------

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {} — subject: {}", to, subject);
        } catch (Exception e) {
            // Log but don't rethrow — email failure should never break the main flow
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
