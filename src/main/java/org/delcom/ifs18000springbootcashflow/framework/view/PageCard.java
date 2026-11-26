package org.delcom.ifs18000springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;

/** Kartu konten halaman. */
public class PageCard extends Div {
    public PageCard() {
        addClassName("page-card");
    }

    public PageCard(String title, Component... content) {
        this();
        if (title != null && !title.isBlank()) {
            H3 heading = new H3(title);
            heading.addClassName("page-card-title");
            add(heading);
        }
        add(content);
    }
}
