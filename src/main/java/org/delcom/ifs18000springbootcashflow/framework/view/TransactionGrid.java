package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import java.util.Comparator;
import java.util.function.Consumer;

/** Grid transaksi: ID, keterangan, jumlah, tipe, bukti (thumbnail), waktu, tindakan hapus (opsional). */
public class TransactionGrid extends Grid<Transaction> {

    public TransactionGrid(FinancePresenter presenter, Consumer<Transaction> onDelete) {
        super(Transaction.class, false);
        GridStyles.apply(this);

        addColumn(Transaction::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        addColumn(Transaction::description).setHeader("Keterangan").setSortable(true).setFlexGrow(1);
        addComponentColumn(t -> {
            Span s = new Span(presenter.formatSigned(t));
            s.addClassName(t.type() == TransactionType.INCOME ? "amount-income" : "amount-expense");
            return s;
        }).setHeader("Jumlah").setAutoWidth(true)
                .setComparator(Comparator.comparingLong(Transaction::amount));
        addComponentColumn(t -> {
            Span s = new Span(t.type().label());
            s.getElement().getThemeList().add("badge");
            s.getElement().getThemeList().add(t.type() == TransactionType.INCOME ? "success" : "error");
            return s;
        }).setHeader("Tipe").setAutoWidth(true).setComparator(Comparator.comparing(Transaction::type));
        addComponentColumn(t -> {
            if (!t.hasProof()) {
                return new Span("-");
            }
            Image img = new Image("/" + t.proofPath(), "Bukti");
            img.setHeight("40px");
            img.addClassName("cf-thumb");
            img.addClickListener(e -> new ImagePreviewDialog("/" + t.proofPath(), t.description()).open());
            return img;
        }).setHeader("Bukti").setAutoWidth(true);
        addColumn(t -> presenter.formatDate(t.createdAt())).setHeader("Waktu").setAutoWidth(true)
                .setSortable(true).setComparator(Comparator.comparing(Transaction::createdAt));

        if (onDelete != null) {
            addComponentColumn(t -> {
                Button b = new Button(VaadinIcon.TRASH.create(), e -> onDelete.accept(t));
                b.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                b.setAriaLabel("Hapus");
                b.setTooltipText("Hapus transaksi");
                return b;
            }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        }
    }
}
