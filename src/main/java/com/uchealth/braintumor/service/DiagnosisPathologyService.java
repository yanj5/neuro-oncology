package com.uchealth.braintumor.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.uchealth.braintumor.model.DiagnosisPathology;
import com.uchealth.braintumor.util.JsonObjectConverter;

@Service
public class DiagnosisPathologyService {
	
	private List<DiagnosisPathology> allDiagnosisPathology = JsonObjectConverter.readDiagnosisPathology();

	public List<DiagnosisPathology> getAll() {
        return allDiagnosisPathology;
    }
	
	public List<DiagnosisPathology> getByPatientId(int patientId) {
		return allDiagnosisPathology.stream()
	            .filter(dp -> dp.getPatientId() == patientId)
	            .toList();
	}
	
	public List<DiagnosisPathology> getDiagnosisPathologyBefore(LocalDate date) {
		return allDiagnosisPathology.stream()
	            .filter(dp -> dp.getDiagnosisDate().isBefore(date))
	            .toList();
	}
	
	public List<DiagnosisPathology> getDiagnosisPathologyAfter(LocalDate date) {
		return allDiagnosisPathology.stream()
	            .filter(dp -> dp.getDiagnosisDate().isAfter(date))
	            .toList();
	}
	
}
