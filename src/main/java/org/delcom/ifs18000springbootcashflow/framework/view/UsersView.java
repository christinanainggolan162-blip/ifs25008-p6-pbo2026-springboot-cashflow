package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Daftar semua pengguna (khusus ADMIN). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Cashflow")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final UserUseCase userUseCase;
    private final IUserRepository users;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UsersView(UserUseCase userUseCase, IUserRepository users) {
        this.userUseCase = userUseCase;
        this.users = users;
        setSizeFull();
        setPadding(true);

        GridStyles.apply(grid);
        grid.addColumn(User::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::username).setHeader("Username").setSortable(true).setAutoWidth(true);
        grid.addColumn(User::fullName).setHeader("Nama lengkap").setSortable(true).setFlexGrow(1);
        grid.addColumn(u -> u.role().name()).setHeader("Role").setSortable(true).setAutoWidth(true);
        grid.addComponentColumn(u -> {
            Button b = new Button("Lihat transaksi", e -> UI.getCurrent().navigate("user-transactions",
                    QueryParameters.simple(Map.of("userId", String.valueOf(u.id())))));
            b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            return b;
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);

        add(new PageCard("Daftar Pengguna"), grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User current = AuthSession.currentUser(users);
        if (current == null) {
            event.forwardTo(LoginView.class);
        } else if (!current.isAdmin()) {
            event.forwardTo(FinanceView.class);
        }
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        try {
            grid.setItems(userUseCase.listUsers());
        } catch (DomainException e) {
            Notices.error(e.getMessage());
        }
    }
}
