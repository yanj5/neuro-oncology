package com.uchealth.braintumor.service;

import org.springframework.stereotype.Service;

import java.util.List;
import com.uchealth.braintumor.model.CPT;
import com.uchealth.braintumor.repository.CPTRepository;

@Service
public class CPTService {
	
	private CPTRepository cptRepository;
	
	private CPTService(CPTRepository cptRepository) {
		this.cptRepository = cptRepository;
	}
	
	public List<CPT> getAll() {
        return cptRepository.findAll();
    }

    public List<CPT> searchByDescContaining(String desc) {
        return cptRepository.findByDescContaining(desc);
    }
    
    public long getCount() {
    	return cptRepository.count();
    }

}
 