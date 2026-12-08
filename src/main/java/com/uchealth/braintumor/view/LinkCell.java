package com.uchealth.braintumor.view;

import com.vaadin.flow.component.html.Span;

public final class LinkCell {
    private LinkCell() {}

    public static Span of(String text, Runnable onClick) {
        Span link = new Span(text);
        link.getElement().setAttribute("role", "link");
        link.getElement().setAttribute("tabindex", "0");
        link.getStyle()
            .set("color", "var(--lumo-primary-text-color)")
            .set("text-decoration", "underline")
            .set("cursor", "pointer");
        link.addClickListener(e -> onClick.run());
        return link;
    }
}
