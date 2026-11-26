package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs18000springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs18000springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs18000springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Dashboard cashflow milik user yang login. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Cashflow")
public class FinanceView extends VerticalLayout {
    private final FinanceUseCase finance;
    private final FinanceAiUseCase financeAi;
    private final FileStorage storage;
    private final FinancePresenter presenter;
    private final IUserRepository users;

    private final SummaryCards summary;
    private final TextField search = new TextField();
    private final Select<TransactionTypeFilter> typeFilter = new Select<>();
    private final Select<SortOption> sort = new Select<>();
    private final TransactionGrid grid;
    private User user;

    public FinanceView(FinanceUseCase finance, FinanceAiUseCase financeAi, FileStorage storage,
                       FinancePresenter presenter, IUserRepository users) {
        this.finance = finance;
        this.financeAi = financeAi;
        this.storage = storage;
        this.presenter = presenter;
        this.users = users;

        setSizeFull();
        setPadding(true);
        summary = new SummaryCards(presenter);
        grid = new TransactionGrid(presenter, this::confirmDelete);

        search.setPlaceholder("Cari keterangan...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        typeFilter.setLabel("Tipe");
        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setValue(TransactionTypeFilter.ALL);
        typeFilter.addValueChangeListener(e -> refresh());

        sort.setLabel("Urutan");
        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.addValueChangeListener(e -> refresh());

        Button reload = iconButton("Muat ulang", VaadinIcon.REFRESH, this::refresh);
        Button ai = iconButton("Generate AI", VaadinIcon.MAGIC, this::openAiDialog);
        ai.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        Button income = iconButton("Pemasukan", VaadinIcon.PLUS, () -> openForm(TransactionType.INCOME));
        income.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        Button expense = iconButton("Pengeluaran", VaadinIcon.MINUS, () -> openForm(TransactionType.EXPENSE));
        expense.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, sort, reload, ai, income, expense);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");
        toolbar.addClassName("cf-toolbar");

        add(summary, toolbar, grid);
        expand(grid);
    }

    private static Button iconButton(String text, VaadinIcon icon, Runnable action) {
        Button b = new Button(text, icon.create());
        b.addClickListener(e -> action.run());
        return b;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        user = AuthSession.currentUser(users);
        refresh();
    }

    private void refresh() {
        if (user == null) {
            return;
        }
        try {
            grid.setItems(finance.listTransactions(user.id(), search.getValue(),
                    typeFilter.getValue(), sort.getValue()));
            summary.update(finance.getBalance(user.id()));
        } catch (DomainException e) {
            Notices.error(e.getMessage());
        }
    }

    // ---------- tambah transaksi ----------
    private void openForm(TransactionType type) {
        AppDialog dialog = new AppDialog("Tambah " + type.label(), type.label());
        dialog.setWidth("min(520px, 95vw)");

        TextField description = new TextField("Keterangan");
        description.setWidthFull();
        description.setMaxLength(500);
        description.setRequiredIndicatorVisible(true);
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setWidthFull();
        amount.setPlaceholder("mis. 150000");
        amount.setRequiredIndicatorVisible(true);

        byte[][] fileData = new byte[1][];
        String[] fileName = new String[1];
        Upload upload = new Upload(UploadHandler.inMemory((meta, data) -> {
            fileData[0] = data;
            fileName[0] = meta.fileName();
        }));
        upload.setAcceptedFileTypes(".png", ".jpg", ".jpeg", ".gif", ".webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize((int) FileStorage.MAX_BYTES);
        upload.getElement().addEventListener("file-remove", e -> {
            fileData[0] = null;
            fileName[0] = null;
        });
        Paragraph hint = new Paragraph("Bukti transaksi (opsional, gambar maks. 5 MB)");
        hint.addClassName("muted");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button cancel = new Button("Batal", e -> dialog.close());
        Button save = AppDialog.primary("Simpan");
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                String proof = fileData[0] == null ? null : storage.store(fileName[0], fileData[0]);
                Transaction t = finance.addTransaction(user.id(), description.getValue(), amount.getValue(),
                        type, proof);
                Notices.success(presenter.addedMessage(t));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notices.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });

        VerticalLayout body = new VerticalLayout(description, amount, hint, upload, progress);
        body.setPadding(false);
        dialog.addContent(body);
        dialog.addFooterButtons(cancel, save);
        dialog.open();
    }

    // ---------- hapus ----------
    private void confirmDelete(Transaction t) {
        AppDialog dialog = new AppDialog("Hapus transaksi?", "Konfirmasi");
        dialog.addContent(new Paragraph("Transaksi '" + t.description() + "' ("
                + presenter.formatMoney(t.amount()) + ") akan dihapus permanen."));
        Button cancel = new Button("Batal", e -> dialog.close());
        Button delete = new Button("Hapus");
        delete.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        delete.addClickListener(e -> {
            try {
                finance.deleteTransaction(user.id(), t.id());
                Notices.success(presenter.deletedMessage(t));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notices.error(ex.getMessage());
            }
        });
        dialog.addFooterButtons(cancel, delete);
        dialog.open();
    }

    // ---------- Generate AI ----------
    private void openAiDialog() {
        AppDialog dialog = new AppDialog("Generate transaksi dengan AI", "AI");
        dialog.setWidth("min(640px, 95vw)");

        TextArea prompt = new TextArea("Ceritakan transaksi Anda");
        prompt.setWidthFull();
        prompt.setMinHeight("120px");
        prompt.setPlaceholder("Contoh: Hari ini gajian 5 juta, beli makan siang 25 ribu, bayar kos 800 ribu");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Grid<AiGeneratedTransaction> preview = new Grid<>(AiGeneratedTransaction.class, false);
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(1);
        preview.addColumn(i -> presenter.formatMoney(i.amount())).setHeader("Jumlah").setAutoWidth(true);
        preview.addColumn(i -> i.type().label()).setHeader("Tipe").setAutoWidth(true);
        preview.setHeight("220px");
        preview.setVisible(false);

        List<AiGeneratedTransaction> generated = new java.util.ArrayList<>();
        Button cancel = new Button("Batal", e -> dialog.close());
        Button process = new Button("Proses AI", VaadinIcon.MAGIC.create());
        process.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        Button add = AppDialog.primary("Tambahkan ke catatan");
        add.setEnabled(false);

        process.addClickListener(e -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            process.setEnabled(false);
            add.setEnabled(false);
            progress.setVisible(true);
            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return financeAi.generateTransactions(text);
                        } catch (DomainException ex) {
                            throw new java.util.concurrent.CompletionException(ex);
                        }
                    })
                    .whenComplete((result, error) -> ui.access(() -> {
                        progress.setVisible(false);
                        process.setEnabled(true);
                        if (error != null) {
                            Throwable cause = error.getCause() != null ? error.getCause() : error;
                            Notices.error(cause.getMessage());
                            return;
                        }
                        generated.clear();
                        generated.addAll(result);
                        preview.setItems(generated);
                        preview.setVisible(true);
                        add.setEnabled(true);
                    }));
        });

        add.addClickListener(e -> {
            try {
                int count = financeAi.saveGeneratedTransactions(user.id(), List.copyOf(generated));
                Notices.success(presenter.aiSavedMessage(count));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notices.error(ex.getMessage());
            }
        });

        VerticalLayout body = new VerticalLayout(prompt, progress, preview);
        body.setPadding(false);
        dialog.addContent(body);
        dialog.addFooterButtons(cancel, process, add);
        dialog.open();
    }
}
