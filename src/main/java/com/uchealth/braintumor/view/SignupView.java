package com.uchealth.braintumor.view;

import com.uchealth.braintumor.security.UserStore;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("signup")
@PageTitle("Create account")
@AnonymousAllowed
@SuppressWarnings("serial")
public class SignupView extends VerticalLayout {

    public SignupView(UserStore store) {
        //addClassName("auth-page");
    	setPadding(false);
    	setSpacing(false);
        setSizeFull();
        //setAlignItems(FlexComponent.Alignment.CENTER);
        //setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        EmailField email = new EmailField("Email");
        PasswordField password = new PasswordField("Password");
        PasswordField confirm = new PasswordField("Confirm password");
        for (var f : new com.vaadin.flow.component.Component[] { username, email, password, confirm }) {
            ((com.vaadin.flow.component.HasSize) f).setWidthFull();
        }
        password.setHelperText("At least 8 characters");

        Button create = new Button("Create account", e -> {
            if (!password.getValue().equals(confirm.getValue())) {
                confirm.setInvalid(true);
                confirm.setErrorMessage("Passwords do not match.");
                return;
            }
            try {
                store.register(username.getValue(), email.getValue(), password.getValue());
                Notification.show("Account created. Please sign in.", 4000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                UI.getCurrent().navigate(LoginView.class);
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        create.setWidthFull();

//        Div card = new Div(new H2("Create an account"), username, email, password, confirm, create,
//                new RouterLink("Back to sign in", LoginView.class));
//        card.addClassName("auth-card");
//        add(card);
        
        Div card = new Div(new H2("Create an account"), username, email, password, confirm, create,
                new RouterLink("Back to sign in", LoginView.class));
        card.addClassName("auth-card");
        add(new AuthShell(card)); 
    }
}

