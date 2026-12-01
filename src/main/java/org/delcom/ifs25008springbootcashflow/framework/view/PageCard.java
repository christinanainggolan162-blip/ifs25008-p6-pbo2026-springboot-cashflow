package org.delcom.ifs25008springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;

/** Kartu konten halaman. */
public class PageCard extends Div {
    public PageCard() {
        addClassName("page-card");
    }

    public PageCard(String title, Component... content) {
        this();
        if (title != null && !title.isBlank()) {
            H2 heading = new H2(title);
            heading.addClassName("page-card-title");
            add(heading);
        }
        add(content);
    }
}