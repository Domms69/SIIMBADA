package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.UserRequest;
import com.simbadapangan.dto.UserResponse;
import com.simbadapangan.model.entity.User;
import com.simbadapangan.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * User Controller - Endpoint CRUD User (ADMIN only)
 * Base URL: /api/v1/users
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Data pengguna berhasil diambil", users));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("User tidak ditemukan"));
        return ResponseEntity.ok(ApiResponse.success("Data user berhasil diambil", mapToResponse(user)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserRequest request) {
        User created = userService.createUser(
                request.getUsername(),
                request.getPassword(),
                request.getRole(),
                request.getNamaLengkap()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(mapToResponse(created)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {
        User updated = userService.updateUser(id, request.getPassword(), request.getRole(), request.getNamaLengkap());
        return ResponseEntity.ok(ApiResponse.success("Data user berhasil diperbarui", mapToResponse(updated)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User berhasil dihapus", null));
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .namaLengkap(user.getNamaLengkap())
                .build();
    }
}
