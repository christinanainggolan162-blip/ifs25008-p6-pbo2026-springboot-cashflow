package org.delcom.ifs25008springbootcashflow.domain.repository;

import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username) throws DomainException;
}
