package com.uchealth.braintumor.view;

import com.uchealth.braintumor.security.Roles;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;

@PermitAll
@SuppressWarnings("serial")
public class MainLayout extends AppLayout {
	
//	private static boolean isAdmin() {
//	    Authentication a = SecurityContextHolder.getContext().getAuthentication();
//	    return a != null && a.getAuthorities().stream()
//	            .anyMatch(g -> "ROLE_ADMIN".equals(g.getAuthority()));
//	}
	
	private static boolean hasRole(String... roles) {
	    Authentication a = SecurityContextHolder.getContext().getAuthentication();
	    if (a == null) return false;
	    for (var g : a.getAuthorities()) {
	        for (String r : roles) {
	            if (("ROLE_" + r).equals(g.getAuthority())) return true;
	        }
	    }
	    return false;
	}

    public MainLayout(AuthenticationContext auth) {
        setPrimarySection(Section.NAVBAR);     // header across the top, menu below it on the left
        
        Div drawerTitle = new Div("Neuro-Oncology Database");
        drawerTitle.addClassName("uc-drawer-title");

        // ---- header: logo and title only, no links ----
//        DrawerToggle toggle = new DrawerToggle();
//        toggle.addClassName("uc-toggle");
        
        Button toggle = new Button(VaadinIcon.ANGLE_DOUBLE_LEFT.create());
        toggle.addClassName("uc-toggle");
        toggle.getElement().setAttribute("aria-label", "Show or hide the menu");
        toggle.getElement().setAttribute("title", "Hide menu");
        toggle.addClickListener(e -> {
            boolean open = !isDrawerOpened();
            setDrawerOpened(open);
            toggle.setIcon((open ? VaadinIcon.ANGLE_DOUBLE_LEFT : VaadinIcon.ANGLE_DOUBLE_RIGHT).create());
            toggle.getElement().setAttribute("title", open ? "Hide menu" : "Show menu");
        });

        Image logo = new Image("/images/uc-logo.png", "University of Cincinnati");
        logo.addClassName("uc-logo");
        Span title = new Span("Department of Neurosurgery");
        title.addClassName("uc-title");
        Span sub = new Span("Neuro-Oncology Database");
        sub.addClassName("uc-subtitle");
        Div text = new Div(title, sub);
        text.addClassName("uc-header-text");

//        HorizontalLayout header = new HorizontalLayout(toggle, logo, text);
//        header.addClassName("uc-header");
//        header.setWidthFull();
//        header.setAlignItems(FlexComponent.Alignment.CENTER);
//        addToNavbar(header);
        
        //Span who = new Span(auth.getPrincipalName().orElse(""));
        //Span who = new Span(auth.getPrincipalName().orElse("") + (isAdmin() ? " (admin)" : ""));
        String role = hasRole(Roles.ADMIN) ? "admin" : hasRole(Roles.RESEARCHER) ? "researcher"
                : hasRole(Roles.PHYSICIAN) ? "physician" : "user";
        Span who = new Span(auth.getPrincipalName().orElse("") + " (" + role + ")");
        
        who.addClassName("uc-user");
        Button out = new Button("Sign out", VaadinIcon.SIGN_OUT.create(), e -> auth.logout()); 
        out.addClassName("uc-signout");
        Div userBox = new Div(who, out);
        userBox.addClassName("uc-header-links");
        
        Anchor ucLink = new Anchor("https://www.uc.edu", "UC Home");
        Anchor neuroLink = new Anchor("https://med.uc.edu/depart/neurosurgery", "UC Neurosurgery");
        for (Anchor a : new Anchor[] { ucLink, neuroLink }) {
            a.setTarget("_blank");                                      // open in a new tab
            a.getElement().setAttribute("rel", "noopener noreferrer");
            a.addClassName("uc-header-link");
        }
        Div links = new Div(ucLink, neuroLink);
        links.addClassName("uc-header-links");

        HorizontalLayout header = new HorizontalLayout(toggle, logo, text, links, userBox);
        header.addClassName("uc-header");
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(text);          // pushes the links to the right
        addToNavbar(header);

        // ---- left panel: links ----
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Home", HomeView.class, VaadinIcon.HOME.create()));
        nav.addItem(new SideNavItem("Patients", PatientView.class, VaadinIcon.USERS.create()));
        nav.addItem(new SideNavItem("Pathology", PathologyView.class, VaadinIcon.FLASK.create()));
        nav.addItem(new SideNavItem("CPT codes", CPTView.class, VaadinIcon.LIST_OL.create()));
        if (hasRole(Roles.ADMIN, Roles.RESEARCHER, Roles.PHYSICIAN)) {
            nav.addItem(new SideNavItem("Predictive Analytics", PredictiveAnalyticsView.class, VaadinIcon.CHART_LINE.create()));
            nav.addItem(new SideNavItem("Clinical Trials", ClinicalTrialsView.class, VaadinIcon.CLIPBOARD_TEXT.create()));
            nav.addItem(new SideNavItem("AI Search", AISearchView.class, VaadinIcon.MAGIC.create()));
            //nav.addItem(new SideNavItem("Users", UsersView.class, VaadinIcon.USER_CARD.create()));
        }
//        if (hasRole(Roles.ADMIN)) {
//            nav.addItem(new SideNavItem("Users", UsersView.class, VaadinIcon.USER_CARD.create()));
//            nav.addItem(new SideNavItem("System", SystemView.class, VaadinIcon.DASHBOARD.create()));
//        }

        SideNav admin = null;
        if (hasRole(Roles.ADMIN)) {
            admin = new SideNav("Administration");        // section label
            admin.addClassName("uc-admin-nav");

            SideNavItem users = new SideNavItem("Users", UsersView.class, VaadinIcon.USERS.create());
            SideNavItem system = new SideNavItem("System", SystemView.class, VaadinIcon.DASHBOARD.create());
            admin.addItem(users, system);

            // add `admin` to the drawer right after `nav`, for example:
            // drawerContent.add(nav, admin, ...)
        }
        
        Anchor api = new Anchor("/swagger-ui.html", "API docs");   // leading / avoids the /ui prefix
        api.setTarget("_blank");
        api.addClassName("uc-api-link");
        
        Image mini = new Image("/images/neuro-surgery_ai.jpg", "");
        mini.addClassName("uc-drawer-image");

        Div foot = new Div("\u00a9 " + LocalDate.now().getYear() + " University of Cincinnati");
        foot.addClassName("uc-drawer-foot");
        
        Div drawer;
        if (hasRole(Roles.ADMIN)) {
        	drawer = new Div(drawerTitle, nav, admin, api, mini, foot);
        } else if (hasRole(Roles.RESEARCHER, Roles.USER)) {
        	drawer = new Div(drawerTitle, nav, api, mini, foot);
        } else {
        	drawer = new Div(drawerTitle, nav, mini, foot);
        }
        
        drawer.addClassName("uc-drawer");
        addToDrawer(drawer);
    }
}
