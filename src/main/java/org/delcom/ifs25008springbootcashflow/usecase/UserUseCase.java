package org.delcom.ifs25008springbootcashflow.usecase;

import org.delcom.ifs25008springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25008springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import java.util.Comparator;
import java.util.List;

public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public List<User> listUsers() throws DomainException {
        return users.findAll().stream()
                .sorted(Comparator.comparing(User::id))
                .toList();
    }

    public User getUser(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    /** newPassword boleh null/kosong = password tidak diubah. */
    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User user = getUser(id);
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi");
        }
        User updated = user.withFullName(fullName.trim());
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < AuthUseCase.MIN_PASSWORD) {
                throw new ValidationException("Password minimal " + AuthUseCase.MIN_PASSWORD + " karakter");
            }
            updated = updated.withPasswordHash(PasswordHasher.hash(newPassword));
        }
        return users.save(updated);
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        if (photoPath == null || photoPath.isBlank()) {
            throw new ValidationException("Path foto tidak valid");
        }
        return users.save(getUser(id).withPhotoPath(photoPath));
    }
}
