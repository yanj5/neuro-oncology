package com.uchealth.braintumor.controller;

import com.uchealth.braintumor.model.CPT;
import com.uchealth.braintumor.model.Patient;
import com.uchealth.braintumor.service.PatientService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.ExternalDocumentation;

import java.util.List;
import java.time.LocalDate;

@Tag(name = "Patient",
description = "Patient records. [Open the patient page](/ui/patient) · [raw JSON](/api/patients)",
externalDocs = @ExternalDocumentation(description = "Patient page in the app", url = "/ui/patient"))
@RestController
@RequestMapping("/api/patients")
public class PatientController {
	
	private final PatientService patientService;
	
	PatientController(PatientService patientService) {
		this.patientService = patientService;
	}

	@GetMapping
    public List<Patient> getAll() {
        return patientService.getAll();
    }
    
    @GetMapping("/count")
    public long getTotalCount() {
        return patientService.getCount();
    }
    
    @GetMapping("/name")
    public List<Patient> searchNyNameContaining(@RequestParam String name) {
        return patientService.searchByNameContaining(name);
    }
    
    @GetMapping("/dob-before")
    public List<Patient> searchPatientDOBBefore(@RequestParam LocalDate date) {
        return patientService.getPatientDOBBefore(date);
    }
    
    @GetMapping("/dob-after")
    public List<Patient> searchPatientDOBAfter(@RequestParam LocalDate date) {
        return patientService.getPatientDOBAfter(date);
    }
    
    @GetMapping("/died")
    public List<Patient> searchPatientDied() {
        return patientService.getPatientDied();
    }
    
    @GetMapping("/{id}/cpt")                  // GET /api/patient/1532/cpt  ->  full CPT objects
    public List<CPT> cpts(@PathVariable int id) {
        return patientService.getCpts(id);
    }

    @GetMapping("/{id}/cpt/codes")            // GET /api/patient/1532/cpt/codes  ->  ["61510","70553"]
    public List<Integer> cptCodes(@PathVariable int id) {
        return patientService.getCptCodes(id);
    }

    @GetMapping("/by-cpt")                    // GET /api/patient/by-cpt?code=61510
    public List<Patient> byCpt(@RequestParam int code) {
        return patientService.getByCptCode(code);
    }
    
}
