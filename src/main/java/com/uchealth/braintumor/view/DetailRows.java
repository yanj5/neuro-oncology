package com.uchealth.braintumor.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import java.util.List;

public final class DetailRows {
    private DetailRows() {}

    /** One "label  value" row. Colors and fonts come from app.css. */
    public static Div row(String label, Object value) {
        Span l = new Span(label);
        l.addClassName("detail-label");
        String text = value == null || String.valueOf(value).isBlank() ? "—" : String.valueOf(value);
        Span v = new Span(text);
        v.addClassName("detail-value");
        Div row = new Div(l, v);
        row.addClassName("detail-row");
        return row;
    }

    /** Container whose rows alternate in color. */
    public static Div grid(Div... rows) {
        Div g = new Div(rows);
        g.addClassName("detail-grid");
        return g;
    }
    
    public static Div rowList(String label, List<String> items) {
        Span l = new Span(label);
        l.addClassName("detail-label");
        Div v = new Div();
        v.addClassName("detail-value");
        if (items.isEmpty()) {
            v.setText("—");
        } else {
            items.forEach(i -> v.add(new Div(i)));
        }
        Div row = new Div(l, v);
        row.addClassName("detail-row");
        return row;
    }
}
