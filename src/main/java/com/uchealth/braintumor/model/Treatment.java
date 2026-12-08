package com.uchealth.braintumor.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "TREATMENT")
public class Treatment {
	
	@Id
	int id;
	
	@Column(name = "patient_id")
	int patientId;
	
	@Column(name = "treatment_category")
	String treatmentCategory;
	
	@Column(name = "treatment_type")
	String treatmentType;
	
	@Column(name = "start_date")
	LocalDate startDate;
	
	@Column(name = "end_date")
	LocalDate endDate;
	
	@Column(name = "received")
	String received;
	
	@Column(name = "indication")
	String indication;
	
	@Column(name = "dose_value")
	int doseValue;
	
	@Column(name = "dose_unit")
	String doseUnit;
	
	@Column(name = "dose_schedule")
	String doseSchedule;
	
	@Column(name = "cycles")
	int cyclesCompleted;
	
	@Column(name = "fractions")
	int fractions;
	
	@Column(name = "combination_therapy")
	String combinationTherapy;
	
	@Column(name = "stop_reason")
	String stopReason;
	
	@Column(name = "ttfields_use")
	String ttfieldsUse;

	public Treatment() {}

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

	public String getTreatmentCategory() {
		return treatmentCategory;
	}

	public void setTreatmentCategory(String treatmentCategory) {
		this.treatmentCategory = treatmentCategory;
	}

	public String getTreatmentType() {
		return treatmentType;
	}

	public void setTreatmentType(String treatmentType) {
		this.treatmentType = treatmentType;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public String getReceived() {
		return received;
	}

	public void setReceived(String received) {
		this.received = received;
	}

	public String getIndication() {
		return indication;
	}

	public void setIndication(String indication) {
		this.indication = indication;
	}

	public int getDoseValue() {
		return doseValue;
	}

	public void setDoseValue(int doseValue) {
		this.doseValue = doseValue;
	}

	public String getDoseUnit() {
		return doseUnit;
	}

	public void setDoseUnit(String doseUnit) {
		this.doseUnit = doseUnit;
	}

	public String getDoseSchedule() {
		return doseSchedule;
	}

	public void setDoseSchedule(String doseSchedule) {
		this.doseSchedule = doseSchedule;
	}

	public int getCyclesCompleted() {
		return cyclesCompleted;
	}

	public void setCyclesCompleted(int cyclesCompleted) {
		this.cyclesCompleted = cyclesCompleted;
	}

	public int getFractions() {
		return fractions;
	}

	public void setFractions(int fractions) {
		this.fractions = fractions;
	}

	public String getCombinationTherapy() {
		return combinationTherapy;
	}

	public void setCombinationTherapy(String combinationTherapy) {
		this.combinationTherapy = combinationTherapy;
	}

	public String getStopReason() {
		return stopReason;
	}

	public void setStopReason(String stopReason) {
		this.stopReason = stopReason;
	}

	public String getTtfieldsUse() {
		return ttfieldsUse;
	}

	public void setTtfieldsUse(String ttfieldsUse) {
		this.ttfieldsUse = ttfieldsUse;
	}
}
