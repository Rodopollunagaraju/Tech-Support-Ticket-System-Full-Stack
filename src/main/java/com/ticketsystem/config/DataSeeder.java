package com.ticketsystem.config;

import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.User;
import com.ticketsystem.enums.Department;
import com.ticketsystem.enums.Priority;
import com.ticketsystem.enums.Role;
import com.ticketsystem.enums.TicketStatus;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds the H2 database with test data when the application starts.
 * This makes it easy to test the API immediately after running the app
 * without needing to register users manually.
 *
 * Test credentials:
 *   admin@company.com     / password123  (ADMIN)
 *   tech@company.com      / password123  (TECHNICIAN)
 *   employee@company.com  / password123  (USER)
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Database already seeded — skipping");
                return;
            }

            log.info("Seeding test data...");

            // Create users
            User admin = userRepository.save(User.builder()
                    .name("Alice Admin")
                    .email("admin@company.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(Role.ADMIN)
                    .build());

            User technician = userRepository.save(User.builder()
                    .name("Bob Technician")
                    .email("tech@company.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(Role.TECHNICIAN)
                    .build());

            User employee = userRepository.save(User.builder()
                    .name("Carol Employee")
                    .email("employee@company.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(Role.USER)
                    .build());

            // Create sample tickets
            ticketRepository.save(Ticket.builder()
                    .title("Cannot connect to VPN")
                    .description("Getting 'Connection Refused' error when trying to connect to company VPN from home.")
                    .priority(Priority.HIGH)
                    .department(Department.IT)
                    .status(TicketStatus.OPEN)
                    .createdBy(employee)
                    .build());

            ticketRepository.save(Ticket.builder()
                    .title("Printer on 3rd floor not working")
                    .description("The HP LaserJet on the 3rd floor is showing 'Paper Jam' but there is no paper jammed.")
                    .priority(Priority.LOW)
                    .department(Department.FACILITIES)
                    .status(TicketStatus.IN_PROGRESS)
                    .createdBy(employee)
                    .assignedTo(technician)
                    .build());

            ticketRepository.save(Ticket.builder()
                    .title("CRITICAL: Main database server unresponsive")
                    .description("All applications using the prod DB are timing out. Server appears down.")
                    .priority(Priority.CRITICAL)
                    .department(Department.IT)
                    .status(TicketStatus.IN_PROGRESS)
                    .createdBy(admin)
                    .assignedTo(technician)
                    .build());

            ticketRepository.save(Ticket.builder()
                    .title("Request access to Finance SharePoint")
                    .description("Need read access to the Q4 2024 reports folder for audit purposes.")
                    .priority(Priority.MEDIUM)
                    .department(Department.FINANCE)
                    .status(TicketStatus.OPEN)
                    .createdBy(employee)
                    .build());

            ticketRepository.save(Ticket.builder()
                    .title("Laptop running slow after Windows update")
                    .description("Since the Windows 11 update yesterday, my laptop takes 10+ minutes to boot.")
                    .priority(Priority.MEDIUM)
                    .department(Department.IT)
                    .status(TicketStatus.RESOLVED)
                    .createdBy(employee)
                    .assignedTo(technician)
                    .resolutionNotes("Rolled back the KB5034765 update. Laptop now boots normally.")
                    .build());

            log.info("✅ Seeded 3 users and 5 tickets");
            log.info("Test accounts:");
            log.info("  ADMIN:      admin@company.com / password123");
            log.info("  TECHNICIAN: tech@company.com / password123");
            log.info("  USER:       employee@company.com / password123");
        };
    }
}
