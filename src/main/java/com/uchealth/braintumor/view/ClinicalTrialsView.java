package com.uchealth.braintumor.view;

import com.uchealth.braintumor.security.Roles;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

//import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "clinical-trials", layout = MainLayout.class)
@PageTitle("Clinical Trials")
//@PermitAll
@RolesAllowed({Roles.ADMIN, Roles.RESEARCHER, Roles.PHYSICIAN})
@SuppressWarnings("serial")
public class ClinicalTrialsView extends VerticalLayout {
    public ClinicalTrialsView() {
        addClassName("compact");
        add(new ComingSoon("Clinical Trials"));
    }
}
