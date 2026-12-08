package com.uchealth.braintumor.view;

import com.uchealth.braintumor.service.CPTService;
import com.uchealth.braintumor.service.PatientService;
import com.uchealth.braintumor.service.DiagnosisPathologyService;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
//import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.OrderedList;
//import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
//import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Brain Tumor Database")
@PermitAll
@SuppressWarnings("serial")
public class HomeView extends VerticalLayout {

    public HomeView(CPTService cptService, PatientService patientService, DiagnosisPathologyService pathologyService) {
        setPadding(true);
        setSizeFull();
        addClassName("compact");
        //add(new AppHeader(), new H1("Brain Tumor Database"));
//        add(new H1("Home"));

//        FlexLayout cards = new FlexLayout(
//                card("CPT codes", "Procedure codes and descriptions", CPTView.class),
//                card("Patients", "Patient records", PatientView.class),
//                card("Pathology", "Pathology results", PathologyView.class),
//                apiCard("API documentation", "Swagger UI for the REST services", "/swagger-ui.html"));
//        cards.setFlexWrap(FlexLayout.FlexWrap.WRAP);
//        cards.getStyle().set("gap", "1rem");
//        add(cards);
        
        Image hero = new Image("/images/neuro-surgery.jpg", "Neurosurgery illustration");
        hero.addClassName("home-hero");
        add(hero);
        
        Div cards = new Div(
//                card("CPT codes", "Procedure codes and descriptions", CPTView.class),
//                card("Patients", "Patient records", PatientView.class),
//                card("Pathology", "Pathology results", PathologyView.class),
//                apiCard("API documentation", "Swagger UI for the REST services", "/swagger-ui.html")
                
                card("CPT codes", "Procedure codes and descriptions", CPTView.class, cptService.getCount()),
                card("Patients", "Patient records", PatientView.class, patientService.getAll().size()),
                card("Pathology", "Pathology results", PathologyView.class, pathologyService.getAll().size()),
                apiCard("API documentation", "Swagger UI for the REST services", "/swagger-ui.html"));
        
        cards.addClassName("home-cards");
        add(cards);

        add(section("Implementation considerations",
            item("First phase database should be in UC side with de-identification data for PHI."),
            item("Tables for research and operation are combined to have a uniform schema."),
            item("Need to add tables/columns for research access logs."),
            item("Database structure should be refactored with requirement updates and environment changes (clouds, AI, etc.)"),
            item("After setting up the database and filling in data, build REST for data retrieval for research, mainly GET REST services, and some POST services to update records in our own database."),
            item("Backend will be built using Java/Spring/Spring Boot."),
            item("Build doctor decision automation process:",
                "Agent or prompt engineering with Python;",
                "LLM training with our own data to develop a specific intellibot;",
                "Our own ML algorithms for intelligent decisions, bridging research group\u2019s achievements"),
            item("Build UI for internal users (data entry, physicians for smart decisions) and limited external users (patient, etc.)"),
            item("UI tools will be either React JS or simply Java world templates. Will follow mobile-first approach.")));

        add(section("API security considerations",
            item("REST APIs can be divided into two categories:",
                "for internal UI use",
                "for external users (UC, UC Health, patients, co-service providers, etc.)"),
            item("For regular UI usage, extra security setting may not be needed."),
            item("OAUTH2 / Role based authentication and authorization will be needed for privacy and PHI data protection. API gateway (from Azure or local implementation), "
            		+ "security federation (UC, UC Health, third-party systems are independent security providers and can be integrated into our application security configurations), security tokens, JWT, etc. will be employed.")));
    
        //add(new AppFooter());
    }

    /** One list entry, with optional nested bullet points. */
    private static ListItem item(String text, String... subItems) {
        ListItem li = new ListItem(text);
        if (subItems.length > 0) {
            UnorderedList sub = new UnorderedList();
            for (String s : subItems) {
                sub.add(new ListItem(s));
            }
            li.add(sub);
        }
        return li;
    }

    private static Div section(String title, ListItem... items) {
        Div box = new Div(new H2(title), new OrderedList(items));
        box.addClassName("info-section");
        return box;
    }

    private RouterLink card(String title, String text, Class<? extends Component> target, long count) {
        RouterLink link = new RouterLink(target);
        link.add(cardBody(title, text, count));
        link.addClassName("home-card");
        link.getStyle()
            .set("background", "white")
            .set("display", "block")
            .set("padding", "1.25rem")
            .set("border", "1px solid var(--lumo-contrast-20pct)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("text-decoration", "none")
            .set("color", "var(--lumo-body-text-color)");
        return link;
    }
    
    private Anchor apiCard(String title, String text, String href) {
        Anchor link = new Anchor(href);
        link.setTarget("_blank");
        link.add(cardBody(title, text, null));
        link.addClassName("home-card");
        link.getStyle()
            .set("background", "white")
            .set("display", "block")
            .set("padding", "1.25rem")
            .set("border", "1px solid var(--lumo-contrast-20pct)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("text-decoration", "none")
            .set("color", "var(--lumo-body-text-color)");
        return link;
    }
    
//    private static Div cardBody(String title, String text) {
//        Div t = new Div(title);
//        t.addClassName("home-card-title");
//        Div d = new Div(text);
//        d.addClassName("home-card-text");
//        return new Div(t, d);
//    }
    
    private static Div cardBody(String title, String text, Long count) {
        Div t = new Div(title);
        t.addClassName("home-card-title");
        Div d = new Div(text);
        d.addClassName("home-card-text");
        Div body = new Div(t, d);
        if (count != null) {
            Div c = new Div(String.format("%,d record%s", count, count == 1 ? "" : "s"));
            c.addClassName("home-card-count");
            body.add(c);
        }
        return body;
    }
}