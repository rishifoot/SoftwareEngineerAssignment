package com.example.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.model.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate,Long>{

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // @Query("""
    //     SELECT c FROM Candidate c
    //     WHERE (:keyword IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
    //            OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
    //       AND (:location IS NULL OR LOWER(c.location) = LOWER(:location))
    //       AND (:minExp IS NULL OR c.yearsOfExperience >= :minExp)
    //       AND (:maxExp IS NULL OR c.yearsOfExperience <= :maxExp)
    // """)
    // Page<Candidate> search(
    //     @Param("keyword") String keyword,
    //     @Param("location") String location,
    //     @Param("minExp") Integer minExp,
    //     @Param("maxExp") Integer maxExp,
    //     Pageable pageable
    // );
    @Query("""
    SELECT c FROM Candidate c
    WHERE (:fullName IS NULL OR LOWER(c.fullName) = LOWER(:fullName))
      AND (:email IS NULL OR LOWER(c.email) = LOWER(:email))
      AND (:location IS NULL OR LOWER(c.location) = LOWER(:location))
      AND (:minExp IS NULL OR c.yearsOfExperience >= :minExp)
      AND (:maxExp IS NULL OR c.yearsOfExperience <= :maxExp)
""")
Page<Candidate> searchExact(
    @Param("fullName") String fullName,
    @Param("email") String email,
    @Param("location") String location,
    @Param("minExp") Integer minExp,
    @Param("maxExp") Integer maxExp,
    Pageable pageable
);
} 
