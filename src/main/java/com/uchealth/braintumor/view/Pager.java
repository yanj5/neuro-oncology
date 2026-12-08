package com.uchealth.braintumor.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;

import java.util.Comparator;
import java.util.List;

@SuppressWarnings("serial")
public class Pager<T> extends HorizontalLayout {

    private final Grid<T> grid;
    private final Select<Integer> pageSize = new Select<>();
    private final Button first = new Button(VaadinIcon.ANGLE_DOUBLE_LEFT.create());
    private final Button prev  = new Button(VaadinIcon.ANGLE_LEFT.create());
    private final Button next  = new Button(VaadinIcon.ANGLE_RIGHT.create());
    private final Button last  = new Button(VaadinIcon.ANGLE_DOUBLE_RIGHT.create());
    private final Span info = new Span();

    private List<T> all = List.of();    // rows as loaded
    private List<T> view = List.of();   // same rows, sorted like the grid
    private int page = 0;

    public Pager(Grid<T> grid) {
        this.grid = grid;
        setWidthFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        pageSize.setItems(25, 50, 100);
        pageSize.setValue(50);
        pageSize.setWidth("6rem");

        first.getElement().setAttribute("aria-label", "First page");
        prev.getElement().setAttribute("aria-label", "Previous page");
        next.getElement().setAttribute("aria-label", "Next page");
        last.getElement().setAttribute("aria-label", "Last page");
        for (Button b : List.of(first, prev, next, last)) {
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        }

        first.addClickListener(e -> go(0));
        prev.addClickListener(e -> go(page - 1));
        next.addClickListener(e -> go(page + 1));
        last.addClickListener(e -> go(Integer.MAX_VALUE));    // clamped in refresh()

        pageSize.addValueChangeListener(e -> go(0));
        // sort the whole list, not just the visible page
        grid.addSortListener(e -> { applySort(); go(0); });

        add(new Span("Rows per page"), pageSize, info, first, prev, next, last);
    }

    /** Call this instead of grid.setItems(...). Returns to page 1. */
    public void setItems(List<T> items) {
        this.all = items == null ? List.of() : items;
        applySort();
        go(0);
        grid.recalculateColumnWidths();     // refit after every new search or filter
    }

    private void go(int newPage) {
        this.page = newPage;
        refresh();
    }

    private void applySort() {
        Comparator<T> cmp = null;
        for (GridSortOrder<T> o : grid.getSortOrder()) {
            Comparator<T> c = o.getSorted().getComparator(o.getDirection());
            cmp = cmp == null ? c : cmp.thenComparing(c);
        }
        view = cmp == null ? all : all.stream().sorted(cmp).toList();
    }

    private void refresh() {
        int size = pageSize.getValue();
        int pages = Math.max(1, (int) Math.ceil(view.size() / (double) size));
        page = Math.max(0, Math.min(page, pages - 1));

        int from = page * size;
        int to = Math.min(from + size, view.size());
        grid.setItems(view.subList(from, to));

        info.setText(view.isEmpty()
                ? "0 rows"
                : (from + 1) + "\u2013" + to + " of " + view.size()
                  + "  \u00b7  page " + (page + 1) + " of " + pages);

        first.setEnabled(page > 0);
        prev.setEnabled(page > 0);
        next.setEnabled(page < pages - 1);
        last.setEnabled(page < pages - 1);
    }
}
