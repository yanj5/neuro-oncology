package com.uchealth.braintumor.model;

import jakarta.persistence.*;

@Entity
@Table(name = "CPT")
public class CPT {

	@Id
	private int id;
	
	@Column(name = "cpt_code", nullable = false)
	private int cptCode;
	
	@Column(name = "cpt_epic_desc")
	private String epicDescription;
	
	@Column(name = "cpt_questionnaire")
	private String questionnaire;
	
	public CPT() { }
	
	public CPT(int id, int cptCode, String epicDescription, String questionnaire) {
		super();
		this.id = id;
		this.cptCode = cptCode;
		this.epicDescription = epicDescription;
		this.questionnaire = questionnaire;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getCptCode() {
		return cptCode;
	}

	public void setCptCode(int cptCode) {
		this.cptCode = cptCode;
	}

	public String getEpicDescription() {
		return epicDescription;
	}

	public void setEpicDescription(String epicDescription) {
		this.epicDescription = epicDescription;
	}

	public String getQuestionnaire() {
		return questionnaire;
	}

	public void setQuestionnaire(String questionnaire) {
		this.questionnaire = questionnaire;
	}
	
	
}
