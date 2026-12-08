package com.uchealth.braintumor.util;

import com.uchealth.braintumor.model.DiagnosisPathology;

import org.springframework.core.io.ClassPathResource;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

public final class JsonObjectConverter {

    private static final String DIAGNOSIS_PATHOLOGY_FILE = "data/diagnosis-pathology.json";

    // Jackson 3 handles java.time (LocalDate) without an extra module
    private static final JsonMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private JsonObjectConverter() {}

    /** Reads src/main/resources/data/diagnosis-pathology.json. */
    public static List<DiagnosisPathology> readDiagnosisPathology() {
        return readList(DIAGNOSIS_PATHOLOGY_FILE, new TypeReference<List<DiagnosisPathology>>() {});
    }

    /** Reads any JSON array from the classpath, e.g. "data/patients.json". */
    public static <T> List<T> readList(String classpathLocation, TypeReference<List<T>> type) {
        ClassPathResource resource = new ClassPathResource(classpathLocation);
        try (InputStream in = resource.getInputStream()) {
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + classpathLocation, e);
        }
    }
    
    public static void main(String[] args) {
    	System.out.println(readDiagnosisPathology().size());    
    }
}
