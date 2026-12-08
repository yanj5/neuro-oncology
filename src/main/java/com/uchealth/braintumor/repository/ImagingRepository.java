package com.uchealth.braintumor.repository;

import com.uchealth.braintumor.model.Imaging;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ImagingRepository extends JpaRepository<Imaging, Integer> {
	
	@Query("SELECT im FROM Imaging im WHERE im.mriDate <= :date")
    List<Imaging> findImagingMriDatetBefore(@Param("mriDate") LocalDate date);

}
