package com.ashkan.smartclinic.common;

import com.ashkan.smartclinic.auth.AppUserRepository;
import com.ashkan.smartclinic.auth.JwtAuthenticationFilter;
import com.ashkan.smartclinic.auth.UserRole;
import com.ashkan.smartclinic.security.RateLimitFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean UserDetailsService userDetailsService(AppUserRepository users) {
        return username -> users.findByUsername(username)
            .map(user -> User.withUsername(user.getUsername()).password(user.getPassword())
                .roles(user.getRole().name()).disabled(!user.isEnabled()).build())
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean DaoAuthenticationProvider authenticationProvider(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:5173}") String allowedOrigins) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
            .map(String::trim).filter(origin -> !origin.isBlank()).toList());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Content-Disposition"));
        configuration.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter,
                                                   DaoAuthenticationProvider provider,
                                                   CorsConfigurationSource corsConfigurationSource,
                                                   RateLimitFilter rateLimitFilter) throws Exception {
        return http.cors(cors -> cors.configurationSource(corsConfigurationSource))
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                .contentTypeOptions(org.springframework.security.config.Customizer.withDefaults())
                .referrerPolicy(referrer -> referrer.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicy(policy -> policy.policy("camera=(), microphone=(), geolocation=()")))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(provider)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/swagger-ui.html", "/swagger-ui/**", "/api-docs/**", "/api/auth/login", "/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/clinical/documents/**", "/api/clinical/labs/**", "/api/clinical/referrals/**").hasAnyRole("ADMIN", "DOCTOR")
                .requestMatchers("/api/clinical/**").hasAnyRole("ADMIN", "DOCTOR", "PATIENT")
                .requestMatchers("/api/users/**", "/api/users", "/api/audit-logs/**", "/api/notifications/**").hasRole("ADMIN")
                .requestMatchers("/api/management/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/accounting/accounts", "/api/accounting/journals", "/api/accounting/reports/**", "/api/accounting/ledger/**", "/api/accounting/supplier-bills").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers("/api/accounting/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/finance/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers("/api/finance/**").hasRole("ADMIN")
                .requestMatchers("/api/reports/data/fixed-assets", "/api/reports/data/insurer-settlements", "/api/reports/data/treasury", "/api/reports/data/tax-ledger", "/api/reports/export/fixed-assets", "/api/reports/export/insurer-settlements", "/api/reports/export/treasury", "/api/reports/export/tax-ledger").hasRole("ADMIN")
                .requestMatchers("/api/reports/**", "/api/analytics/**", "/api/assistant/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                // Explicit write permissions are evaluated before the broader resource rules below.
                .requestMatchers(HttpMethod.POST, "/api/patients/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers(HttpMethod.PUT, "/api/patients/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers(HttpMethod.DELETE, "/api/patients/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/doctors/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/doctors/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/doctors/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/appointments/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers(HttpMethod.PUT, "/api/appointments/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers(HttpMethod.DELETE, "/api/appointments/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/appointments/**").hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")
                .requestMatchers(HttpMethod.POST, "/api/medical-records/**").hasAnyRole("ADMIN", "DOCTOR")
                .requestMatchers(HttpMethod.PUT, "/api/medical-records/**").hasAnyRole("ADMIN", "DOCTOR")
                .requestMatchers(HttpMethod.DELETE, "/api/medical-records/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/feedback").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/feedback").hasRole("PATIENT")
                .requestMatchers("/api/billing/settlements/**", "/api/billing/insurance/providers/**").hasRole("ADMIN")
                .requestMatchers("/api/billing/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers(HttpMethod.POST, "/api/pharmacy/medicines/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/pharmacy/medicines/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/pharmacy/medicines/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/pharmacy/stock-movements/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                .requestMatchers(HttpMethod.POST, "/api/pharmacy/prescriptions/**").hasAnyRole("ADMIN", "DOCTOR")
                .requestMatchers(HttpMethod.GET, "/api/pharmacy/prescriptions/**").hasAnyRole("ADMIN", "DOCTOR", "PATIENT")
                .requestMatchers("/api/pharmacy/**").hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")
                .requestMatchers("/api/medical-records/**").hasAnyRole("ADMIN", "DOCTOR", "PATIENT")
                .requestMatchers("/api/doctors/**").hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")
                .requestMatchers("/api/patients/**").hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")
                .requestMatchers("/api/appointments/**").hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT")
                .requestMatchers("/api/dashboard/**").hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")
                .requestMatchers("/api/enterprise/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean CommandLineRunner bootstrapAdmin(AppUserRepository users, PasswordEncoder encoder,
            @Value("${APP_ADMIN_USERNAME:clinic-admin}") String username,
            @Value("${APP_ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (password == null || password.length() < 12) {
                throw new IllegalStateException("Set APP_ADMIN_PASSWORD to a strong password of at least 12 characters before startup");
            }
            com.ashkan.smartclinic.auth.AppUser admin = users.findByUsername(username).orElseGet(() ->
                users.save(new com.ashkan.smartclinic.auth.AppUser(username, encoder.encode(password), UserRole.ADMIN)));
            if (admin.getRole() != UserRole.ADMIN) throw new IllegalStateException("APP_ADMIN_USERNAME must belong to an ADMIN account");
            if (!admin.isPlatformAdmin() || admin.getBranchId() != null) { admin.setPlatformAdmin(true); admin.assignBranch(null); users.save(admin); }
        };
    }
}
