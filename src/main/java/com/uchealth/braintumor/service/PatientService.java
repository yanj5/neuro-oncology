package com.uchealth.braintumor.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

import com.uchealth.braintumor.model.CPT;
import com.uchealth.braintumor.model.Patient;
import com.uchealth.braintumor.repository.PatientRepository;

import java.time.LocalDate;

@Service
public class PatientService {
	
	private PatientRepository patientRepository;
	
	PatientService(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	@Cacheable("patientsAll")
	public List<Patient> getAll() {
		return patientRepository.findAll();
	}
	
	public Patient getPatientById(int id) {
	    return patientRepository.findById(id).orElse(null);
	}
	
	@Cacheable(value = "patientsByName", key = "#name.toLowerCase()")
	public List<Patient> searchByNameContaining(String name) {
		return patientRepository.findByNameContaining(name);
	}
	
	@Cacheable("patientsDobBefore")
	public List<Patient> getPatientDOBBefore(LocalDate date) {
		return patientRepository.findPatientDOBBefore(date);
	}
	
	@Cacheable("patientsDobAfter")
	public List<Patient> getPatientDOBAfter(LocalDate date) {
		return patientRepository.findPatientDOBAfter(date);
	}
	
	@Cacheable("patientsDied")
	public List<Patient> getPatientDied() {
		return patientRepository.findPatientDied();
	}
	
	public long getCount() {
		return patientRepository.count();
	}
	
	@Transactional(readOnly = true)
	public Patient getByIdWithCpts(int id) {
	    return patientRepository.findWithCptsById(id).orElse(null);
	}

	@Transactional(readOnly = true)
	public List<CPT> getCpts(int patientId) {
	    return patientRepository.findWithCptsById(patientId)
	            .map(p -> List.copyOf(p.getCpts()))
	            .orElse(List.of());
	}

	@Transactional(readOnly = true)
	public List<Integer> getCptCodes(int patientId) {          // the [code1, code2, ...] shape
	    return getCpts(patientId).stream().map(CPT::getCptCode).toList();
	}

	@Transactional(readOnly = true)
	@Cacheable("patientsByCpt")
	public List<Patient> getByCptCode(int code) {
	    return patientRepository.findByCptCode(code);
	}
	
}