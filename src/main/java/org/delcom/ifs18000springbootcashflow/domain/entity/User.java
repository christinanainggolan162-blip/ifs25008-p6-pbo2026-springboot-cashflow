package org.delcom.ifs18000springbootcashflow.domain.entity;

/** Pengguna aplikasi. */
public record User(
        Integer id,
        String username,
        String passwordHash,
        String fullName,
        Role role,
        String photoPath) {

    public User withId(Integer newId) {
        return new User(newId, username, passwordHash, fullName, role, photoPath);
    }

    public User withFullName(String name) {
        return new User(id, username, passwordHash, name, role, photoPath);
    }

    public User withPasswordHash(String hash) {
        return new User(id, username, hash, fullName, role, photoPath);
    }

    public User withPhotoPath(String path) {
        return new User(id, username, passwordHash, fullName, role, path);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
