package com.uchealth.braintumor.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public final class Look {
    private Look() {}

    public static void page(VerticalLayout view) {
        view.setSizeFull();
        //view.getStyle()
            //.set("background", "#cfe2ff")                  // blue page
            //.set("--lumo-primary-color", "#0b5ed7");       // buttons, links, focus in a deeper blue
    }

    public static void grid(Grid<?> grid) {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);   // alternate row backgrounds
        //grid.getStyle()
        //    .set("--lumo-base-color", "#ffffff")               // odd rows
        //    .set("--lumo-contrast-5pct", "#b6d0ff");           // even rows (light blue)
    }
    
    public static void resizable(Grid<?> grid) {
        //grid.getColumns().forEach(c -> c.setResizable(true));   // drag the edge of a column title to resize
    	grid.getColumns().forEach(c -> {
            c.setAutoWidth(true);        // size to the widest title or cell
            c.setResizable(true);        // still draggable
        });
        grid.setColumnReorderingAllowed(true);                  // optional: drag a title to move a column
    }
}
