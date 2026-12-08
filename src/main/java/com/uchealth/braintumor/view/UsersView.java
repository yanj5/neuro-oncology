package com.uchealth.braintumor.view;

import com.uchealth.braintumor.security.Roles;
import com.uchealth.braintumor.security.UserStore;
import com.uchealth.braintumor.security.UserStore.UserSummary;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
//import com.uchealth.braintumor.security.Roles;
//import com.vaadin.flow.component.select.Select;

import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.annotation.security.RolesAllowed;

import java.util.Comparator;
import java.util.List;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Users")
@RolesAllowed("ADMIN")
@SuppressWarnings("serial")
public class UsersView extends VerticalLayout {

    private final UserStore store;
    private final TextField filter = new TextField();
    private final Grid<UserSummary> grid = new Grid<>(UserSummary.class, false);
    private final Span count = new Span();
    
    private static String accessText(String role) {
        return switch (role) {
            case Roles.ADMIN      -> "All pages";
            case Roles.RESEARCHER -> "All pages except Users";
            case Roles.PHYSICIAN  -> "All pages except Users and API docs";
            default               -> "All pages except Predictive Analytics, Clinical Trials and Users";
        };
    }

    public UsersView(UserStore store) {
        this.store = store;
        addClassName("compact");
        setSizeFull();

        filter.setPlaceholder("Search username or email");
        filter.setPrefixComponent(VaadinIcon.SEARCH.create());
        filter.setClearButtonVisible(true);
        filter.setWidth("24rem");
        filter.setMaxWidth("100%");
        filter.setValueChangeMode(ValueChangeMode.LAZY);
        filter.addValueChangeListener(e -> load());

        Look.grid(grid);
        grid.addComponentColumn(u -> LinkCell.of(u.username(), () -> open(u)))
            .setHeader("Username")
            .setComparator(Comparator.comparing(UserSummary::username, String.CASE_INSENSITIVE_ORDER));
        grid.addColumn(UserSummary::email).setHeader("Email").setSortable(true);
        grid.addColumn(UserSummary::role).setHeader("Role").setSortable(true);
        grid.addItemDoubleClickListener(e -> open(e.getItem()));
        Look.resizable(grid);
        grid.addComponentColumn(u -> {
            Button del = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(u));
            del.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
            del.getElement().setAttribute("title", "Delete user");
            del.getElement().setAttribute("aria-label", "Delete " + u.username());
            del.setEnabled(!u.username().equalsIgnoreCase(currentUser()));   // not your own row
            return del;
        }).setHeader("").setAutoWidth(true).setFlexGrow(0).setResizable(false);
        grid.setSizeFull();
        
        Button add = new Button("Add user", VaadinIcon.PLUS.create(), e -> openAddDialog());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout bar = new HorizontalLayout(filter, add);
        bar.setAlignItems(Alignment.END);

        //add(new H1("Users"), filter, count, grid);
        add(new H1("Users"), bar, count, grid);
        load();
    }

    private void load() {
        String term = filter.getValue() == null ? "" : filter.getValue().trim().toLowerCase();
        List<UserSummary> rows = store.list().stream()
                .filter(u -> term.isEmpty()
                        || u.username().toLowerCase().contains(term)
                        || u.email().toLowerCase().contains(term))
                .toList();
        grid.setItems(rows);
        count.setText(rows.size() + (rows.size() == 1 ? " user" : " users"));
    }

