package org.delcom.ifs25008springbootcashflow.domain.entity;

import java.util.Comparator;

/** Opsi pengurutan transaksi. Default UI: NEWEST_FIRST. */
public enum SortOption {
    NEWEST_FIRST("Terbaru", byTime().reversed()),
    OLDEST_FIRST("Terlama", byTime()),
    AMOUNT_HIGH("Jumlah terbesar", Comparator.comparingLong(Transaction::amount).reversed()),
    AMOUNT_LOW("Jumlah terkecil", Comparator.comparingLong(Transaction::amount)),
    DESCRIPTION_AZ("Keterangan A-Z", Comparator.comparing((Transaction t) -> t.description().toLowerCase())),
    TYPE_FIRST("Tipe (Pemasukan dulu)", Comparator.comparing((Transaction t) -> t.type().ordinal()));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Transaction> comparator() {
        return comparator;
    }

    private static Comparator<Transaction> byTime() {
        return Comparator.comparing(Transaction::createdAt)
                .thenComparingInt(t -> t.id() == null ? 0 : t.id());
    }
}
