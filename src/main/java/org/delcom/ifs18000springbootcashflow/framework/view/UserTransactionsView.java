package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs18000springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Transaksi milik user lain, read-only (khusus ADMIN). Parameter: ?userId=. */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends VerticalLayout implements BeforeEnterObserver {
    private final FinanceUseCase finance;
    private final UserUseCase userUseCase;
    private final IUserRepository users;
    private final SummaryCards summary;
    private final TransactionGrid grid;
    private final H3 title = new H3("Transaksi Pengguna");

    public UserTransactionsView(FinanceUseCase finance, UserUseCase userUseCase,
                                FinancePresenter presenter, IUserRepository users) {
        this.finance = finance;
        this.userUseCase = userUseCase;
        this.users = users;
        setSizeFull();
        setPadding(true);

        summary = new SummaryCards(presenter);
        grid = new TransactionGrid(presenter, null); // null = tanpa kolom hapus (read-only)

        Button back = new Button("Kembali", VaadinIcon.ARROW_LEFT.create());
        back.addClickListener(e -> UI.getCurrent().navigate(UsersView.class));
        HorizontalLayout head = new HorizontalLayout(back, title);
        head.setDefaultVerticalComponentAlignment(Alignment.CENTER);

        add(head, summary, grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User current = AuthSession.currentUser(users);
        if (current == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!current.isAdmin()) {
            event.forwardTo(FinanceView.class);
            return;
        }
        int userId;
        try {
            userId = Integer.parseInt(event.getLocation().getQueryParameters()
                    .getSingleParameter("userId").orElse(""));
        } catch (NumberFormatException e) {
            event.forwardTo(UsersView.class);
            return;
        }
        try {
            User target = userUseCase.getUser(userId);
            title.setText("Transaksi: " + target.fullName() + " (@" + target.username() + ") - hanya lihat");
            grid.setItems(finance.listTransactions(userId));
            summary.update(finance.getBalance(userId));
        } catch (DomainException e) {
            Notices.error(e.getMessage());
            event.forwardTo(UsersView.class);
        }
    }
}
