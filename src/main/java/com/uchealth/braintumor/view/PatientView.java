package com.uchealth.braintumor.view;

import com.uchealth.braintumor.model.CPT;
import com.uchealth.braintumor.model.Patient;
import com.uchealth.braintumor.service.DiagnosisPathologyService;
import com.uchealth.braintumor.service.PatientService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
//import com.vaadin.flow.router.RouterLink;

import jakarta.annotation.security.PermitAll;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

//import com.uchealth.braintumor.view.AppHeader;

@Route(value = "patient", layout = MainLayout.class)
@PageTitle("Patients")
@PermitAll
@SuppressWarnings("serial")
public class PatientView extends VerticalLayout {

    private final PatientService patientService;
    private final DiagnosisPathologyService pathologyService;
    
    LocalDate min = LocalDate.of(1920, 1, 1);
    LocalDate max = LocalDate.now();
    
    private final TextField name = new TextField("Name contains");
    private final DatePicker dobAfter = new DatePicker("Born after");
    private final DatePicker dobBefore = new DatePicker("Born before");
    private final Checkbox died = new Checkbox("Died only");
    private final IntegerField cptCode = new IntegerField("CPT code");
    
    private final Grid<Patient> grid = new Grid<>(Patient.class, false);
    private final Pager<Patient> pager = new Pager<>(grid);
    private final Span count = new Span();

    public PatientView(PatientService patientService, DiagnosisPathologyService pathologyService) {
        this.patientService = patientService;
        this.pathologyService = pathologyService;
        setSizeFull();
        addClassName("compact");

        name.setPrefixComponent(VaadinIcon.SEARCH.create());
        name.setClearButtonVisible(true);
        name.setValueChangeMode(ValueChangeMode.LAZY);
        name.setValueChangeTimeout(400);
        dobAfter.setClearButtonVisible(true);
        dobBefore.setClearButtonVisible(true);
        
        dobAfter.setMin(min);
        dobAfter.setMax(max);
        dobBefore.setMin(min);
        dobBefore.setMax(max);
        
        cptCode.setClearButtonVisible(true);
        cptCode.setStepButtonsVisible(false);       // no +/- arrows
        cptCode.setMin(0);
        cptCode.setWidth("9rem");
        cptCode.addKeyDownListener(Key.ENTER, e -> load());

        Button search = new Button("Search", e -> load());
        search.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clear = new Button("Clear", e -> {
            name.clear(); cptCode.clear(); dobAfter.clear(); dobBefore.clear(); died.clear();
            load();
        });

        name.addValueChangeListener(e -> load());

        FlexLayout bar = new FlexLayout(name, cptCode, dobAfter, dobBefore, died, search, clear);
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.setAlignItems(Alignment.END);
        bar.getStyle().set("gap", "1rem");
        
        //Look.page(this); 
        Look.grid(grid);
        
//        Grid.Column<Patient> idColumn = grid.addComponentColumn(p ->
//        		LinkCell.of(String.valueOf(p.getId()), () -> openPathology(p)))
//        		.setHeader("ID")
//        		.setComparator(Comparator.comparing(Patient::getId))
//        		.setAutoWidth(true).setFlexGrow(0);
        
//        grid.addComponentColumn(p -> {
//            var link = LinkCell.of(String.valueOf(p.getId()), () -> openPathology(p));  // keep your existing click action
//            com.vaadin.flow.component.shared.Tooltip.forComponent(link).withText("Pathology Details");
//            return link;
//        })
//        .setHeader("ID")
//        .setSortable(true);
        
        Grid.Column<Patient> idColumn = grid.addComponentColumn(p -> {
            var link = LinkCell.of(String.valueOf(p.getId()), () -> openPathology(p));
            Tooltip.forComponent(link).withText("Pathology Details")
            .withPosition(Tooltip.TooltipPosition.TOP);
            return link;
        })
        .setHeader("ID")
        .setComparator(Comparator.comparing(Patient::getId))
        .setAutoWidth(true)
        .setFlexGrow(0);

        // ASSUMED getters: adjust to your Patient model
        //grid.addColumn(Patient::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        //grid.addColumn(Patient::getGender).setHeader("Gender").setSortable(true).setAutoWidth(true);
        grid.addColumn(p -> genderCode(p.getGender()))
        	.setHeader("Gender")
        	.setComparator(Comparator.comparing(p -> genderCode(p.getGender())))
        	.setAutoWidth(true);
        //grid.addColumn(Patient::getName).setHeader("Name").setSortable(true).setFlexGrow(1);
        grid.addColumn(p -> Objects.toString(p.getName(), "N/A")).setHeader("Name").setAutoWidth(true);
//        grid.addColumn(p -> p.getCptCodes().stream()
//            .map(String::valueOf)
//            .collect(Collectors.joining(", ")))
//            .setHeader("CPT codes").setFlexGrow(1);
        grid.addComponentColumn(this::cptChips)
        .setHeader("CPT codes")
        .setFlexGrow(1);
        
        grid.addColumn(Patient::getDob).setHeader("Date of birth").setSortable(true).setAutoWidth(true);
        grid.addColumn(Patient::getRace).setHeader("Race").setSortable(true).setAutoWidth(true);
        grid.addColumn(p -> Objects.toString(p.getKpsScore(), "")).setHeader("KPS Score").setAutoWidth(true);
        grid.addColumn(p -> Objects.toString(p.getAgeFirstDiagnosis(), "")).setHeader("Age First Diagnosis").setAutoWidth(true);   
        grid.addColumn(Patient::getLastFollowUpDate).setHeader("Last Visit").setSortable(true).setAutoWidth(true);
        grid.addColumn(Patient::getVitalStatus).setHeader("Vital Status").setSortable(true).setAutoWidth(true);
        grid.addColumn(p -> Objects.toString(p.getDeathDate(), "")).setHeader("Died").setAutoWidth(true);
        
        Look.resizable(grid);
//        grid.addComponentColumn(p -> {
//            Button link = new Button("Pathology", e ->
//                new PathologyDialog(p.getId(), 
//                        pathologyService.getByPatientId(p.getId())).open());double
//            link.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
//            return link;
//        }).setHeader("Details").setAutoWidth(true).setFlexGrow(0);
//        Grid.Column<Patient> idColumn = grid.addComponentColumn(p -> {
//            Button link = new Button(String.valueOf(p.getId()), e -> openPathology(p));
//            link.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
//            return link;
//        }).setHeader("ID")
//          .setComparator(Comparator.comparing(Patient::getId))   // keeps the column sortable
//          .setAutoWidth(true).setFlexGrow(0);
        
        grid.addItemDoubleClickListener(e -> {
            if (e.getColumn() != idColumn) openPathology(e.getItem());
        });
        
        grid.setSizeFull();

        //add(new RouterLink("← Home", HomeView.class), new H1("Patients"), bar, count, grid);
        //add(new AppHeader(), new H1("Patients"), bar, count, grid, pager, new AppFooter());
        add(new H1("Patients"), bar, count, grid, pager);
        load();
    }

