package org.delcom.ifs18000springbootcashflow.framework.view;

import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs18000springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs18000springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        addClassName("login-wrapper");

        TextField username = new TextField("Username");
        username.setWidthFull();
        username.setAutofocus(true);
        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        setNativeInputId(username, "login-username");
        setNativeInputId(password, "login-password");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            progress.setVisible(true);
            submit.setEnabled(false);
            try {
                User user = auth.login(username.getValue(), password.getValue());
                AuthSession.login(user);
                UI.getCurrent().navigate("");
            } catch (DomainException ex) {
                Notices.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                submit.setEnabled(true);
            }
        });

        H2 title = new H2("Cashflow");
        Paragraph subtitle = new Paragraph("Masuk untuk mengelola catatan keuangan Anda");
        subtitle.addClassName("muted");
        Div links = new Div(new com.vaadin.flow.component.html.Span("Belum punya akun? "),
                new RouterLink("Daftar", RegisterView.class));

        PageCard card = new PageCard(null, title, subtitle, username, password, progress, submit, links);
        card.addClassName("auth-card");
        add(card);
    }

    /** Menempelkan ID ke <input> native (bukan ke wrapper web component) untuk pengujian/otomasi. */
    static void setNativeInputId(com.vaadin.flow.component.Component field, String id) {
        field.addAttachListener(e -> field.getElement().executeJs(
                "const f=this; const set=()=>{ if(f.inputElement){ f.inputElement.id=$0; } else { setTimeout(set,50); } }; set();",
                id));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) {
            event.forwardTo(FinanceView.class);
        }
    }
}
