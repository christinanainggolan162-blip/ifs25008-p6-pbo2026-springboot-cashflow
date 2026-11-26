package org.delcom.ifs25008springbootcashflow.domain.repository;

import org.delcom.ifs25008springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {
    /** Urutan hasil: terbaru di atas (created_at DESC, id DESC). */
    List<Transaction> findByUserId(int userId) throws DomainException;
}
