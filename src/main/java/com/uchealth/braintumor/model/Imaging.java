package com.uchealth.braintumor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "IMAGING")
public class Imaging {

	@Id
	int id;
	
	@Column(name = "patient_id")
	int patientId;
	
	@Column(name = "mri_flag")
	String mriFlag;
	
	@Column(name = "mri_sequence")
	String mriSequence;
	
	@Column(name = "mri_date")
	LocalDate mriDate;
	
	@Column(name = "mri_timepoint")
	String mriTimepoint;
	
	@Column(name = "mri_volumetrics")
	float mriVolumetrics;
	
	@Column(name = "mri_sequences_available")
	String mriSequencesAvailable;
	
	@Column(name = "mri_field_strength")
	String mri_field_strength;
	
	@Column(name = "file_path")
	String filePath;
	
	@Column(name = "image_orientation_patient")
	String imageOrientationPatient;
	
	@Column(name = "image_position_patient")
	String imagePositionPatient;
	
	@Column(name = "pixel_spacing")
	float pixelSpacing;
	
	@Column(name = "slice_thickness")
	float slice_thickness;
	
	@Column(name = "spacing_between_slices")
	float spacingBetweenSlices;
	
	Imaging() {}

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

	public String getMriFlag() {
		return mriFlag;
	}

	public void setMriFlag(String mriFlag) {
		this.mriFlag = mriFlag;
	}

	public String getMriSequence() {
		return mriSequence;
	}

	public void setMriSequence(String mriSequence) {
		this.mriSequence = mriSequence;
	}

	public LocalDate getMriDate() {
		return mriDate;
	}

	public void setMriDate(LocalDate mriDate) {
		this.mriDate = mriDate;
	}

	public String getMriTimepoint() {
		return mriTimepoint;
	}

	public void setMriTimepoint(String mriTimepoint) {
		this.mriTimepoint = mriTimepoint;
	}

	public float getMriVolumetrics() {
		return mriVolumetrics;
	}

	public void setMriVolumetrics(float mriVolumetrics) {
		this.mriVolumetrics = mriVolumetrics;
	}

	public String getMriSequencesAvailable() {
		return mriSequencesAvailable;
	}

	public void setMriSequencesAvailable(String mriSequencesAvailable) {
		this.mriSequencesAvailable = mriSequencesAvailable;
	}

	public String getMri_field_strength() {
		return mri_field_strength;
	}

	public void setMri_field_strength(String mri_field_strength) {
		this.mri_field_strength = mri_field_strength;
	}

	public String getImageOrientationPatient() {
		return imageOrientationPatient;
	}

	public void setImageOrientationPatient(String imageOrientationPatient) {
		this.imageOrientationPatient = imageOrientationPatient;
	}

	public String getImagePositionPatient() {
		return imagePositionPatient;
	}

	public void setImagePositionPatient(String imagePositionPatient) {
		this.imagePositionPatient = imagePositionPatient;
	}

	public float getPixelSpacing() {
		return pixelSpacing;
	}

	public void setPixelSpacing(float pixelSpacing) {
		this.pixelSpacing = pixelSpacing;
	}

	public float getSlice_thickness() {
		return slice_thickness;
	}

	public void setSlice_thickness(float slice_thickness) {
		this.slice_thickness = slice_thickness;
	}

	public float getSpacingBetweenSlices() {
		return spacingBetweenSlices;
	}

	public void setSpacingBetweenSlices(float spacingBetweenSlices) {
		this.spacingBetweenSlices = spacingBetweenSlices;
	}
	
}
