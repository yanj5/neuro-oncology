package com.uchealth.braintumor.view;

import com.uchealth.braintumor.model.Patient;    
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
//import com.vaadin.flow.component.formlayout.FormLayout;
//import com.vaadin.flow.component.html.Div;
//import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Paragraph;

//import java.util.List;

@SuppressWarnings("serial")
public class PatientDialog extends Dialog {

    public PatientDialog(int patientId, Patient p) {
        setHeaderTitle("Patient " + patientId);
        addClassName("detail-dialog");
        setWidth("500px");
        setMaxWidth("95vw");
        setDraggable(true);
        setResizable(true);

        if (p == null) {
            add(new Paragraph("Patient not found."));
        } else {
            add(DetailRows.grid(
                DetailRows.row("ID", p.getId()),
                DetailRows.row("Name", p.getName()),
                DetailRows.row("Date of birth", p.getDob()),
                DetailRows.row("Gender", p.getGender()),
                DetailRows.row("Race", p.getRace()),
                DetailRows.row("Ethnicity", p.getEthnicity()),
                DetailRows.row("Vital status", p.getVitalStatus()),
                DetailRows.row("Died", p.isDied()),
                DetailRows.row("Death date", p.getDeathDate()),
                DetailRows.row("Cause of death", p.getCauseOfDeath()),
                DetailRows.row("Age at first diagnosis", p.getAgeFirstDiagnosis()),
                DetailRows.row("KPS score", p.getKpsScore()),
                DetailRows.row("Last follow-up", p.getLastFollowUpDate()),
                DetailRows.rowList("CPT codes",
                	    p.getCpts().stream()
                	     .map(c -> c.getCptCode() + " – " + c.getEpicDescription())
                	     .toList()),
                DetailRows.row("Remarks", p.getRemarks())));
        }
        //getFooter().add(new Button("Close", e -> close()));
        Button close = new Button("Close", e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
        getFooter().add(close);
    }

//    private static Div item(String label, Object value) {
//        Div l = new Div(label);
//        l.getStyle().set("font-size", "var(--lumo-font-size-xs)")
//                    .set("color", "var(--lumo-secondary-text-color)");
//        String text = value == null || String.valueOf(value).isBlank() ? "—" : String.valueOf(value);
//        Div v = new Div(text);
//        v.getStyle().set("font-weight", "500");
//        return new Div(l, v);
//    }
}