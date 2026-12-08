package com.uchealth.braintumor.repository;

import com.uchealth.braintumor.model.Patient;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface PatientRepository extends JpaRepository<Patient, Integer> {
	
	@Override
    @EntityGraph(attributePaths = "cpts")
    List<Patient> findAll();
	
	@EntityGraph(attributePaths = "cpts")
	List<Patient> findByName(String name);
	
	@EntityGraph(attributePaths = "cpts")
	@Query(value = "SELECT * FROM PATIENT WHERE cpt_epic_desnamec LIKE CONCAT('%', :name, '%')", nativeQuery = true)
	List<Patient> findByNameContaining(@Param("name") String name);
	
	@EntityGraph(attributePaths = "cpts")
	@Query("SELECT pat FROM Patient pat WHERE pat.dob <= :date")
    List<Patient> findPatientDOBBefore(@Param("date") LocalDate date);
	
	@EntityGraph(attributePaths = "cpts")
	@Query("SELECT pat FROM Patient pat WHERE pat.dob >= :date")
    List<Patient> findPatientDOBAfter(@Param("date") LocalDate date);
	
	@EntityGraph(attributePaths = "cpts")
	@Query("SELECT pat FROM Patient pat WHERE pat.deathDate IS NOT NULL")
    List<Patient> findPatientDied();
	
	@Query(value = "SELECT count(*) FROM PATIENT", nativeQuery = true)
    int findTotalPatient();
	
	@EntityGraph(attributePaths = "cpts")
    Optional<Patient> findWithCptsById(Integer id);

    @EntityGraph(attributePaths = "cpts")
    @Query("select distinct p from Patient p")
    List<Patient> findAllWithCpts();

//    @EntityGraph(attributePaths = "cpts")
//    @Query("select distinct p from Patient p join p.cpts c where c.cptCode = :code")   // ASSUMED field name
//    List<Patient> findByCptCode(@Param("code") String code);
    
    @EntityGraph(attributePaths = "cpts")
    @Query("select p from Patient p where exists " +
           "(select 1 from p.cpts c where c.cptCode = :code)")
    List<Patient> findByCptCode(@Param("code") int code);  
	
}
