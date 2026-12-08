package com.uchealth.braintumor.repository;

import com.uchealth.braintumor.model.Treatment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

import java.time.LocalDate;

public interface TreatmentRepository extends JpaRepository<Treatment, Integer> {

	@Query("SELECT tre FROM Treatment tre WHERE tre.startDate <= :date")
    List<Treatment> findTreatmentStartBefore(@Param("startDate") LocalDate date);
	
}
