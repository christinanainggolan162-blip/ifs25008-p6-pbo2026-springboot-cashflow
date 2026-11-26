package org.delcom.ifs25008springbootcashflow.domain.entity;

import java.time.LocalDateTime;

/** Catatan transaksi keuangan milik satu pengguna. */
public record Transaction(
        Integer id,
        int userId,
        String description,
        long amount,
        TransactionType type,
        String proofPath,
        LocalDateTime createdAt) {

    public Transaction withId(Integer newId) {
        return new Transaction(newId, userId, description, amount, type, proofPath, createdAt);
    }

    /** Nilai bertanda: pemasukan positif, pengeluaran negatif. */
    public long signedAmount() {
        return type == TransactionType.INCOME ? amount : -amount;
    }

    public boolean hasProof() {
        return proofPath != null && !proofPath.isBlank();
    }
}