    /** Runs each active filter through its service method and keeps patients that match all of them. */
    private void load() {
        String term = name.getValue() == null ? "" : name.getValue().trim();
        List<List<Patient>> results = new java.util.ArrayList<>();

        if (!term.isEmpty())          results.add(patientService.searchByNameContaining(term));
        if (dobBefore.getValue() != null) results.add(patientService.getPatientDOBBefore(dobBefore.getValue()));
        if (dobAfter.getValue() != null)  results.add(patientService.getPatientDOBAfter(dobAfter.getValue()));
        if (died.getValue())          results.add(patientService.getPatientDied());
        if (cptCode.getValue() != null) results.add(patientService.getByCptCode(cptCode.getValue()));

        List<Patient> rows;
        if (results.isEmpty()) {
            rows = patientService.getAll();                         // ASSUMED: no filters -> all patients
        } else {
            rows = results.get(0);
            for (int i = 1; i < results.size(); i++) {
                Set<Object> ids = results.get(i).stream()
                        .map(Patient::getId).collect(Collectors.toCollection(HashSet::new));
                rows = rows.stream().filter(p -> ids.contains(p.getId())).toList();
            }
        }
        //grid.setItems(rows);
        pager.setItems(rows);
        count.setText(rows.size() + (rows.size() == 1 ? " patient" : " patients"));
    }
    
    private void openPathology(Patient p) {
        new PathologyDialog(p.getId(), pathologyService.getByPatientId(p.getId())).open();
    }
    
    private static String genderCode(String gender) {
        if (gender == null) return "";
        return switch (gender.trim().toLowerCase()) {
            case "male"   -> "M";
            case "female" -> "F";
            default       -> gender;     // anything else is shown as-is
        };
    }
    
    private Div cptChips(Patient p) {                 // use your real patient class name
        Div box = new Div();
        box.addClassName("cpt-codes");

        List<CPT> cpts = p.getCpts();
        if (cpts != null) {
            for (CPT c : cpts) {
                Span code = new Span(String.valueOf(c.getCptCode()));
                code.addClassName("cpt-code");
//                code.getElement().setAttribute("title",
//                        Objects.toString(c.getEpicDescription(), "No description"));
                Tooltip.forComponent(code)
                .withText(Objects.toString(c.getEpicDescription(), "No description"))
                .withPosition(Tooltip.TooltipPosition.TOP);      // shows above the code
                
                box.add(code);
            }
        }
        return box;
    }
}
