/**
 * SIMBADA PANGAN - Page Access Protection
 * 
 * Dipasang di halaman-halaman yang hanya boleh diakses oleh role ADMIN.
 * Jika user dengan role PETUGAS mencoba membuka halaman ini,
 * mereka akan diredirect ke dashboard.
 * 
 * Script ini harus dipasang di <head> sebagai script pertama,
 * SEBELUM konten halaman dirender.
 */
(function() {
    'use strict';

    // Baca data user dari localStorage
    var userStr = localStorage.getItem('user');
    var token = localStorage.getItem('token') || localStorage.getItem('authToken') || sessionStorage.getItem('authToken');

    // Jika tidak ada token → redirect ke login
    if (!token) {
        window.location.replace('/login.html');
        return;
    }

    // Jika ada data user, cek role
    if (userStr) {
        try {
            var user = JSON.parse(userStr);
            var role = (user.role || '').toUpperCase();

            // PETUGAS dan role lain selain ADMIN tidak boleh akses halaman ini
            if (role !== 'ADMIN') {
                // Simpan pesan error untuk ditampilkan di dashboard
                sessionStorage.setItem('accessError', 'Anda tidak memiliki akses ke halaman ini. Silakan hubungi administrator.');
                window.location.replace('/dashboard.html');
                return;
            }
        } catch (e) {
            // Jika data user corrupt → redirect ke login
            localStorage.clear();
            sessionStorage.clear();
            window.location.replace('/login.html');
            return;
        }
    } else {
        // Ada token tapi tidak ada data user → coba fetch dari API
        // Tapi untuk keamanan, redirect ke dashboard dulu
        sessionStorage.setItem('accessError', 'Sesi tidak lengkap. Silakan login ulang.');
        window.location.replace('/dashboard.html');
        return;
    }
})();
