package com.uchealth.braintumor.config;

import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import javax.sql.DataSource;

@Configuration
public class Config {

//	@Bean
//    @ConfigurationProperties(prefix="spring.datasource")
//    DataSource customDataSource() {
//        return DataSourceBuilder.create().build();
//    }
	
	@Bean
	WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedHeaders("")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowCredentials(true);
			}
		};
	}
	
}
