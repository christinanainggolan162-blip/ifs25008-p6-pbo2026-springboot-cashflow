package org.delcom.ifs18000springbootcashflow.adapter.ai;

import org.delcom.ifs18000springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

/** Stub AI deterministik untuk unit test (tanpa jaringan). */
public class InMemoryFinanceAiService implements IFinanceAiService {
    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) {
        return List.of(
                new AiGeneratedTransaction("Gaji bulanan", 5_000_000L, TransactionType.INCOME),
                new AiGeneratedTransaction("Makan siang", 25_000L, TransactionType.EXPENSE));
    }
}
