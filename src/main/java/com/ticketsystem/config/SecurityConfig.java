package com.ticketsystem.config;

import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * The heart of our security setup.
 *
 * Key design decisions:
 *  - STATELESS sessions: No server-side session storage. Every request must carry a JWT.
 *  - RBAC at the filter chain level: coarse-grained rules here (who can hit /admin/**)
 *  - @EnableMethodSecurity: fine-grained rules on service methods with @PreAuthorize
 *  - BCrypt: industry-standard password hashing (cost factor 10 = ~100ms per hash)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity          // Enables @PreAuthorize on service/controller methods
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CorsConfigurationSource corsConfigurationSource;
    private final UserRepository userRepository;

    // ----------------------------------------------------------------
    // Endpoint access rules
    // ----------------------------------------------------------------

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for stateless JWT APIs
            .csrf(AbstractHttpConfigurer::disable)

            // Disable CORS for local dev (configure properly for production)
            .cors(cors -> cors.configurationSource(corsConfigurationSource))

            // Access rules — evaluated top-to-bottom, first match wins
            .authorizeHttpRequests(auth -> auth

                // Public: auth endpoints and API docs
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/api-docs/**",
                    "/h2-console/**"
                ).permitAll()

                // Admin only: user management, all ticket operations
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // Technicians + Admins: claim and resolve tickets
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/assign").hasAnyRole("TECHNICIAN", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/status").hasAnyRole("TECHNICIAN", "ADMIN")

                // Any authenticated user can submit and view tickets
                .requestMatchers(HttpMethod.POST, "/api/tickets").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/tickets/**").authenticated()

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            // STATELESS: Spring will NOT create HttpSession (no cookies, no session)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Wire up our JWT filter BEFORE Spring's default username/password filter
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

            // Allow H2 console frames (dev only — remove in production)
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    // ----------------------------------------------------------------
    // Authentication components
    // ----------------------------------------------------------------

    /**
     * Loads the user from DB by email. Used by DaoAuthenticationProvider
     * during login and by JwtAuthFilter on every request.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email));
    }

    /**
     * DaoAuthenticationProvider wires together:
     *  - UserDetailsService (loads the User)
     *  - PasswordEncoder (verifies the password)
     * Spring calls this during /api/auth/login to authenticate credentials.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * AuthenticationManager is what you call in the AuthService.login() method.
     * Spring uses it to trigger the full authentication flow.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * BCrypt with default cost factor (10).
     * Never store plaintext passwords — always encode before saving to DB.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
