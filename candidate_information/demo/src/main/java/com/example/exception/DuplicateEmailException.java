package com.example.exception;

/**
 * DuplicateEmailException
 */
public class DuplicateEmailException extends RuntimeException {
public DuplicateEmailException(String email) {
        super("A candidate with email '" + email + "' already exists");
    }
}
