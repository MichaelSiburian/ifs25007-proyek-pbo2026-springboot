package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDateTime;

/** Pengguna DelShare (mahasiswa atau admin). */
public record User(
        Integer id,
        String username,
        String name,
        String fullName,
        String nim,
        String prodi,
        String angkatan,
        String whatsapp,
        String email,
        String passwordHash,
        Role role,
        String photoPath,
        boolean blocked,
        LocalDateTime lastSeenAt,
        LocalDateTime createdAt) {

    public User withId(Integer newId) {
        return new User(newId, username, name, fullName, nim, prodi, angkatan, whatsapp, email, passwordHash,
                role, photoPath, blocked, lastSeenAt, createdAt);
    }

    public User withProfile(String newFullName, String newNim, String newProdi, String newAngkatan,
            String newEmail, String newWhatsapp) {
        return new User(id, username, name, newFullName, newNim, newProdi, newAngkatan, newWhatsapp, newEmail,
                passwordHash, role, photoPath, blocked, lastSeenAt, createdAt);
    }

    public User withPasswordHash(String newHash) {
        return new User(id, username, name, fullName, nim, prodi, angkatan, whatsapp, email, newHash, role,
                photoPath, blocked, lastSeenAt, createdAt);
    }

    public User withPhotoPath(String newPhoto) {
        return new User(id, username, name, fullName, nim, prodi, angkatan, whatsapp, email, passwordHash, role,
                newPhoto, blocked, lastSeenAt, createdAt);
    }

    public User withBlocked(boolean newBlocked) {
        return new User(id, username, name, fullName, nim, prodi, angkatan, whatsapp, email, passwordHash, role,
                photoPath, newBlocked, lastSeenAt, createdAt);
    }

    public User withLastSeenAt(LocalDateTime seen) {
        return new User(id, username, name, fullName, nim, prodi, angkatan, whatsapp, email, passwordHash, role,
                photoPath, blocked, seen, createdAt);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    /** Nama depan dari nama tampilan, dipakai pada notifikasi dan log kontribusi. */
    public String firstName() {
        int sp = name.indexOf(' ');
        return sp < 0 ? name : name.substring(0, sp);
    }
}
