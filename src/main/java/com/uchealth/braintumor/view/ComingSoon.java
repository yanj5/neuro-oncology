package com.uchealth.braintumor.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;

@SuppressWarnings("serial")
public class ComingSoon extends Div {
    public ComingSoon(String title) {
        addClassName("coming-soon");
        add(new H1(title),
            VaadinIcon.TOOLS.create(),
            new Paragraph("To be constructed"));
    }
}
