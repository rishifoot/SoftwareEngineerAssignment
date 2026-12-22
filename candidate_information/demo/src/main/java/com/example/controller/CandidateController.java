package com.example.controller;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.CandidateRequest;
import com.example.dto.CandidateResponse;
import com.example.service.CandidateService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CandidateResponse> create(@Valid @RequestBody CandidateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidateResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    // @GetMapping
    // public ResponseEntity<Page<CandidateResponse>> search(
    //         @RequestParam(required = false) String q,
    //         @RequestParam(required = false) String location,
    //         @RequestParam(required = false) Integer minExp,
    //         @RequestParam(required = false) Integer maxExp,
    //         @PageableDefault(size = 20, sort = "id") Pageable pageable
    // ) {
    //     return ResponseEntity.ok(service.search(q, location, minExp, maxExp, pageable));
    // }
    @GetMapping
    public ResponseEntity<Page<CandidateResponse>> search(
        @RequestParam(required = false) String fullName,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String location,
        @RequestParam(required = false) Integer minExp,
        @RequestParam(required = false) Integer maxExp,
        @PageableDefault(size = 20, sort = "id") Pageable pageable
       ) {
    return ResponseEntity.ok(
        service.search(fullName, email, location, minExp, maxExp, pageable)
    );
}

    @PutMapping("/{id}")
    public ResponseEntity<CandidateResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CandidateRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // @DeleteMapping("/{id}")
    // public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
    //     try {
    //     service.delete(id);
    //     return ResponseEntity.ok(Map.of(
    //         "message", "Candidate deleted successfully",
    //         "id", id
    //     ));
    // } catch (CandidateNotFoundException ex) {
    //     return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
    //         "error", "Not Found",
    //         "message", ex.getMessage(),
    //         "id", id
    //     ));
    // }
    // service.delete(id);
    // return ResponseEntity.ok(Map.of(
    //     "message", "Candidate deleted successfully",
    //     "id", id
    // ));
//}
    
}