//    private void open(UserSummary u) {
//        Dialog d = new Dialog();
//        d.addClassName("detail-dialog");
//        d.setHeaderTitle("User details \u2013 " + u.username());
//        d.setWidth("440px");
//        d.setMaxWidth("95vw");
//        d.add(DetailRows.grid(
//        		DetailRows.row("Username", u.username()),
//                DetailRows.row("Email", u.email()),
//                DetailRows.row("Role", u.role()),
////                DetailRows.row("Menu access", "ADMIN".equals(u.role())
////                        ? "All pages"
////                        : "All except Predictive Analytics and Clinical Trials"))
//                DetailRows.row("Menu access", accessText(u.role())))
//        );        
//                
//        Button close = new Button("Close", e -> d.close());
//        close.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
//        d.getFooter().add(close);
//        d.open();
//    }
    
    private void open(UserSummary u) {
        boolean self = u.username().equalsIgnoreCase(currentUser());

        Dialog d = new Dialog();
        d.addClassName("detail-dialog");
        d.setHeaderTitle("User details \u2013 " + u.username());
        d.setWidth("440px");
        d.setMaxWidth("95vw");

        Select<String> role = new Select<>();
        role.setLabel("Role");
        role.setItems(Roles.ADMIN, Roles.RESEARCHER, Roles.PHYSICIAN, Roles.USER);
        role.setItemLabelGenerator(UsersView::roleLabel);
        role.setValue(List.of(Roles.ADMIN, Roles.RESEARCHER, Roles.PHYSICIAN, Roles.USER).contains(u.role())
                ? u.role() : Roles.USER);
        role.setWidthFull();
        role.getStyle().set("margin-top", "0.75rem");
        if (self) {
            role.setReadOnly(true);
            role.setHelperText("You can't change your own role.");
        }

        d.add(DetailRows.grid(
                DetailRows.row("Username", u.username()),
                DetailRows.row("Email", u.email()),
                DetailRows.row("Current role", roleLabel(u.role())),
                DetailRows.row("Menu access", accessText(u.role()))),
              role);

        Button save = new Button("Save role", e -> {
            try {
                store.setRole(u.username(), role.getValue(), currentUser());
                Notification.show("Role updated for " + u.username(), 3000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                d.close();
                load();
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
        save.setEnabled(!self);

        Button close = new Button("Close", e -> d.close());
        close.addThemeVariants(ButtonVariant.LUMO_SMALL);
        d.getFooter().add(close, save);
        d.open();
    }
    
    private void confirmDelete(UserSummary u) {
        ConfirmDialog c = new ConfirmDialog();
        c.setHeader("Delete user?");
        c.setText("Delete the account \"" + u.username() + "\" (" + u.email() + ")? This cannot be undone.");
        c.setCancelable(true);
        c.setConfirmText("Delete");
        c.setConfirmButtonTheme("error primary");
        c.addConfirmListener(e -> {
            try {
                store.delete(u.username(), currentUser());
                Notification.show("User deleted: " + u.username(), 3000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                load();
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        c.open();
    }

    private static String currentUser() {
        var a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? "" : a.getName();
    }
    
    private void openAddDialog() {
        Dialog d = new Dialog();
        d.addClassName("detail-dialog");
        d.setHeaderTitle("Add user");
        d.setWidth("420px");
        d.setMaxWidth("95vw");

        TextField username = new TextField("Username");
        EmailField email = new EmailField("Email");
        PasswordField password = new PasswordField("Password");
        password.setHelperText("At least 8 characters");
        PasswordField confirm = new PasswordField("Confirm password");
        Select<String> role = new Select<>();
        role.setLabel("Role");
        role.setItems(Roles.USER, Roles.PHYSICIAN, Roles.RESEARCHER, Roles.ADMIN);
        role.setItemLabelGenerator(UsersView::roleLabel);
        role.setValue(Roles.USER);

        VerticalLayout form = new VerticalLayout(username, email, password, confirm, role);
        form.setPadding(false);
        form.getChildren().forEach(c -> ((com.vaadin.flow.component.HasSize) c).setWidthFull());
        d.add(form);

        Button create = new Button("Create user", e -> {
            if (!password.getValue().equals(confirm.getValue())) {
                confirm.setInvalid(true);
                confirm.setErrorMessage("Passwords do not match.");
                return;
            }
            try {
                store.create(username.getValue(), email.getValue(), password.getValue(), role.getValue());
                Notification.show("User created: " + username.getValue().trim(), 3000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                d.close();
                load();
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        create.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Cancel", e -> d.close());
        cancel.addThemeVariants(ButtonVariant.LUMO_SMALL);
        d.getFooter().add(cancel, create);
        d.open();
    }

    private static String roleLabel(String role) {
        return switch (role) {
            case Roles.ADMIN      -> "Admin";
            case Roles.RESEARCHER -> "Researcher";
            case Roles.PHYSICIAN  -> "Physician";
            default               -> "Regular user";
        };
    }
}
