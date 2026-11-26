package org.delcom.ifs25008springbootcashflow.usecase;

import org.delcom.ifs25008springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25008springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25008springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25008springbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;

public class FinanceAiUseCase {
    private final IFinanceAiService ai;
    private final ITransactionRepository transactions;

    public FinanceAiUseCase(IFinanceAiService ai, ITransactionRepository transactions) {
        this.ai = ai;
        this.transactions = transactions;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt wajib diisi");
        }
        List<AiGeneratedTransaction> result = ai.generateTransactions(prompt.trim()).stream()
                .filter(i -> i.description() != null && !i.description().isBlank()
                        && i.amount() > 0 && i.type() != null)
                .toList();
        if (result.isEmpty()) {
            throw new ValidationException("AI tidak menghasilkan transaksi yang valid");
        }
        return result;
    }

    /** Simpan hasil AI; mengembalikan jumlah transaksi yang tersimpan. */
    public int saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items) throws DomainException {
        if (userId <= 0) {
            throw new ValidationException("User tidak valid");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada transaksi untuk disimpan");
        }
        LocalDateTime base = LocalDateTime.now();
        int i = 0;
        for (AiGeneratedTransaction item : items) {
            transactions.save(new Transaction(null, userId, item.description().trim(), item.amount(),
                    item.type(), null, base.plusNanos(i * 1000L)));
            i++;
        }
        return items.size();
    }
}
