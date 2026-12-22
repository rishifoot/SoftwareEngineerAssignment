package com.example.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dto.CandidateRequest;
import com.example.dto.CandidateResponse;
import com.example.exception.CandidateNotFoundException;
import com.example.exception.DuplicateEmailException;
import com.example.model.Candidate;
import com.example.repository.CandidateRepository;

@Service
public class CandidateService {
    private static final Logger log = LoggerFactory.getLogger(CandidateService.class);
    private final CandidateRepository repository;

    public CandidateService(CandidateRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CandidateResponse create(CandidateRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        Candidate candidate = new Candidate();
        candidate.setFullName(request.getFullName().trim());
        candidate.setEmail(normalizedEmail);
        candidate.setLocation(request.getLocation().trim());
        candidate.setYearsOfExperience(request.getYearsOfExperience());

        Candidate saved = repository.save(candidate);
        log.info("Created candidate id={} email={}", saved.getId(), saved.getEmail());
        return CandidateResponse.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CandidateResponse getById(Long id) {
        Candidate candidate = repository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));
        return CandidateResponse.toResponse(candidate);
    }

    // @Transactional(readOnly = true)
    // public Page<CandidateResponse> search(
    //         String keyword,
    //         String location,
    //         Integer minExp,
    //         Integer maxExp,
    //         Pageable pageable
    // ) {
    //     if (minExp != null && maxExp != null && minExp > maxExp) {
    //         throw new IllegalArgumentException("minExp cannot be greater than maxExp");
    //     }

    //     String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
    //     String cleanLocation = (location != null && !location.isBlank()) ? location.trim() : null;

    //     return repository.search(cleanKeyword, cleanLocation, minExp, maxExp, pageable)
    //             .map(CandidateResponse::toResponse);
    // }
    @Transactional(readOnly = true)
public Page<CandidateResponse> search(
        String fullName,
        String email,
        String location,
        Integer minExp,
        Integer maxExp,
        Pageable pageable
) {
    if (minExp != null && maxExp != null && minExp > maxExp) {
        throw new IllegalArgumentException("minExp cannot be greater than maxExp");
    }

    String cleanName = (fullName != null && !fullName.isBlank()) ? fullName.trim() : null;
    String cleanEmail = (email != null && !email.isBlank()) ? email.trim().toLowerCase() : null;
    String cleanLocation = (location != null && !location.isBlank()) ? location.trim() : null;

    Page<Candidate> results = repository.searchExact(
        cleanName,
        cleanEmail,
        cleanLocation,
        minExp,
        maxExp,
        pageable
    );

    if (results.isEmpty()) {
        throw new CandidateNotFoundException("No candidate found matching all the provided details");
    }

    return results.map(CandidateResponse::toResponse);
}

    @Transactional
    public CandidateResponse update(Long id, CandidateRequest request) {
        Candidate existing = repository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        existing.setFullName(request.getFullName().trim());
        existing.setEmail(normalizedEmail);
        existing.setLocation(request.getLocation().trim());
        existing.setYearsOfExperience(request.getYearsOfExperience());

        Candidate updated = repository.save(existing);
        log.info("Updated candidate id={}", updated.getId());
        return CandidateResponse.toResponse(updated);
    }
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CandidateNotFoundException(id);
        }
        repository.deleteById(id);
        log.info("Deleted candidate id={}", id);
    }
}
