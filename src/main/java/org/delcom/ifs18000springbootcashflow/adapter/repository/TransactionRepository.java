package org.delcom.ifs18000springbootcashflow.adapter.repository;

import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.repository.ITransactionRepository;
import java.util.Comparator;
import java.util.List;

/** Implementasi in-memory ITransactionRepository. */
public class TransactionRepository extends InMemoryRepository<Transaction> implements ITransactionRepository {
    @Override
    protected Integer idOf(Transaction entity) {
        return entity.id();
    }

    @Override
    protected Transaction withId(Transaction entity, Integer id) {
        return entity.withId(id);
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findAll().stream()
                .filter(t -> t.userId() == userId)
                .sorted(Comparator.comparing(Transaction::createdAt).thenComparing(Transaction::id).reversed())
                .toList();
    }
}
