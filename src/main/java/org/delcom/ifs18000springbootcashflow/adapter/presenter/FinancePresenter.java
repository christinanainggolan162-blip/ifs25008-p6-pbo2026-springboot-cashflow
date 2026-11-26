package org.delcom.ifs18000springbootcashflow.adapter.presenter;

import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format tampilan: uang "Rp 1,000,000.00", tanggal, dan pesan notifikasi. */
public class FinancePresenter {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    public String formatMoney(long amount) {
        return String.format(Locale.US, "Rp %,.2f", BigDecimal.valueOf(amount));
    }

    public String formatSigned(Transaction t) {
        String sign = t.type() == TransactionType.INCOME ? "+ " : "- ";
        return sign + formatMoney(t.amount());
    }

    public String formatDate(LocalDateTime time) {
        return time == null ? "-" : DATE.format(time);
    }

    public String formatBalance(long balance) {
        return "Saldo: " + formatMoney(balance);
    }

    public String addedMessage(Transaction t) {
        return t.type().label() + " " + formatMoney(t.amount()) + " berhasil dicatat";
    }

    public String deletedMessage(Transaction t) {
        return "Transaksi '" + t.description() + "' dihapus";
    }

    public String aiSavedMessage(int count) {
        return count + " transaksi dari AI berhasil ditambahkan";
    }
}
