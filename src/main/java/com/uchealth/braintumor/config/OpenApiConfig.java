package com.uchealth.braintumor.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI braintumorApi() {
        return new OpenAPI().info(new Info()
                .title("Brain Tumor Database API")
                //.description("Read-only research endpoints for CPT codes, patients and pathology (de-identified data).")
                .description("""
                	    Read-only research endpoints (de-identified data).

                	    **Services:** [CPT](#/CPT) · [Patient](#/Patient) · [Pathology](#/Pathology)

                	    **App:** [Home](/ui/) · [CPT](/ui/cpt) · [Patients](/ui/patient) · [Pathology](/ui/pathology)
                	    """)
                .version("1.0"));
    }
}