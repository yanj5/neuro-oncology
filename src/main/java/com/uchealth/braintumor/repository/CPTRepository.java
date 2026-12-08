package com.uchealth.braintumor.repository;

import com.uchealth.braintumor.model.CPT;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CPTRepository extends JpaRepository<CPT, Integer> {
	
	@Query(value = "SELECT * FROM CPT WHERE cpt_epic_desc LIKE CONCAT('%', :desc, '%')", nativeQuery = true)
	List<CPT> findByDescContaining(@Param("desc") String desc);
	
	@Query(value = "SELECT count(*) FROM CPT", nativeQuery = true)
    int findTotalCPT();

}
