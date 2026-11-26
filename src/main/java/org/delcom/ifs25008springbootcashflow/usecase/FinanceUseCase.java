package org.delcom.ifs25008springbootcashflow.usecase;

import org.delcom.ifs25008springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25008springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25008springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25008springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25008springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25008springbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;

public class FinanceUseCase {
    public static final int MAX_DESCRIPTION = 500;

    /** Ringkasan keuangan satu pengguna. */
    public record Balance(int count, long income, long expense) {
        public long balance() {
            return income - expense;
        }
    }

    private final ITransactionRepository transactions;

    public FinanceUseCase(ITransactionRepository transactions) {
        this.transactions = transactions;
    }

    public static long parseAmount(String text) throws ValidationException {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Jumlah wajib diisi");
        }
        String clean = text.trim().replace(".", "").replace(",", "");
        try {
            return Long.parseLong(clean);
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka bulat");
        }
    }

    public Transaction addTransaction(int userId, String description, long amount,
                                      TransactionType type, String proofPath) throws DomainException {
        if (userId <= 0) {
            throw new ValidationException("User tidak valid");
        }
        if (description == null || description.isBlank()) {
            throw new ValidationException("Keterangan wajib diisi");
        }
        if (description.trim().length() > MAX_DESCRIPTION) {
            throw new ValidationException("Keterangan maksimal " + MAX_DESCRIPTION + " karakter");
        }
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih besar dari 0");
        }
        if (type == null) {
            throw new ValidationException("Tipe transaksi wajib dipilih");
        }
        String proof = proofPath == null || proofPath.isBlank() ? null : proofPath;
        return transactions.save(new Transaction(null, userId, description.trim(), amount, type,
                proof, LocalDateTime.now()));
    }

    public Transaction addTransaction(int userId, String description, String amountText,
                                      TransactionType type, String proofPath) throws DomainException {
        return addTransaction(userId, description, parseAmount(amountText), type, proofPath);
    }

    public Transaction getTransaction(int id) throws DomainException {
        if (id <= 0) {
            throw new ValidationException("ID transaksi tidak valid");
        }
        return transactions.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaksi", id));
    }

    /** Hapus hanya bila transaksi milik userId. */
    public void deleteTransaction(int userId, int id) throws DomainException {
        Transaction t = getTransaction(id);
        if (t.userId() != userId) {
            throw new EntityNotFoundException("Transaksi", id);
        }
        transactions.deleteById(id);
    }

    /** Default: semua tipe, terbaru di atas. */
    public List<Transaction> listTransactions(int userId) throws DomainException {
        return listTransactions(userId, null, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    public List<Transaction> listTransactions(int userId, String keyword, TransactionTypeFilter filter,
                                              SortOption sort) throws DomainException {
        TransactionTypeFilter f = filter == null ? TransactionTypeFilter.ALL : filter;
        SortOption s = sort == null ? SortOption.NEWEST_FIRST : sort;
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        return transactions.findByUserId(userId).stream()
                .filter(f::matches)
                .filter(t -> kw.isEmpty() || t.description().toLowerCase().contains(kw))
                .sorted(s.comparator())
                .toList();
    }

    public Balance getBalance(int userId) throws DomainException {
        List<Transaction> all = transactions.findByUserId(userId);
        long income = 0;
        long expense = 0;
        for (Transaction t : all) {
            if (t.type() == TransactionType.INCOME) {
                income += t.amount();
            } else {
                expense += t.amount();
            }
        }
        return new Balance(all.size(), income, expense);
    }
}
