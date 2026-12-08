package com.uchealth.braintumor.repository;

import com.uchealth.braintumor.model.Recurrence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

import java.time.LocalDate;

public interface RecurrenceRepository extends JpaRepository<Recurrence, Integer> {
	
	@Query("SELECT rec FROM Recurrence rec WHERE rec.recurrenceDate <= :date")
    List<Recurrence> findRecurrenceBefore(@Param("recurrenceDate") LocalDate date);

}
