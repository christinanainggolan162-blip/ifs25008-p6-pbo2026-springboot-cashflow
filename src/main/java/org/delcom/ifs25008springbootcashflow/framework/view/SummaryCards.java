package org.delcom.ifs25008springbootcashflow.framework.view;

import org.delcom.ifs25008springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25008springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

/** Kartu ringkasan: total transaksi, pemasukan, pengeluaran, saldo. */
public class SummaryCards extends Div {
    private final FinancePresenter presenter;
    private final Span total = new Span("0");
    private final Span income = new Span("Rp 0.00");
    private final Span expense = new Span("Rp 0.00");
    private final Span balance = new Span("Rp 0.00");

    public SummaryCards(FinancePresenter presenter) {
        this.presenter = presenter;
        addClassName("summary-grid");
        income.addClassName("amount-income");
        expense.addClassName("amount-expense");
        add(card("Total Transaksi", total), card("Total Pemasukan", income),
                card("Total Pengeluaran", expense), card("Saldo", balance));
    }

    private Div card(String label, Span value) {
        Span l = new Span(label);
        l.addClassName("summary-label");
        value.addClassName("summary-value");
        Div d = new Div(l, value);
        d.addClassName("summary-card");
        return d;
    }

    public void update(FinanceUseCase.Balance b) {
        total.setText(String.valueOf(b.count()));
        income.setText(presenter.formatMoney(b.income()));
        expense.setText(presenter.formatMoney(b.expense()));
        balance.setText(presenter.formatMoney(b.balance()));
        balance.removeClassNames("amount-income", "amount-expense");
        balance.addClassName(b.balance() >= 0 ? "amount-income" : "amount-expense");
    }
}
