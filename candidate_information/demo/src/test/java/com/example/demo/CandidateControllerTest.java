package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.controller.CandidateController;
import com.example.dto.CandidateRequest;
import com.example.dto.CandidateResponse;
import com.example.exception.CandidateNotFoundException;
import com.example.exception.DuplicateEmailException;
import com.example.model.Candidate;
import com.example.service.CandidateService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateService service;

    private CandidateResponse sampleResponse() {
        Candidate c = new Candidate();
        c.setId(1L);
        c.setFullName("Aarav Sharma");
        c.setEmail("aarav@example.com");
        c.setLocation("Delhi");
        c.setYearsOfExperience(4);
        return CandidateResponse.toResponse(c);
    }

    // POST /api/v1/candidates
    @Test
    void create_validRequest_returns201() throws Exception {
        when(service.create(any(CandidateRequest.class))).thenReturn(sampleResponse());

        String json = """
            {
              "fullName": "Aarav Sharma",
              "email": "aarav@example.com",
              "location": "Delhi",
              "yearsOfExperience": 4
            }
            """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Aarav Sharma"))
                .andExpect(jsonPath("$.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.location").value("Delhi"))
                .andExpect(jsonPath("$.yearsOfExperience").value(4));
    }

    @Test
    void create_invalidRequest_returns400() throws Exception {
        String invalidJson = """
            {
              "fullName": "",
              "email": "not-an-email",
              "location": "Delhi",
              "yearsOfExperience": -1
            }
            """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void create_duplicateEmail_returns409() throws Exception {
        when(service.create(any(CandidateRequest.class)))
                .thenThrow(new DuplicateEmailException("aarav@example.com"));

        String json = """
            {
              "fullName": "Aarav Sharma",
              "email": "aarav@example.com",
              "location": "Delhi",
              "yearsOfExperience": 4
            }
            """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // GET /api/v1/candidates/{id}
    @Test
    void getById_found_returns200() throws Exception {
        when(service.getById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/candidates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Aarav Sharma"))
                .andExpect(jsonPath("$.location").value("Delhi"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(service.getById(99L)).thenThrow(new CandidateNotFoundException(99L));

        mockMvc.perform(get("/api/v1/candidates/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // GET /api/v1/candidates (search)
    @Test
    void search_exactMatch_returns200() throws Exception {
        when(service.search(
                eq("Aarav Sharma"),
                eq("aarav@example.com"),
                eq("Delhi"),
                eq(2),
                eq(6),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(sampleResponse())));

        mockMvc.perform(get("/api/v1/candidates")
                        .param("fullName", "Aarav Sharma")
                        .param("email", "aarav@example.com")
                        .param("location", "Delhi")
                        .param("minExp", "2")
                        .param("maxExp", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("aarav@example.com"))
                .andExpect(jsonPath("$.content[0].location").value("Delhi"));
    }

    @Test
    void search_wrongLocation_returns404() throws Exception {
        when(service.search(
                eq("Aarav Sharma"),
                eq("aarav@example.com"),
                eq("Noida"),
                any(),
                any(),
                any(Pageable.class)
        )).thenThrow(new CandidateNotFoundException("No candidate found matching all the provided details"));

        mockMvc.perform(get("/api/v1/candidates")
                        .param("fullName", "Aarav Sharma")
                        .param("email", "aarav@example.com")
                        .param("location", "Noida"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void search_minExpGreaterThanMaxExp_returns400() throws Exception {
        when(service.search(any(), any(), any(), eq(8), eq(2), any(Pageable.class)))
                .thenThrow(new IllegalArgumentException("minExp cannot be greater than maxExp"));

        mockMvc.perform(get("/api/v1/candidates")
                        .param("minExp", "8")
                        .param("maxExp", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // PUT /api/v1/candidates/{id}
    @Test
    void update_validRequest_returns200() throws Exception {
        Candidate updated = new Candidate();
        updated.setId(1L);
        updated.setFullName("Aarav Updated");
        updated.setEmail("aarav@example.com");
        updated.setLocation("Bengaluru");
        updated.setYearsOfExperience(5);

        when(service.update(eq(1L), any(CandidateRequest.class)))
                .thenReturn(CandidateResponse.toResponse(updated));

        String updateJson = """
            {
              "fullName": "Aarav Updated",
              "email": "aarav@example.com",
              "location": "Bengaluru",
              "yearsOfExperience": 5
            }
            """;

        mockMvc.perform(put("/api/v1/candidates/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Aarav Updated"))
                .andExpect(jsonPath("$.location").value("Bengaluru"))
                .andExpect(jsonPath("$.yearsOfExperience").value(5));
    }

    @Test
    void update_notFound_returns404() throws Exception {
        when(service.update(eq(99L), any(CandidateRequest.class)))
                .thenThrow(new CandidateNotFoundException(99L));

        String updateJson = """
            {
              "fullName": "Aarav Updated",
              "email": "aarav@example.com",
              "location": "Bengaluru",
              "yearsOfExperience": 5
            }
            """;

        mockMvc.perform(put("/api/v1/candidates/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // DELETE /api/v1/candidates/{id}
    @Test
    void delete_exists_returns204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/v1/candidates/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_notFound_returns404() throws Exception {
        doThrow(new CandidateNotFoundException(99L)).when(service).delete(99L);

        mockMvc.perform(delete("/api/v1/candidates/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}