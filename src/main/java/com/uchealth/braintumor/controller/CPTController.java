package com.uchealth.braintumor.controller;

import com.uchealth.braintumor.model.CPT;
import com.uchealth.braintumor.service.CPTService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.ExternalDocumentation;

import java.util.List;

@Tag(name = "CPT",
description = "CPT codes. Try it below, or [open the CPT page](/ui/cpt) · [raw JSON](/api/cpt)",
externalDocs = @ExternalDocumentation(description = "CPT page in the app", url = "/ui/cpt"))
@RestController
@RequestMapping("/api/cpt")
public class CPTController {

	private final CPTService cptService;

    public CPTController(CPTService cptService) {
        this.cptService = cptService;
    }
    
    @GetMapping
    public List<CPT> getAll() {
        return cptService.getAll();
    }
    
    @GetMapping("/count")
    public long getTotalCount() {
        return cptService.getCount();
    }
    
    @GetMapping("/search")
    public List<CPT> search(@RequestParam String desc) {
        return cptService.searchByDescContaining(desc);
    }
    
    @GetMapping(value = "/codes", produces = "text/plain")
    public String getCodesText(@RequestParam(required = false) String desc) {
        return cptService.getAll().stream().map(CPT::getCptCode).distinct().toList().toString();
    }
	
}
