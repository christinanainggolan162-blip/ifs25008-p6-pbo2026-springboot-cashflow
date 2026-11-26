package org.delcom.ifs25008springbootcashflow.domain.repository;

import org.delcom.ifs25008springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import java.util.List;

/** Port AI: mengubah teks bebas menjadi daftar transaksi. */
public interface IFinanceAiService {
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
