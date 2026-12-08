package com.uchealth.braintumor.view;

import com.uchealth.braintumor.service.ClassifierService;
import com.uchealth.braintumor.service.PatientService;
import com.uchealth.braintumor.service.SimilarPatientService;
import com.uchealth.braintumor.service.SimilarPatientService.Result;
import com.uchealth.braintumor.security.Roles;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

//import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

@Route(value = "predictive-analytics", layout = MainLayout.class)
@PageTitle("Predictive Analytics")
//@PermitAll
@RolesAllowed({Roles.ADMIN, Roles.RESEARCHER, Roles.PHYSICIAN})
@SuppressWarnings("serial")
public class PredictiveAnalyticsView extends VerticalLayout {

    private final SimilarPatientService service;
    private final PatientService patientService;
    private final ClassifierService classifier;

    private final IntegerField age = new IntegerField("Age at diagnosis");
    private final ComboBox<String> histology = new ComboBox<>("Histological class");
    private final ComboBox<String> grade = new ComboBox<>("WHO grade");
    private final ComboBox<String> idh = new ComboBox<>("IDH status");
    private final ComboBox<String> mgmt = new ComboBox<>("MGMT status");
    private final ComboBox<String> location = new ComboBox<>("Tumor location");
    private final NumberField ki67 = new NumberField("Ki-67 (%)");
    private final NumberField size = new NumberField("Max size (cm)");
    private final Select<Integer> topK = new Select<>();
    private final Grid<Result> grid = new Grid<>(Result.class, false);
    private final Div summary = new Div();

    public PredictiveAnalyticsView(SimilarPatientService service, PatientService patientService,
            ClassifierService classifier) {
        this.service = service;
        this.patientService = patientService;
        this.classifier = classifier;
        addClassName("compact");

        Div banner = new Div("Demo only. Results come from de-identified sample data and are not "
                + "medical advice or a clinical prediction.");
        banner.addClassName("pred-banner");

        // inputs
        var options = service.options();
        histology.setItems(options.histology());
        grade.setItems(options.grade());
        idh.setItems(options.idh());
        mgmt.setItems(options.mgmt());
        location.setItems(options.location());
        for (ComboBox<String> c : List.of(histology, grade, idh, mgmt, location)) {
            c.setClearButtonVisible(true);
            c.setWidthFull();
        }
        age.setMin(0); age.setMax(110); age.setClearButtonVisible(true);
        ki67.setMin(0); ki67.setMax(100); ki67.setClearButtonVisible(true);
        size.setMin(0); size.setMax(15); size.setStep(0.1); size.setClearButtonVisible(true);

        topK.setLabel("Show top");
        topK.setItems(5, 10, 20);
        topK.setValue(5);

        FormLayout form = new FormLayout(histology, grade, idh, mgmt, location, age, ki67, size, topK);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("900px", 4));

        Button find = new Button("Find similar patients", e -> run());
        find.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clear = new Button("Clear", e -> clearAll());

        // results
        summary.addClassName("pred-summary");
        summary.setVisible(false);

        Look.grid(grid);
        
        grid.addComponentColumn(r -> LinkCell.of(String.valueOf(r.patientId()), () -> openPatient(r.patientId())))
            .setHeader("Patient").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(r -> Math.round(r.similarity() * 100) + "%").setHeader("Match").setAutoWidth(true);
        grid.addColumn(r -> r.age() == null ? "" : String.valueOf(r.age())).setHeader("Age").setAutoWidth(true);
        grid.addColumn(Result::gender).setHeader("Gender").setAutoWidth(true);
        grid.addColumn(Result::histology).setHeader("Histological class").setFlexGrow(1);
        grid.addColumn(Result::grade).setHeader("Grade").setAutoWidth(true);
        grid.addColumn(Result::idh).setHeader("IDH").setAutoWidth(true);
        grid.addColumn(Result::mgmt).setHeader("MGMT").setAutoWidth(true);
        grid.addColumn(Result::location).setHeader("Location").setFlexGrow(1);
        grid.addColumn(r -> String.format("%.1f", r.ki67())).setHeader("Ki-67").setAutoWidth(true);
        grid.addColumn(r -> String.format("%.1f", r.sizeCm())).setHeader("Size (cm)").setAutoWidth(true);
        grid.addColumn(r -> r.deceased() ? "Deceased" : "Alive").setHeader("Outcome").setAutoWidth(true);
        
        Look.resizable(grid);
        
        grid.setAllRowsVisible(true);

//        add(new H1("Predictive Analytics"), new H1("Similar-patient finder") {{
//                getStyle().set("font-size", "1.05rem"); }},
//            banner, form, new com.vaadin.flow.component.orderedlayout.HorizontalLayout(find, clear),
//            summary, grid);
        
        add(new H1("Predictive Analytics"), banner,
                section("1. Tumor grade / type classifier", new ClassifierPanel(classifier)),
                section("2. Similar-patient finder",
                        form, new HorizontalLayout(find, clear), summary, grid));
    }

    private void run() {
        var q = new SimilarPatientService.Query(age.getValue(), histology.getValue(), grade.getValue(),
                idh.getValue(), mgmt.getValue(), location.getValue(), ki67.getValue(), size.getValue());
        if (q.isEmpty()) {
            Notification.show("Enter at least one value to compare.", 3000, Notification.Position.MIDDLE);
            return;
        }
        List<Result> rows = service.findSimilar(q, topK.getValue());
        grid.setItems(rows);

        if (rows.isEmpty()) {
            summary.setText("No matching patients found.");
        } else {
            long dead = rows.stream().filter(Result::deceased).count();
            summary.setText("Among the " + rows.size() + " most similar patients: "
                    + dead + " deceased, " + (rows.size() - dead) + " alive ("
                    + Math.round(100.0 * dead / rows.size()) + "% deceased). "
                    + "Best match: " + Math.round(rows.get(0).similarity() * 100) + "%.");
        }
        summary.setVisible(true);
    }

    private void clearAll() {
        for (ComboBox<String> c : List.of(histology, grade, idh, mgmt, location)) c.clear();
        age.clear(); ki67.clear(); size.clear(); topK.setValue(5);
        grid.setItems(List.of());
        summary.setVisible(false);
    }

    private void openPatient(int patientId) {
        new PatientDialog(patientId, patientService.getByIdWithCpts(patientId)).open();
    }
    
    private static Div section(String title, Component... content) {
        Div box = new Div();
        box.addClassName("pred-card");
        box.add(new H2(title));
        box.add(content);
        return box;
    }
}