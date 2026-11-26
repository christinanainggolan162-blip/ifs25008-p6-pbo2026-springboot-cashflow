package org.delcom.ifs18000springbootcashflow.domain.repository;

import org.delcom.ifs18000springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import java.util.List;

/** Port AI: mengubah teks bebas menjadi daftar transaksi. */
public interface IFinanceAiService {
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
