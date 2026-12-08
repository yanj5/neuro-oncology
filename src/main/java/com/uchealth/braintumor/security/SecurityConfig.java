package com.uchealth.braintumor.security;

import com.uchealth.braintumor.view.LoginView;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
        		.requestMatchers("/error").permitAll()
                //.requestMatchers("/api/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
        		.requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
        		.requestMatchers("/actuator/**").hasRole(Roles.ADMIN)
        		.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                	.hasAnyRole(Roles.ADMIN, Roles.RESEARCHER, Roles.USER)
                .requestMatchers("/api/**").permitAll()
                // files the login page itself needs
                .requestMatchers("/styles.css", "/images/**").permitAll());

        //http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));   // lets external POSTs to /api work
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/login", "/ui/login"));

        http.with(VaadinSecurityConfigurer.vaadin(), cfg -> cfg.loginView(LoginView.class));
        return http.build();
    }
}

/* below are endpoint to show application health and metrics:
 /actuator/health	Up/down, plus DB and disk status for admins
/actuator/metrics	List of metric names (JVM memory, HTTP timings, connection pool)
/actuator/metrics/http.server.requests	Request counts and latency
/actuator/metrics/jvm.memory.used	Heap use
/actuator/metrics/hikaricp.connections.active	SQL Server connection pool
/actuator/caches	The cache names and their cache manager
/actuator/loggers	View or change log levels at runtime
/actuator/threaddump
 */