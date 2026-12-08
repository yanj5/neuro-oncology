package com.uchealth.braintumor.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "DIAGNOSIS_PATHOLOGY")
public class DiagnosisPathology {
	
	@Id
	int id;
	
	@Column(name = "patient_id")
	int patientId;
	
	@Column(name = "diagnosis_date")
	LocalDate diagnosisDate;
	
	@Column(name = "specimen_taken_date")
	LocalDate specimenTakenDate;
	
	@Column(name = "who_histological_class")
	String whoHistologicalClass;
	
	@Column(name = "frozen_smear_histology")
	String frozenSmearHistologyPath;
	
	@Column(name = "perm_histologic_analaysis")
	String permHistologicAnalaysisPath;
	
	@Column(name = "who_tumor_grade")
	String whoTumorGrade;
	
	@Column(name = "idh_mutation_status")
	String idhMutationStatus;
	
	@Column(name = "mgmt_status")
	String mgmtStatus;
	
	@Column(name = "1p19q_codeletion_status")
	String _1p19qCodeletionStatus;
	
	@Column(name = "tert_promoter_status")
	String tertPromoterStatus;
	
	@Column(name = "egfr_amplification_status")
	String egfrAmplificationStatus;
	
	@Column(name = "mlb_ki67_immunostain_percentage")
	float mlbKi67ImmunostainPercentage;
	
	@Column(name = "acth_Immunostain")
	String acthImmunostain;
	
	@Column(name = "olig2")
	String olig2;
	
	@Column(name = "synaptophysin_neurofilament")
	String synaptophysinNeurofilament;
	
	@Column(name = "epithelial_membrane_antigen")
	String epithelialMembraneAntigen;
	
	@Column(name = "idh1_r132_immunostain")
	String idh1_r132Immunostain;
	
	@Column(name = "tumor_location_primary")
	String tumorLocationPrimary;
	
	@Column(name = "tumor_laterality")
	String tumorLaterality;
	
	@Column(name = "tumor_size_max_cm")
	float tumorSizeMaxCm;
	
	@Column(name = "extent_of_resection")
	String extentOfResection;
	
	public DiagnosisPathology() {}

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

	public LocalDate getDiagnosisDate() {
		return diagnosisDate;
	}

	public void setDiagnosisDate(LocalDate diagnosisDate) {
		this.diagnosisDate = diagnosisDate;
	}

	public LocalDate getSpecimenTakenDate() {
		return specimenTakenDate;
	}

	public void setSpecimenTakenDate(LocalDate specimenTakenDate) {
		this.specimenTakenDate = specimenTakenDate;
	}

	public String getWhoHistologicalClass() {
		return whoHistologicalClass;
	}

	public void setWhoHistologicalClass(String whoHistologicalClass) {
		this.whoHistologicalClass = whoHistologicalClass;
	}

	public String getFrozenSmearHistologyPath() {
		return frozenSmearHistologyPath;
	}

	public void setFrozenSmearHistologyPath(String frozenSmearHistologyPath) {
		this.frozenSmearHistologyPath = frozenSmearHistologyPath;
	}

	public String getPermHistologicAnalaysisPath() {
		return permHistologicAnalaysisPath;
	}

	public void setPermHistologicAnalaysisPath(String permHistologicAnalaysisPath) {
		this.permHistologicAnalaysisPath = permHistologicAnalaysisPath;
	}

	public String getWhoTumorGrade() {
		return whoTumorGrade;
	}

	public void setWhoTumorGrade(String whoTumorGrade) {
		this.whoTumorGrade = whoTumorGrade;
	}

	public String getIdhMutationStatus() {
		return idhMutationStatus;
	}

	public void setIdhMutationStatus(String idhMutationStatus) {
		this.idhMutationStatus = idhMutationStatus;
	}

	public String getMgmtStatus() {
		return mgmtStatus;
	}

	public void setMgmtStatus(String mgmtStatus) {
		this.mgmtStatus = mgmtStatus;
	}

	public String get_1p19qCodeletionStatus() {
		return _1p19qCodeletionStatus;
	}

	public void set_1p19qCodeletionStatus(String _1p19qCodeletionStatus) {
		this._1p19qCodeletionStatus = _1p19qCodeletionStatus;
	}

	public String getTertPromoterStatus() {
		return tertPromoterStatus;
	}

	public void setTertPromoterStatus(String tertPromoterStatus) {
		this.tertPromoterStatus = tertPromoterStatus;
	}

	public String getEgfrAmplificationStatus() {
		return egfrAmplificationStatus;
	}

	public void setEgfrAmplificationStatus(String egfrAmplificationStatus) {
		this.egfrAmplificationStatus = egfrAmplificationStatus;
	}

	public float getMlbKi67ImmunostainPercentage() {
		return mlbKi67ImmunostainPercentage;
	}

	public void setMlbKi67ImmunostainPercentage(float mlbKi67ImmunostainPercentage) {
		this.mlbKi67ImmunostainPercentage = mlbKi67ImmunostainPercentage;
	}

	public String getActhImmunostain() {
		return acthImmunostain;
	}

	public void setActhImmunostain(String acthImmunostain) {
		this.acthImmunostain = acthImmunostain;
	}

	public String getOlig2() {
		return olig2;
	}

	public void setOlig2(String olig2) {
		this.olig2 = olig2;
	}

	public String getSynaptophysinNeurofilament() {
		return synaptophysinNeurofilament;
	}

	public void setSynaptophysinNeurofilament(String synaptophysinNeurofilament) {
		this.synaptophysinNeurofilament = synaptophysinNeurofilament;
	}

	public String getEpithelialMembraneAntigen() {
		return epithelialMembraneAntigen;
	}

	public void setEpithelialMembraneAntigen(String epithelialMembraneAntigen) {
		this.epithelialMembraneAntigen = epithelialMembraneAntigen;
	}

	public String getIdh1_r132Immunostain() {
		return idh1_r132Immunostain;
	}

	public void setIdh1_r132Immunostain(String idh1_r132Immunostain) {
		this.idh1_r132Immunostain = idh1_r132Immunostain;
	}

	public String getTumorLocationPrimary() {
		return tumorLocationPrimary;
	}

	public void setTumorLocationPrimary(String tumorLocationPrimary) {
		this.tumorLocationPrimary = tumorLocationPrimary;
	}

	public String getTumorLaterality() {
		return tumorLaterality;
	}

	public void setTumorLaterality(String tumorLaterality) {
		this.tumorLaterality = tumorLaterality;
	}

	public float getTumorSizeMaxCm() {
		return tumorSizeMaxCm;
	}

	public void setTumorSizeMaxCm(float tumorSizeMaxCm) {
		this.tumorSizeMaxCm = tumorSizeMaxCm;
	}

	public String getExtentOfResection() {
		return extentOfResection;
	}

	public void setExtentOfResection(String extentOfResection) {
		this.extentOfResection = extentOfResection;
	}


	
}
