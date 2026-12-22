package com.example.dto;

import jakarta.validation.constraints.Size;


import jakarta.validation.constraints.*;

public class CandidateRequest {
    
    @NotBlank(message="Full name is required")
    @Size(max=100,message="Full name must not exceed 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location must not exceed 100 characters")
    String location;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    @Max(value = 60, message = "Experience cannot exceed 60 years")
    Integer yearsOfExperience;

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
