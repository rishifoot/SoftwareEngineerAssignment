package com.example.dto;

import com.example.model.Candidate;

public class CandidateResponse {
    Long id;
    String fullName;
    String email;
    String location;
    Integer yearsOfExperience;

    public CandidateResponse(
            Long id,
            String fullName,
            String email,
            String location,
            Integer yearsOfExperience
    ){
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.location = location;
        this.yearsOfExperience = yearsOfExperience;
    }

    public static CandidateResponse toResponse(Candidate candidate) {
        return new CandidateResponse(
            candidate.getId(),
            candidate.getFullName(),
            candidate.getEmail(),
            candidate.getLocation(),
            candidate.getYearsOfExperience()
        );
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getLocation() {
        return location;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    
}
