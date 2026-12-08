package com.uchealth.braintumor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.dependency.StyleSheet;

@SpringBootApplication
@StyleSheet("/styles.css")
@EnableCaching
@SuppressWarnings("serial")
public class BraintumorApplication implements AppShellConfigurator {

    //public class BraintumorApplication {
    public static void main(String[] args) {
        SpringApplication.run(BraintumorApplication.class, args);
    }
}
