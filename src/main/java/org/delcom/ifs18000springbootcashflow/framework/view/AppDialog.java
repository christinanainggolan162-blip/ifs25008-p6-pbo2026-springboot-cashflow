package org.delcom.ifs18000springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** Dialog standar: header biru primer (#2563EB), footer abu-abu (#F3F4F6) dengan tombol rata kanan. */
public class AppDialog extends Dialog {
    private final HorizontalLayout footerBar = new HorizontalLayout();

    public AppDialog(String title, String badge) {
        addClassName("cf-dialog");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setCloseOnOutsideClick(false);

        Div header = new Div();
        header.addClassName("cf-dialog-header");
        Span titleSpan = new Span(title);
        titleSpan.addClassName("cf-dialog-title");
        header.add(titleSpan);
        if (badge != null && !badge.isBlank()) {
            Span b = new Span(badge);
            b.addClassName("cf-dialog-badge");
            header.add(b);
        }
        getHeader().add(header);

        footerBar.addClassName("cf-dialog-footer");
        footerBar.setWidthFull();
        footerBar.setJustifyContentMode(com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode.END);
        getFooter().add(footerBar);
    }

    public AppDialog(String title) {
        this(title, null);
    }

    public void addFooterButtons(Button... buttons) {
        footerBar.add(buttons);
    }

    public void addContent(Component... components) {
        add(components);
    }

    public static Button primary(String text) {
        Button b = new Button(text);
        b.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return b;
    }
}
