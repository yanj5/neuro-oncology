package com.uchealth.braintumor.repository;

import com.uchealth.braintumor.model.DiagnosisPathology;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DiagnosisPathologyRepository extends JpaRepository<DiagnosisPathology, Integer> {
	
	@Query("SELECT dp FROM DiagnosisPathology dp WHERE dp.diagnosisDate <= :date")
    List<DiagnosisPathology> findDiagnosisPathologyBefore(@Param("diagnosisDate") LocalDate date);

}
