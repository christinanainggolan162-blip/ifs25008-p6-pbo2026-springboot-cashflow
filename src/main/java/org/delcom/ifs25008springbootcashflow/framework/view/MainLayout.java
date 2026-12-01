package org.delcom.ifs25008springbootcashflow.framework.view;

import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25008springbootcashflow.framework.auth.AuthSession;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Aside;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;

/**
 * Layout aplikasi: sidebar, menu avatar (Profil / Keluar), dan guard login global.
 *
 * Struktur aksesibilitas: navbar = <header> (banner) berisi judul halaman <h1>,
 * drawer = <aside>, isi halaman = landmark "main".
 */
public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private Integer builtForUserId;
    private final java.util.List<com.vaadin.flow.component.Component> chrome = new java.util.ArrayList<>();
    private final H1 viewTitle = new H1();

    public MainLayout(IUserRepository users) {
        this.users = users;
        setPrimarySection(Section.DRAWER);
        viewTitle.addClassName("app-view-title");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(users);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!user.id().equals(builtForUserId)) {
            build(user);
            builtForUserId = user.id();
        }
    }

    private void build(User user) {
        chrome.forEach(this::remove);
        chrome.clear();

        Span brand = new Span("Cashflow");
        brand.addClassName("app-brand");

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Transaksi", FinanceView.class, VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }
        Aside drawer = new Aside(brand, nav);
        addToDrawer(drawer);
        chrome.add(drawer);

        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null && !user.photoPath().isBlank()) {
            avatar.setImage("/" + user.photoPath());
        }
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        var item = menu.addItem(avatar);
        item.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        item.getSubMenu().addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("/login");
        });

        Span name = new Span(user.fullName() + (user.isAdmin() ? " (Admin)" : ""));
        name.addClassName("app-username");
        DrawerToggle toggle = new DrawerToggle();
        Header bar = new Header(toggle, viewTitle, name, menu);
        bar.addClassName("app-navbar");
        addToNavbar(bar);
        chrome.add(bar);
    }

    /** Isi halaman = landmark "main"; judul halaman (h1) di navbar mengikuti @PageTitle view. */
    @Override
    public void showRouterLayoutContent(HasElement content) {
        if (content != null) {
            content.getElement().setAttribute("role", "main");
            viewTitle.setText(titleOf(content));
        }
        super.showRouterLayoutContent(content);
    }

    static String titleOf(HasElement content) {
        PageTitle title = content.getClass().getAnnotation(PageTitle.class);
        if (title == null || title.value().isBlank()) {
            return "Cashflow";
        }
        String value = title.value();
        int sep = value.indexOf(" | ");
        return sep > 0 ? value.substring(0, sep) : value;
    }
}