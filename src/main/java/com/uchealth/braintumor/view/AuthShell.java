package com.uchealth.braintumor.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;

import java.time.LocalDate;

@SuppressWarnings("serial")
public class AuthShell extends Div {

    public AuthShell(Component form) {
        addClassName("auth-shell");

        // header: logo and title, same look as the app header
        Image logo = new Image("/images/uc-logo.png", "University of Cincinnati");
        logo.addClassName("uc-logo");
        
//        Span title = new Span("Brain Tumor Database");
//        title.addClassName("uc-title");
//        Span sub = new Span("University of Cincinnati");
//        sub.addClassName("uc-subtitle");
        
        Span title = new Span("Department of Neurosurgery");
        title.addClassName("uc-title");
        Span sub = new Span("Neuro-Oncology Database");
        sub.addClassName("uc-subtitle");
        
        Div text = new Div(title, sub);
        text.addClassName("uc-header-text");
        Div header = new Div(logo, text);
        header.addClassName("auth-header");

        // left panel: same blue as the app's menu panel
        Div tile = new Div("Neuro-Oncology Database");
        tile.addClassName("uc-drawer-title");
        Paragraph blurb = new Paragraph("Research and clinical data for neurosurgery and neuro-oncology. "
                + "Sign in to continue.");
        blurb.addClassName("auth-blurb");
        Image mini = new Image("/images/neuro-surgery_ai.jpg", "");
        mini.addClassName("uc-drawer-image");
        Div side = new Div(tile, blurb, mini);
        side.addClassName("auth-side");

        // right: the form
        Div main = new Div(form);
        main.addClassName("auth-main");

        Div body = new Div(side, main);
        body.addClassName("auth-body");

        Div footer = new Div("\u00a9 " + LocalDate.now().getYear() + " University of Cincinnati");
        footer.addClassName("auth-footer");

        add(header, body, footer);
    }
}
