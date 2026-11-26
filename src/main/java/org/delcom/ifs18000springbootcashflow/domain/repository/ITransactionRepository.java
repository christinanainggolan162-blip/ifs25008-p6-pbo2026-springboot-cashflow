package org.delcom.ifs18000springbootcashflow.domain.repository;

import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {
    /** Urutan hasil: terbaru di atas (created_at DESC, id DESC). */
    List<Transaction> findByUserId(int userId) throws DomainException;
}
