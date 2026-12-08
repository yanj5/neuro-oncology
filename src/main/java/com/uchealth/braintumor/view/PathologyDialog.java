package com.uchealth.braintumor.view;

import com.uchealth.braintumor.model.DiagnosisPathology;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
//import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.List;

@SuppressWarnings("serial")
public class PathologyDialog extends Dialog {

    public PathologyDialog(int patientId, List<DiagnosisPathology> records) {
        //setHeaderTitle("Pathology – patient " + patientId);
    	setHeaderTitle("Diagnosis Pathology \u2013 patient " + patientId
    	        + (records.size() > 1 ? " (" + records.size() + " records)" : ""));
        addClassName("detail-dialog");
        setWidth("600px");
        setMaxWidth("95vw");
        setMaxHeight("75vh");
        setDraggable(true);
        setResizable(true);

        VerticalLayout body = new VerticalLayout();
        body.setPadding(false);
        body.addClassName("wide-labels");
        if (records.isEmpty()) {
            body.add(new Paragraph("No pathology record for this patient."));
        }
        for (DiagnosisPathology d : records) {
            body.add(section(d));
        }
        add(body);

        //getFooter().add(new Button("Close", e -> close()));
        Button close = new Button("Close", e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
        getFooter().add(close);
    }

//    private static Div section(DiagnosisPathology d) {
//        FormLayout form = new FormLayout();
//        form.setResponsiveSteps(
//                new FormLayout.ResponsiveStep("0", 1),
//                new FormLayout.ResponsiveStep("600px", 2),
//                new FormLayout.ResponsiveStep("850px", 3));
//
//        form.add(item("Diagnosis date", d.getDiagnosisDate()));
//        form.add(item("Specimen taken", d.getSpecimenTakenDate()));              // ASSUMED getter
//        form.add(item("WHO histological class", d.getWhoHistologicalClass()));
//        form.add(item("WHO tumor grade", d.getWhoTumorGrade()));
//        form.add(item("Frozen/smear histology", d.getFrozenSmearHistologyPath()));
//        form.add(item("Permanent histology", d.getPermHistologicAnalaysisPath()));
//        form.add(item("IDH mutation", d.getIdhMutationStatus()));
//        form.add(item("MGMT", d.getMgmtStatus()));                               // ASSUMED getter
//        form.add(item("1p/19q codeletion", d.get_1p19qCodeletionStatus()));      // ASSUMED getter name
//        form.add(item("TERT promoter", d.getTertPromoterStatus()));              // ASSUMED getter
//        form.add(item("EGFR amplification", d.getEgfrAmplificationStatus()));    // ASSUMED getter
//        form.add(item("Ki-67 (%)", d.getMlbKi67ImmunostainPercentage()));        // ASSUMED getter
//        form.add(item("ACTH immunostain", d.getActhImmunostain()));              // ASSUMED getter
//        form.add(item("OLIG2", d.getOlig2()));                                   // ASSUMED getter
//        form.add(item("Synaptophysin/neurofilament", d.getSynaptophysinNeurofilament())); // ASSUMED getter
//        form.add(item("Epithelial membrane antigen", d.getEpithelialMembraneAntigen()));  // ASSUMED getter
//        form.add(item("IDH1 R132 immunostain", d.getIdh1_r132Immunostain()));    // ASSUMED getter
//        form.add(item("Primary location", d.getTumorLocationPrimary()));         // ASSUMED getter
//        form.add(item("Laterality", d.getTumorLaterality()));                    // ASSUMED getter
//        form.add(item("Max size (cm)", d.getTumorSizeMaxCm()));
//        form.add(item("Extent of resection", d.getExtentOfResection()));         // ASSUMED getter
//
//        Div box = new Div(new H4("Record #" + d.getId()), form);
//        box.getStyle()
//           .set("border", "1px solid var(--lumo-contrast-20pct)")
//           .set("border-radius", "var(--lumo-border-radius-l)")
//           .set("padding", "0 1rem 1rem 1rem");
//        return box;
//    }
    
    private static Div section(DiagnosisPathology d) {
        Div box = new Div(
            new H4("Record #" + d.getId()),
            DetailRows.grid(
                DetailRows.row("Diagnosis date", d.getDiagnosisDate()),
                DetailRows.row("Specimen taken", d.getSpecimenTakenDate()),
                DetailRows.row("WHO histological class", d.getWhoHistologicalClass()),
                DetailRows.row("WHO tumor grade", d.getWhoTumorGrade()),
                DetailRows.row("Frozen/smear histology", d.getFrozenSmearHistologyPath()),
                DetailRows.row("Permanent histology", d.getPermHistologicAnalaysisPath()),
                DetailRows.row("IDH mutation", d.getIdhMutationStatus()),
                DetailRows.row("MGMT", d.getMgmtStatus()),
                DetailRows.row("1p/19q codeletion", d.get_1p19qCodeletionStatus()),
                DetailRows.row("TERT promoter", d.getTertPromoterStatus()),
                DetailRows.row("EGFR amplification", d.getEgfrAmplificationStatus()),
                DetailRows.row("Ki-67 (%)", d.getMlbKi67ImmunostainPercentage()),
                DetailRows.row("ACTH immunostain", d.getActhImmunostain()),
                DetailRows.row("OLIG2", d.getOlig2()),
                DetailRows.row("Synaptophysin/neurofilament", d.getSynaptophysinNeurofilament()),
                DetailRows.row("Epithelial membrane antigen", d.getEpithelialMembraneAntigen()),
                DetailRows.row("IDH1 R132 immunostain", d.getIdh1_r132Immunostain()),
                DetailRows.row("Primary location", d.getTumorLocationPrimary()),
                DetailRows.row("Laterality", d.getTumorLaterality()),
                DetailRows.row("Max size (cm)", d.getTumorSizeMaxCm()),
                DetailRows.row("Extent of resection", d.getExtentOfResection())));
        box.addClassName("detail-section");
        return box;
    }

    private static Div item(String label, Object value) {
        Div l = new Div(label);
        l.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                    .set("color", "var(--lumo-secondary-text-color)");
        String text = value == null || String.valueOf(value).isBlank() ? "—" : String.valueOf(value);
        Div v = new Div(text);
        v.getStyle().set("font-weight", "500");
        return new Div(l, v);
    }
}