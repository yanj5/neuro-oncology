package com.uchealth.braintumor.view;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.uchealth.braintumor.model.Patient;
import com.uchealth.braintumor.security.Roles;
import com.uchealth.braintumor.service.PatientService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import jakarta.annotation.security.RolesAllowed;

@Route(value = "ai-search", layout = MainLayout.class)
@PageTitle("AI Search")
@RolesAllowed({Roles.ADMIN, Roles.RESEARCHER, Roles.PHYSICIAN})
@SuppressWarnings("serial")
public class AISearchView extends VerticalLayout {

    private static final Pattern YEAR   = Pattern.compile("\\b(19|20)\\d{2}\\b");
    private static final Pattern CPT    = Pattern.compile("\\bcpt\\s*(?:code)?\\s*(\\d{4,6})\\b");
    private static final Pattern NAME   = Pattern.compile("\\b(?:named|name|called)\\s+([a-z'\\-]+)");

    private final PatientService patients;
    private final TextField query = new TextField();
    private final Div interpreted = new Div();
    private final Span count = new Span();
    private final Grid<Patient> grid = new Grid<>(Patient.class, false);

    public AISearchView(PatientService patients) {
        this.patients = patients;
        addClassName("compact"); 
        setSizeFull();

        query.setPlaceholder("e.g. female patients who died, born before 1960 with cpt 61510");
        query.setPrefixComponent(VaadinIcon.MAGIC.create());
        query.setClearButtonVisible(true);
        query.setWidth("46rem");
        query.setMaxWidth("100%");
        query.addKeyDownListener(com.vaadin.flow.component.Key.ENTER, e -> run());

        Button go = new Button("Search", VaadinIcon.SEARCH.create(), e -> run());
        go.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout bar = new HorizontalLayout(query, go);
        bar.setAlignItems(Alignment.END);

        interpreted.addClassName("pred-note");

        Look.grid(grid);
        grid.addColumn(Patient::getId).setHeader("ID").setSortable(true);
        grid.addColumn(Patient::getGender).setHeader("Gender").setSortable(true);
        grid.addColumn(p -> p.getDeathDate() == null ? "" : p.getDeathDate().toString())
            .setHeader("Died").setSortable(true);
        // TODO: copy the Name and Date of birth columns from PatientView so they match your getters
        Look.resizable(grid);
        grid.setSizeFull();

        add(new H1("AI Search"), bar, interpreted, count, grid);
    }

    private void run() {
        String q = query.getValue() == null ? "" : query.getValue().trim().toLowerCase();
        if (q.isEmpty()) { return; }

        List<String> understood = new ArrayList<>();
        List<Set<Integer>> filters = new ArrayList<>();

        if (q.matches(".*\\b(died|dead|deceased|death)\\b.*")) {
            filters.add(ids(patients.getPatientDied()));
            understood.add("deceased");
        }
        Matcher m = CPT.matcher(q);
        if (m.find()) {
            filters.add(ids(patients.getByCptCode(Integer.parseInt(m.group(1)))));
            understood.add("CPT " + m.group(1));
        }
        Matcher y = YEAR.matcher(q);
        if (y.find()) {
            LocalDate d = LocalDate.of(Integer.parseInt(y.group()), 1, 1);
            if (q.matches(".*\\b(after|since)\\b.*")) {
                filters.add(ids(patients.getPatientDOBAfter(d)));
                understood.add("born after " + y.group());
            } else if (q.matches(".*\\b(before|until|prior)\\b.*")) {
                filters.add(ids(patients.getPatientDOBBefore(d)));
                understood.add("born before " + y.group());
            }
        }
        Matcher n = NAME.matcher(q);
        if (n.find()) {
            filters.add(ids(patients.searchByNameContaining(n.group(1))));
            understood.add("name contains \"" + n.group(1) + "\"");
        }

        List<Patient> base = patients.getAll();
        String gender = q.matches(".*\\b(female|woman|women)\\b.*") ? "F"
                      : q.matches(".*\\b(male|man|men)\\b.*") ? "M" : null;
        if (gender != null) {
            understood.add(gender.equals("F") ? "female" : "male");
        }

        List<Patient> result = base.stream()
            .filter(p -> filters.stream().allMatch(f -> f.contains(p.getId())))
            .filter(p -> gender == null || (p.getGender() != null
                    && p.getGender().toUpperCase().startsWith(gender)))
            .toList();

        interpreted.setText(understood.isEmpty()
            ? "I couldn't find any filters in that. Try words like died, male, female, born before 1960, cpt 61510, named smith."
            : "Understood as: " + String.join(" + ", understood));
        grid.setItems(result);
        count.setText(result.size() + (result.size() == 1 ? " patient" : " patients"));
    }

    private static Set<Integer> ids(List<Patient> list) {
        return list.stream().map(p -> p.getId()).collect(Collectors.toSet());
    }
}
