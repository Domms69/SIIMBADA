package com.simbadapangan.service;

import com.simbadapangan.dto.LoginRequest;
import com.simbadapangan.model.entity.User;
import com.simbadapangan.model.enums.Role;

import java.util.List;
import java.util.Optional;

/**
 * UserService - Interface untuk manajemen user dan autentikasi
 */
public interface UserService {

    /**
     * Autentikasi user dengan username dan password
     * @return User jika berhasil, throw IllegalArgumentException jika gagal
     */
    User authenticate(String username, String password);

    /**
     * Cari user berdasarkan username
     */
    Optional<User> findByUsername(String username);

    /**
     * Cari user berdasarkan ID
     */
    Optional<User> findById(Long id);

    /**
     * Ambil semua user
     */
    List<User> findAll();

    /**
     * Buat user baru
     */
    User createUser(String username, String password, Role role, String namaLengkap);

    /**
     * Update user
     */
    User updateUser(Long id, String password, Role role, String namaLengkap);

    /**
     * Hapus user
     */
    void deleteUser(Long id);

    /**
     * Cek apakah username sudah ada
     */
    boolean existsByUsername(String username);
}
