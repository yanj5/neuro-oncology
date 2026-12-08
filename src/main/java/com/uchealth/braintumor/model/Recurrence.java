package com.uchealth.braintumor.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "RECURRENCE")
public class Recurrence {

	@Id
	int id;
	
	@Column(name = "patient_id")
	int patientId;
	
	@Column(name = "recurrence_status")
	String recurrenceStatus;
	
	@Column(name = "recurrence_date")
	LocalDate recurrenceDate;
	
	@Column(name = "recurrence_type")
	String recurrenceType;
	
	@Column(name = "recurrence_location")
	String recurrenceLocation;
	
	@Column(name = "recurrence_distance_from_primary_mm")
	int recurrenceDistanceFromPrimaryMm;
	
	@Column(name = "progression_criteria")
	String progressionCriteria;
	
	@Column(name = "pseudoprogression_suspected")
	String pseudoProgressionSuspected;
	
	Recurrence() {}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getPatientId() {
		return patientId;
	}

	public void setPatientId(int patientId) {
		this.patientId = patientId;
	}

	public String getRecurrenceStatus() {
		return recurrenceStatus;
	}

	public void setRecurrenceStatus(String recurrenceStatus) {
		this.recurrenceStatus = recurrenceStatus;
	}

	public LocalDate getRecurrenceDate() {
		return recurrenceDate;
	}

	public void setRecurrence_date(LocalDate recurrenceDate) {
		this.recurrenceDate = recurrenceDate;
	}

	public String getRecurrenceType() {
		return recurrenceType;
	}

	public void setRecurrenceType(String recurrenceType) {
		this.recurrenceType = recurrenceType;
	}

	public String getRecurrenceLocation() {
		return recurrenceLocation;
	}

	public void setRecurrenceLocation(String recurrenceLocation) {
		this.recurrenceLocation = recurrenceLocation;
	}

	public int getRecurrenceDistanceFromPrimaryMm() {
		return recurrenceDistanceFromPrimaryMm;
	}

	public void setRecurrenceDistanceFromPrimaryMm(int recurrenceDistanceFromPrimaryMm) {
		this.recurrenceDistanceFromPrimaryMm = recurrenceDistanceFromPrimaryMm;
	}

	public String getProgressionCriteria() {
		return progressionCriteria;
	}

	public void setProgressionCriteria(String progressionCriteria) {
		this.progressionCriteria = progressionCriteria;
	}

	public String getPseudoProgressionSuspected() {
		return pseudoProgressionSuspected;
	}

	public void setPseudoProgressionSuspected(String pseudoProgressionSuspected) {
		this.pseudoProgressionSuspected = pseudoProgressionSuspected;
	}
	
	
}
