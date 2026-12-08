package com.uchealth.braintumor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.ExternalDocumentation;

import com.uchealth.braintumor.model.DiagnosisPathology;
import com.uchealth.braintumor.service.DiagnosisPathologyService;

@Tag(name = "Pathology",
description = "Diagnosis pathology. [Open the pathology page](/ui/pathology) · [raw JSON](/api/pathology)",
externalDocs = @ExternalDocumentation(description = "Pathology page in the app", url = "/ui/pathology"))
@RestController
@RequestMapping("/api/pathology")
public class DiagnosisPathologController {
	
	private final DiagnosisPathologyService diagnosisPathologyService;

    public DiagnosisPathologController(DiagnosisPathologyService diagnosisPathologyService) {
        this.diagnosisPathologyService = diagnosisPathologyService;
    }

	@GetMapping
    public List<DiagnosisPathology> getAll() {
        return diagnosisPathologyService.getAll();
    }
}
