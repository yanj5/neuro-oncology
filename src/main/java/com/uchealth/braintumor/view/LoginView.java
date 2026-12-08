package com.uchealth.braintumor.view;

import com.vaadin.flow.component.html.Div;
//import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.component.login.LoginI18n;

@Route("login")
@PageTitle("Sign in")
@AnonymousAllowed
@SuppressWarnings("serial")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        setPadding(false);
        setSpacing(false);
        setSizeFull();

        login.setAction("login");                       // relative, follows the /ui mapping
        login.setForgotPasswordButtonVisible(false);

        LoginI18n i18n = LoginI18n.createDefault();
        i18n.getForm().setTitle("Sign in");
        i18n.getForm().setSubmit("Sign in");
        login.setI18n(i18n);

        Div card = new Div(login, new RouterLink("Create an account", SignupView.class));
        card.addClassName("auth-card");

        add(new AuthShell(card));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
