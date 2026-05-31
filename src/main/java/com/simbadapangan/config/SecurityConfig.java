package com.simbadapangan.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration - Role-based access control dengan JWT
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // ── Chatbot Siska: akses publik tanpa token ──────────────
                // Mencakup POST /api/v1/chat, GET /api/v1/chat/ping,
                // dan OPTIONS (CORS preflight) secara otomatis
                .requestMatchers("/api/v1/chat", "/api/v1/chat/**").permitAll()

                // ── Halaman statis & auth publik ─────────────────────────
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/login.html",
                    "/dashboard.html",
                    "/register.html",
                    "/petugas-dashboard.html",
                    "/pages/**",
                    "/h2-console/**",
                    "/css/**",
                    "/js/**",
                    "/hero.png",
                    "/api/v1/auth/login",
                    "/api/v1/auth/register",
                    "/api/v1/auth/me"
                ).permitAll()

                // ── Semua endpoint API lain butuh autentikasi JWT ───────
                .requestMatchers("/api/v1/**").authenticated()

                // ── Sisanya butuh autentikasi ────────────────────────────
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    // Untuk API request → return 401 JSON
                    String accept = request.getHeader("Accept");
                    String xRequested = request.getHeader("X-Requested-With");
                    boolean isApiRequest = (accept != null && accept.contains("application/json"))
                        || "XMLHttpRequest".equals(xRequested);

                    if (isApiRequest) {
                        response.setContentType("application/json");
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.getWriter().write("{\"status\":\"error\",\"message\":\"Unauthorized - Silakan login terlebih dahulu\"}");
                    } else {
                        // Untuk halaman web → redirect ke login
                        response.sendRedirect("/login.html");
                    }
                })
            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            // Tambahkan JWT filter sebelum UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
