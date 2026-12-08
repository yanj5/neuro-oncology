package com.uchealth.braintumor.view;

import com.uchealth.braintumor.model.DiagnosisPathology;
import com.uchealth.braintumor.service.DiagnosisPathologyService;
import com.uchealth.braintumor.service.PatientService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
//import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
//import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
//import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
//import com.vaadin.flow.component.textfield.TextField;
//import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
//import com.vaadin.flow.router.RouterLink;

import jakarta.annotation.security.PermitAll;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Route(value = "pathology", layout = MainLayout.class)
@PageTitle("Pathology")
@PermitAll
@SuppressWarnings("serial")
public class PathologyView extends VerticalLayout {

    private final DiagnosisPathologyService pathologyService;
    private final PatientService patientService;
    
    private final DatePicker diagnosisAfter = new DatePicker("Diagnosis after");
    private final DatePicker diagnosisBefore = new DatePicker("Diagnosis before");
    private final Grid<DiagnosisPathology> grid = new Grid<>(DiagnosisPathology.class, false);
    private final Pager<DiagnosisPathology> pager = new Pager<>(grid);
    private final Span count = new Span();

    public PathologyView(DiagnosisPathologyService pathologyService, PatientService patientService) {
        this.pathologyService = pathologyService;
        this.patientService = patientService;
        setSizeFull();
        addClassName("compact"); 

        diagnosisAfter.setClearButtonVisible(true);
        diagnosisBefore.setClearButtonVisible(true);

        Button search = new Button("Search", e -> load());
        search.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clear = new Button("Clear", e -> {
        	diagnosisAfter.clear(); diagnosisBefore.clear();
            load();
        });

        FlexLayout bar = new FlexLayout(diagnosisAfter, diagnosisBefore, search, clear);
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.setAlignItems(Alignment.END);
        bar.getStyle().set("gap", "1rem");
        
        //Look.page(this);
        Look.grid(grid);

        //grid.addColumn(DiagnosisPathology::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
//        grid.addComponentColumn(d -> {
//            Button link = new Button(String.valueOf(d.getPatientId()), e ->
//                new PathologyDialog(d.getPatientId(),
//                		pathologyService.getByPatientId(d.getPatientId())).open());
//            link.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
//            return link;
//        }).setHeader("Patient").setSortable(false).setFlexGrow(1);
        
        Grid.Column<DiagnosisPathology> patientColumn = grid.addComponentColumn(d ->
        	LinkCell.of(String.valueOf(d.getPatientId()), () -> openPatient(d.getPatientId())))
        		.setHeader("Patient")
        		.setComparator(Comparator.comparingInt(DiagnosisPathology::getPatientId))
        		.setFlexGrow(1);
        
        grid.addItemDoubleClickListener(e -> {
            if (e.getColumn() != patientColumn) openPatient(e.getItem().getPatientId());
        });
        
        //grid.addColumn(DiagnosisPathology::getPatientId).setHeader("Patient").setSortable(true).setFlexGrow(1);
        grid.addColumn(DiagnosisPathology::getDiagnosisDate).setHeader("Diagnosis Date").setSortable(true).setAutoWidth(true);
        
        grid.addColumn(DiagnosisPathology::getWhoHistologicalClass).setHeader("Histo Class").setSortable(true).setFlexGrow(1);
        grid.addColumn(DiagnosisPathology::getFrozenSmearHistologyPath).setHeader("Frozen Path").setSortable(true).setFlexGrow(1);
        grid.addColumn(DiagnosisPathology::getPermHistologicAnalaysisPath).setHeader("Perm Path").setSortable(true).setFlexGrow(1);
        grid.addColumn(DiagnosisPathology::getWhoTumorGrade).setHeader("Grade").setSortable(true).setFlexGrow(1);
        grid.addColumn(DiagnosisPathology::getIdhMutationStatus).setHeader("idh Status").setSortable(true).setFlexGrow(1);
        grid.addColumn(DiagnosisPathology::getTumorSizeMaxCm).setHeader("Size(cm)").setSortable(true).setFlexGrow(1);
        
        Look.resizable(grid);
        
        grid.setSizeFull();

        //add(new RouterLink("← Home", HomeView.class), new H1("Diagnosis Pathology"), bar, count, grid);
        //add(new AppHeader(), new H1("Diagnosis Pathology"), bar, count, grid, pager, new AppFooter());
        add(new H1("Diagnosis Pathology"), bar, count, grid, pager);
        load();
    }

    /** Runs each active filter through its service method and keeps patients that match all of them. */
    private void load() {
        List<List<DiagnosisPathology>> results = new java.util.ArrayList<>();

        if (diagnosisBefore.getValue() != null) results.add(pathologyService.getDiagnosisPathologyBefore(diagnosisBefore.getValue()));
        if (diagnosisAfter.getValue() != null)  results.add(pathologyService.getDiagnosisPathologyAfter(diagnosisAfter.getValue()));

        List<DiagnosisPathology> rows;
        if (results.isEmpty()) {
            rows = pathologyService.getAll();                         // ASSUMED: no filters -> all patients
        } else {
            rows = results.get(0);
            for (int i = 1; i < results.size(); i++) {
                Set<Object> ids = results.get(i).stream()
                        .map(DiagnosisPathology::getId).collect(Collectors.toCollection(HashSet::new));
                rows = rows.stream().filter(p -> ids.contains(p.getId())).toList();
            }
        }
        //grid.setItems(rows);
        pager.setItems(rows);
        count.setText(rows.size() + (rows.size() == 1 ? " patient" : " patients"));
    }
    
    private void openPatient(int patientId) {
        //new PatientDialog(patientId, patientService.getPatientById(patientId)).open();
    	new PatientDialog(patientId, patientService.getByIdWithCpts(patientId)).open();
    }
}