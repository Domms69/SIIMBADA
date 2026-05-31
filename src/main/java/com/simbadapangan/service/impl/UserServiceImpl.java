package com.simbadapangan.service.impl;

import com.simbadapangan.model.entity.User;
import com.simbadapangan.model.enums.Role;
import com.simbadapangan.repository.UserRepository;
import com.simbadapangan.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation UserService - Menangani autentikasi dan CRUD user
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Username atau password salah"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Username atau password salah");
        }

        // Validasi role - hanya ADMIN dan PETUGAS yang diizinkan login
        if (user.getRole() == null || !isValidLoginRole(user.getRole())) {
            throw new IllegalArgumentException("Akun tidak memiliki izin akses. Silakan hubungi administrator.");
        }

        return user;
    }

    /**
     * Cek apakah role diizinkan untuk login ke sistem
     */
    private boolean isValidLoginRole(Role role) {
        return role == Role.ADMIN || role == Role.PETUGAS;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User createUser(String username, String password, Role role, String namaLengkap) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username sudah terdaftar: " + username);
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .namaLengkap(namaLengkap)
                .build();

        return userRepository.save(user);
    }

    @Override
    public User updateUser(Long id, String password, Role role, String namaLengkap) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan dengan ID: " + id));

        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        if (role != null) {
            user.setRole(role);
        }
        if (namaLengkap != null && !namaLengkap.isEmpty()) {
            user.setNamaLengkap(namaLengkap);
        }

        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User tidak ditemukan dengan ID: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
}
