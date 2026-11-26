package org.delcom.ifs18000springbootcashflow.usecase;

import org.delcom.ifs18000springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs18000springbootcashflow.domain.entity.Role;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;

public class AuthUseCase {
    public static final int MIN_PASSWORD = 5;

    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String password, String fullName) throws DomainException {
        String u = username == null ? "" : username.trim();
        if (u.length() < 3) {
            throw new ValidationException("Username minimal 3 karakter");
        }
        if (u.contains(" ")) {
            throw new ValidationException("Username tidak boleh mengandung spasi");
        }
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        if (users.findByUsername(u).isPresent()) {
            throw new ValidationException("Username '" + u + "' sudah dipakai");
        }
        return users.save(new User(null, u, PasswordHasher.hash(password), fullName.trim(), Role.USER, null));
    }

    public User login(String username, String password) throws DomainException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Username dan password wajib diisi");
        }
        User user = users.findByUsername(username.trim()).orElse(null);
        if (user == null || !PasswordHasher.verify(password, user.passwordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    /** Seed admin dari ROOT_USERNAME / ROOT_PASSWORD bila belum ada. */
    public User ensureRootAdmin(String username, String password) throws DomainException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("ROOT_USERNAME dan ROOT_PASSWORD wajib diisi");
        }
        User existing = users.findByUsername(username.trim()).orElse(null);
        if (existing != null) {
            return existing;
        }
        return users.save(new User(null, username.trim(), PasswordHasher.hash(password),
                "Administrator", Role.ADMIN, null));
    }
}
