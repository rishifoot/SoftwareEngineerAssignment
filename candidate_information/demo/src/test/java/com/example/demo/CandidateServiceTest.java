package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.dto.CandidateRequest;
import com.example.dto.CandidateResponse;
import com.example.exception.CandidateNotFoundException;
import com.example.exception.DuplicateEmailException;
import com.example.model.Candidate;
import com.example.repository.CandidateRepository;
import com.example.service.CandidateService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository repository;

    @InjectMocks
    private CandidateService service;

    private Candidate candidate;
    private CandidateRequest request;

    @BeforeEach
    void setUp() {
        candidate = new Candidate();
        candidate.setId(1L);
        candidate.setFullName("Aarav Sharma");
        candidate.setEmail("aarav@example.com");
        candidate.setLocation("Delhi");
        candidate.setYearsOfExperience(4);

        request = new CandidateRequest();
        ReflectionTestUtils.setField(request, "fullName", "Aarav Sharma");
        ReflectionTestUtils.setField(request, "email", "Aarav@Example.com");
        ReflectionTestUtils.setField(request, "location", "Delhi");
        ReflectionTestUtils.setField(request, "yearsOfExperience", 4);
    }

    @Test
    void create_success_normalizesEmailAndReturnsResponse() {
        when(repository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(repository.save(any(Candidate.class))).thenReturn(candidate);

        CandidateResponse response = service.create(request);

        assertEquals(1L, response.getId());
        assertEquals("Aarav Sharma", response.getFullName());
        assertEquals("aarav@example.com", response.getEmail());
        verify(repository).save(any(Candidate.class));
    }

    @Test
    void create_duplicateEmail_throwsDuplicateEmailException() {
        when(repository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> service.create(request));
        verify(repository, never()).save(any(Candidate.class));
    }

    @Test
    void getById_found_returnsCandidateResponse() {
        when(repository.findById(1L)).thenReturn(Optional.of(candidate));

        CandidateResponse response = service.getById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Delhi", response.getLocation());
    }

    @Test
    void getById_notFound_throwsCandidateNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        CandidateNotFoundException ex = assertThrows(
                CandidateNotFoundException.class,
                () -> service.getById(99L)
        );
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void search_exactMatchFound_returnsPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Candidate> page = new PageImpl<>(List.of(candidate), pageable, 1);

        when(repository.searchExact("Aarav Sharma", "aarav@example.com", "Delhi", 2, 6, pageable))
                .thenReturn(page);

        Page<CandidateResponse> result = service.search(
                "Aarav Sharma", "aarav@example.com", "Delhi", 2, 6, pageable
        );

        assertEquals(1, result.getContent().size());
        assertEquals("aarav@example.com", result.getContent().get(0).getEmail());
    }

    @Test
    void search_locationMismatchOrNoResults_throwsCandidateNotFoundException() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.searchExact("Aarav Sharma", "aarav@example.com", "Noida", null, null, pageable))
                .thenReturn(Page.empty(pageable));

        CandidateNotFoundException ex = assertThrows(
                CandidateNotFoundException.class,
                () -> service.search("Aarav Sharma", "aarav@example.com", "Noida", null, null, pageable)
        );
        assertTrue(ex.getMessage().contains("No candidate found matching all the provided details"));
    }

    @Test
    void search_minExpGreaterThanMaxExp_throwsIllegalArgumentException() {
        Pageable pageable = PageRequest.of(0, 20);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.search(null, null, null, 8, 2, pageable)
        );
        assertTrue(ex.getMessage().contains("minExp cannot be greater than maxExp"));
    }

    @Test
    void update_success_updatesAndReturnsCandidate() {
        when(repository.findById(1L)).thenReturn(Optional.of(candidate));
        when(repository.existsByEmailIgnoreCaseAndIdNot("aarav@example.com", 1L)).thenReturn(false);
        when(repository.save(any(Candidate.class))).thenReturn(candidate);

        CandidateResponse response = service.update(1L, request);

        assertEquals(1L, response.getId());
        verify(repository).save(candidate);
    }

    @Test
    void delete_exists_deletesCandidate() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_notFound_throwsCandidateNotFoundException() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(CandidateNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).deleteById(any());
    }
}