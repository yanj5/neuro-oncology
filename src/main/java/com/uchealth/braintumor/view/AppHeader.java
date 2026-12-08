package com.uchealth.braintumor.view;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;

@SuppressWarnings("serial")
public class AppHeader extends HorizontalLayout {

    public AppHeader() {
        addClassName("uc-header");
        setWidthFull();
        setAlignItems(FlexComponent.Alignment.CENTER);

        Image logo = new Image("/images/uc-logo.png", "University of Cincinnati");
        logo.addClassName("uc-logo");

        Span title = new Span("Neuroscience Department");
        title.addClassName("uc-title");
        Span sub = new Span("Brain Tumor Database");
        sub.addClassName("uc-subtitle");
        Div text = new Div(title, sub);
        text.addClassName("uc-header-text");

        RouterLink home = new RouterLink("Home", HomeView.class);
        RouterLink patients = new RouterLink("Patients", PatientView.class);
        RouterLink cpt = new RouterLink("CPT", CPTView.class);
        RouterLink path = new RouterLink("Pathology", PathologyView.class);
        Anchor api = new Anchor("/swagger-ui.html", "API");
        api.setTarget("_blank");
        api.addClassName("uc-api-link");
        
        Div nav = new Div(home, patients, path, cpt, api);
        nav.addClassName("uc-nav");

        add(logo, text, nav);
        expand(text);
    }
}