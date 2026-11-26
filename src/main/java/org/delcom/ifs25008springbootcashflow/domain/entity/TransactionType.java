package org.delcom.ifs25008springbootcashflow.domain.entity;

public enum TransactionType {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Menerima INCOME/EXPENSE maupun istilah Indonesia; null bila tidak dikenali. */
    public static TransactionType parse(String text) {
        if (text == null) {
            return null;
        }
        return switch (text.trim().toUpperCase()) {
            case "INCOME", "PEMASUKAN", "MASUK" -> INCOME;
            case "EXPENSE", "PENGELUARAN", "KELUAR" -> EXPENSE;
            default -> null;
        };
    }
}
