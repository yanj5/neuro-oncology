package com.uchealth.braintumor.view;

import com.uchealth.braintumor.model.CPT;
import com.uchealth.braintumor.service.CPTService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Objects;

@Route(value = "cpt", layout = MainLayout.class)
@PageTitle("CPT Codes")
@PermitAll
@SuppressWarnings("serial")
public class CPTView extends VerticalLayout {

    public CPTView(CPTService cptService) {
        setSizeFull();
        addClassName("compact");

        var searchField = new TextField();
        searchField.setPlaceholder("Search description");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setWidth("24rem");
        searchField.setMaxWidth("100%");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);   // wait for a pause in typing
        searchField.setValueChangeTimeout(400);

        var count = new Span();

        Grid<CPT> grid = new Grid<>(CPT.class, false);
        var pager = new Pager<>(grid);
        Look.grid(grid);

        grid.addColumn(CPT::getCptCode).setHeader("Code").setSortable(true);
        grid.addColumn(CPT::getEpicDescription).setHeader("Description").setSortable(true);
        grid.addColumn(cpt -> Objects.toString(cpt.getQuestionnaire(), "N/A"))
            .setHeader("Questionnaire").setAutoWidth(true);
        Look.resizable(grid);
        grid.setSizeFull();

        Runnable reload = () -> {
            String term = searchField.getValue() == null ? "" : searchField.getValue().trim();
            List<CPT> rows = term.isEmpty()
                    ? cptService.getAll()
                    : cptService.searchByDescContaining(term);
            //grid.setItems(rows);
            pager.setItems(rows);
            count.setText(rows.size() + (rows.size() == 1 ? " code" : " codes"));
        };

        Button search = new Button("Search", e -> reload.run());
        search.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        search.addClickShortcut(Key.ENTER);                      // Enter also searches

        Button clear = new Button("Clear", e -> searchField.clear());   // clearing fires the listener below

        searchField.addValueChangeListener(e -> reload.run());

        FlexLayout bar = new FlexLayout(searchField, search, clear);
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.setAlignItems(FlexComponent.Alignment.END);
        bar.getStyle().set("gap", "1rem");

        reload.run();   // initial load

        //add(new AppHeader(), new H1("CPT Codes"), bar, count, grid, pager, new AppFooter());
        add(new H1("CPT Codes"), bar, count, grid, pager);
    }
}
