package com.example.model;

import jakarta.persistence.*;

@Entity
@Table(name="candidates",indexes=
    {
       @Index(name="idx_candidate_email",columnList="email",unique=true),
       @Index(name="idx_candidate_location",columnList="location"),
    //    @Index(name="idx_candidate_status",columnList="status") 
    }
)
public class Candidate{


    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false,length=100)
    private String fullName;

    @Column(nullable=false,length=100,unique=true)
    private String email;

    @Column(nullable=false,length=100)
    private String location;


    @Column(nullable=false)
    private Integer yearsOfExperience;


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


    public void setId(Long id) {
        this.id = id;
    }


    public void setFullName(String fullName) {
        this.fullName = fullName;
    }


    public void setEmail(String email) {
        this.email = email;
    }


    public void setLocation(String location) {
        this.location = location;
    }


    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    







}