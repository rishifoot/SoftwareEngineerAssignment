package com.example.exception;

/**
 * CandidateNotFoundException
 */
public class CandidateNotFoundException extends RuntimeException {
    // public CandidateNotFoundException(Long id) {
    //     super("Candidate not found with id: " + id);
    // }

    public CandidateNotFoundException(Long id) {
        super("Candidate not found with id: " + id);
    }

    public CandidateNotFoundException(String message) {
        super(message);
    }

}
