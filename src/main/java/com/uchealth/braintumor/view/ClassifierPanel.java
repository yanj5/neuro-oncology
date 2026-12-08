package com.uchealth.braintumor.view;

import com.uchealth.braintumor.service.ClassifierService;
import com.uchealth.braintumor.service.ClassifierService.Target;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;

import java.util.List;

@SuppressWarnings("serial")
public class ClassifierPanel extends VerticalLayout {

    private final ClassifierService service;

    private final Select<Target> target = new Select<>();
    private final IntegerField age = new IntegerField("Age at diagnosis");
    private final ComboBox<String> idh = new ComboBox<>("IDH status");
    private final ComboBox<String> mgmt = new ComboBox<>("MGMT status");
    private final ComboBox<String> codeletion = new ComboBox<>("1p/19q codeletion");
    private final ComboBox<String> tert = new ComboBox<>("TERT promoter");
    private final ComboBox<String> egfr = new ComboBox<>("EGFR amplification");
    private final ComboBox<String> location = new ComboBox<>("Tumor location");
    private final NumberField ki67 = new NumberField("Ki-67 (%)");
    private final NumberField size = new NumberField("Max size (cm)");
    private final Div result = new Div();

    public ClassifierPanel(ClassifierService service) {
        this.service = service;
        setPadding(false);

        target.setLabel("Predict");
        target.setItems(Target.values());
        target.setItemLabelGenerator(Target::label);
        target.setValue(Target.GRADE);

        var o = service.options();
        idh.setItems(o.idh());  mgmt.setItems(o.mgmt());  codeletion.setItems(o.codeletion());
        tert.setItems(o.tert()); egfr.setItems(o.egfr()); location.setItems(o.location());
        for (ComboBox<String> c : List.of(idh, mgmt, codeletion, tert, egfr, location)) {
            c.setClearButtonVisible(true);
            c.setWidthFull();
        }
        age.setMin(0); age.setMax(110); age.setClearButtonVisible(true);
        ki67.setMin(0); ki67.setMax(100); ki67.setClearButtonVisible(true);
        size.setMin(0); size.setMax(15); size.setStep(0.1); size.setClearButtonVisible(true);

        FormLayout form = new FormLayout(target, age, ki67, size, idh, mgmt, codeletion, tert, egfr, location);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("900px", 4));

        Button go = new Button("Classify", e -> run());
        go.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clear = new Button("Clear", e -> clearAll());

        result.addClassName("pred-summary");
        result.setVisible(false);

        add(form, new HorizontalLayout(go, clear), result);
    }

    private void run() {
        var in = new ClassifierService.Input(age.getValue(), idh.getValue(), mgmt.getValue(),
                codeletion.getValue(), tert.getValue(), egfr.getValue(), location.getValue(),
                ki67.getValue(), size.getValue());
        if (in.isEmpty()) {
            Notification.show("Enter at least one value to classify.", 3000, Notification.Position.MIDDLE);
            return;
        }
        Target t = target.getValue();
        var out = service.classify(t, in);

        result.removeAll();
        result.setVisible(true);
        if (out.top().isEmpty()) {
            result.add(new Span("No training data available."));
            return;
        }

        var best = out.top().get(0);
        result.add(new Div("Most likely " + t.label().toLowerCase() + ": " + best.label()
                + " (" + Math.round(best.probability() * 100) + "%)"));

        for (var p : out.top()) {
            Div row = new Div();
            row.addClassName("pred-bar-row");
            ProgressBar bar = new ProgressBar();
            bar.setValue(p.probability());
            row.add(new Span(p.label()), bar, new Span(Math.round(p.probability() * 100) + "%"));
            result.add(row);
        }

        Div note = new Div("Check on " + out.rows() + " patients (each one predicted by a model trained on "
                + "the others): " + Math.round(out.accuracy() * 100) + "% correct. Always guessing the most "
                + "common class would be " + Math.round(out.baseline() * 100) + "% correct.");
        note.addClassName("pred-note");
        result.add(note);
    }

    private void clearAll() {
        for (ComboBox<String> c : List.of(idh, mgmt, codeletion, tert, egfr, location)) c.clear();
        age.clear(); ki67.clear(); size.clear();
        target.setValue(Target.GRADE);
        result.setVisible(false);
    }
}