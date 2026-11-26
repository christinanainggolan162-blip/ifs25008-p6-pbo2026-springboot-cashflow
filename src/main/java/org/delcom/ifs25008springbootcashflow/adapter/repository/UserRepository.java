package org.delcom.ifs25008springbootcashflow.adapter.repository;

import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import java.util.Optional;

/** Implementasi in-memory IUserRepository. */
public class UserRepository extends InMemoryRepository<User> implements IUserRepository {
    @Override
    protected Integer idOf(User entity) {
        return entity.id();
    }

    @Override
    protected User withId(User entity, Integer id) {
        return entity.withId(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream().filter(u -> u.username().equalsIgnoreCase(username)).findFirst();
    }
}
