package com.uchealth.braintumor.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.time.LocalDate;

@SuppressWarnings("serial")
public class AppFooter extends HorizontalLayout {

    public AppFooter() {
        addClassName("uc-footer");
        setWidthFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        getStyle().set("flex-shrink", "0");      // never squeezed out by a full-height grid

        Span left = new Span("\u00a9 " + LocalDate.now().getYear() + " University of Cincinnati");
        Span right = new Span("Brain Tumor Database \u00b7 De-identified research data");

        add(new Div(left), new Div(right));
    }
}
