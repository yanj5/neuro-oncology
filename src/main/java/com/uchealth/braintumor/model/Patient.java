package com.uchealth.braintumor.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.uchealth.braintumor.model.converter.IntegerConverter;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "PATIENT")
public class Patient {
	
	@Id
	int id;
	
	@Column(name = "name", nullable = false)
	String name;
	
	@Column(name = "gender")
	String gender;
	
	@Column(name = "dob")
	LocalDate dob;
	
	@Column(name = "race")
	String race;
	
	@Column(name = "ethnicity")
	String ethnicity;
	
	@Convert(converter = IntegerConverter.class)
	@Column(name = "kps_score")
	Integer kpsScore;
	
	@Convert(converter = IntegerConverter.class)
	@Column(name = "age_first_diagnosis")
	Integer ageFirstDiagnosis;
	
	@Column(name = "last_follow_up_date")
	LocalDate lastFollowUpDate;
	
	@Column(name = "vital_status")
	String vitalStatus;
	
	@Column(name = "death_date")
	LocalDate deathDate;
	
	@Column(name = "cause_of_death")
	String causeOfDeath;
	
	@Column(name = "remarks")
	String remarks;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "PATIENT_CPT",
	    joinColumns        = @JoinColumn(name = "patient_id"),
	    inverseJoinColumns = @JoinColumn(name = "cpt_id"))
	@JsonIgnore          // keeps lazy data out of existing patient JSON; see the controller section
	private List<CPT> cpts = new ArrayList<>();
	
	public Patient() {}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public LocalDate getDob() {
		return dob;
	}

	public void setDob(LocalDate dob) {
		this.dob = dob;
	}

	public String getRace() {
		return race;
	}

	public void setRace(String race) {
		this.race = race;
	}

	public String getEthnicity() {
		return ethnicity;
	}

	public void setEthnicity(String ethnicity) {
		this.ethnicity = ethnicity;
	}

	public Integer getKpsScore() {
		return kpsScore;
	}

	public void setKpsScore(Integer kpsScore) {
		this.kpsScore = kpsScore;
	}

	public Integer getAgeFirstDiagnosis() {
		return ageFirstDiagnosis;
	}

	public void setAgeFirstDiagnosis(Integer ageFirstDiagnosis) {
		this.ageFirstDiagnosis = ageFirstDiagnosis;
	}

	public LocalDate getLastFollowUpDate() {
		return lastFollowUpDate;
	}

	public void setLastFollowUpDate(LocalDate lastFollowUpDate) {
		this.lastFollowUpDate = lastFollowUpDate;
	}

	public String getVitalStatus() {
		return vitalStatus;
	}

	public void setVitalStatus(String vitalStatus) {
		this.vitalStatus = vitalStatus;
	}

	public LocalDate getDeathDate() {
		return deathDate;
	}

	public void setDeathDate(LocalDate deathDate) {
		this.deathDate = deathDate;
	}

	public String getCauseOfDeath() {
		return causeOfDeath;
	}

	public void setCauseOfDeath(String causeOfDeath) {
		this.causeOfDeath = causeOfDeath;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	
	public boolean isDied() {
		return Objects.nonNull(this.deathDate);  
	}
	
	public List<CPT> getCpts() { 
		return cpts; 
	}
	
	@Transient
	@JsonIgnore
	public List<Integer> getCptCodes() {
	    return cpts == null ? List.of() : cpts.stream().map(CPT::getCptCode).toList();
	}
	
	public void setCpts(List<CPT> cpts) { 
		this.cpts = cpts; 
	}
}
