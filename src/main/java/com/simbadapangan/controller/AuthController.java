package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.LoginRequest;
import com.simbadapangan.dto.RegisterRequest;
import com.simbadapangan.model.entity.User;
import com.simbadapangan.model.enums.Role;
import com.simbadapangan.service.UserService;
import com.simbadapangan.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Auth Controller - Endpoint Autentikasi dengan JWT
 * Base URL: /api/v1/auth
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * POST /api/v1/auth/login
     * Login dengan username + password, return JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticate(request.getUsername(), request.getPassword());
        String token = jwtUtil.generateToken(user);

        Map<String, String> authData = Map.of(
                "token", token,
                "username", user.getUsername(),
                "role", user.getRole().name(),
                "namaLengkap", user.getNamaLengkap()
        );

        return ResponseEntity.ok(ApiResponse.success("Login berhasil", authData));
    }

    /**
     * POST /api/v1/auth/register
     * Registrasi akun PETUGAS baru (terbuka untuk umum)
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, String>>> register(@Valid @RequestBody RegisterRequest request) {
        // Cek duplikasi username
        if (userService.existsByUsername(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(409, "Username '" + request.getUsername() + "' sudah terdaftar. Gunakan username lain."));
        }

        // Buat user baru dengan role PETUGAS
        User newUser = userService.createUser(
                request.getUsername(),
                request.getPassword(),
                Role.PETUGAS,
                request.getNamaLengkap()
        );

        // Generate JWT token langsung agar user langsung login setelah registrasi
        String token = jwtUtil.generateToken(newUser);

        Map<String, String> authData = Map.of(
                "token", token,
                "username", newUser.getUsername(),
                "role", newUser.getRole().name(),
                "namaLengkap", newUser.getNamaLengkap()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registrasi berhasil! Selamat datang, " + newUser.getNamaLengkap(), authData));
    }

    /**
     * GET /api/v1/auth/me
     * Get current user info dari JWT token
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, String>>> getCurrentUser(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);

        Map<String, String> userInfo = Map.of(
                "username", jwtUtil.getUsernameFromToken(token),
                "role", jwtUtil.getRoleFromToken(token),
                "namaLengkap", jwtUtil.getNamaLengkapFromToken(token)
        );

        return ResponseEntity.ok(ApiResponse.success("User info berhasil diambil", userInfo));
    }
}
