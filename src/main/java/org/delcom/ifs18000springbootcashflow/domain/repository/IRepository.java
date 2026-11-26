package org.delcom.ifs18000springbootcashflow.domain.repository;

import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import java.util.List;
import java.util.Optional;

/** Port generik CRUD. save() = insert bila id null, selain itu update. */
public interface IRepository<T, ID> {
    T save(T entity) throws DomainException;

    Optional<T> findById(ID id) throws DomainException;

    List<T> findAll() throws DomainException;

    void deleteById(ID id) throws DomainException;
}
