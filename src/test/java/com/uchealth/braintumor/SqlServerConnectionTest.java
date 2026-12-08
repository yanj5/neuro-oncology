package com.uchealth.braintumor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
	    "spring.datasource.url=jdbc:sqlserver://CHI-OCEANUS.ad.uc.edu:1433;databaseName=BrainTumor;encrypt=false;trustServerCertificate=true",
	    "spring.datasource.username=btservice",
	    "spring.datasource.password=iAKreMvRwpf75c9nw0on",
	    "spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver"
	})
public class SqlServerConnectionTest {
	
	@Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbcTemplate;
    
    @Autowired Environment env;

    @Test
    void printUrl() {
        System.out.println("URL = " + env.getProperty("spring.datasource.url"));
    }
    
//    @Test
//    void connectionIsValid() throws Exception {
//        try (Connection conn = dataSource.getConnection()) {
//            assertTrue(conn.isValid(2));
//            System.out.println("Connected to: " + conn.getMetaData().getDatabaseProductVersion());
//        }
//    }
//
//    @Test
//    void canRunQuery() {
//        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
//        assertEquals(1, result);
//    }

}
