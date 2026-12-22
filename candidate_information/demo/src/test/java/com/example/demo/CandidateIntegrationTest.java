package com.example.demo;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.model.Candidate;
import com.example.repository.CandidateRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CandidateIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandidateRepository repository;

    private Candidate saved;

    @BeforeEach
    void setUp() {
        Candidate c = new Candidate();
        c.setFullName("Aarav Sharma");
        c.setEmail("aarav.test@example.com");
        c.setLocation("Delhi");
        c.setYearsOfExperience(4);
        saved = repository.save(c);
    }

    @Test
    void create_validCandidate_returns201() throws Exception {
        String json = """
            {
              "fullName": "Priya Verma",
              "email": "priya.test@example.com",
              "location": "Mumbai",
              "yearsOfExperience": 3
            }
            """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("priya.test@example.com"))
                .andExpect(jsonPath("$.location").value("Mumbai"));
    }

    @Test
    void create_duplicateEmail_returns409() throws Exception {
        String duplicateJson = """
            {
              "fullName": "Another User",
              "email": "aarav.test@example.com",
              "location": "Noida",
              "yearsOfExperience": 2
            }
            """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getById_exists_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/candidates/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Aarav Sharma"))
                .andExpect(jsonPath("$.location").value("Delhi"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/candidates/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void search_exactMatch_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/candidates")
                        .param("fullName", "Aarav Sharma")
                        .param("email", "aarav.test@example.com")
                        .param("location", "Delhi")
                        .param("minExp", "2")
                        .param("maxExp", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("aarav.test@example.com"))
                .andExpect(jsonPath("$.content[0].location").value("Delhi"));
    }

    @Test
    void search_wrongLocation_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/candidates")
                        .param("fullName", "Aarav Sharma")
                        .param("email", "aarav.test@example.com")
                        .param("location", "Noida"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void search_minExpGreaterThanMaxExp_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/candidates")
                        .param("minExp", "8")
                        .param("maxExp", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void update_validRequest_returns200() throws Exception {
        String updateJson = """
            {
              "fullName": "Aarav Sharma Updated",
              "email": "aarav.test@example.com",
              "location": "Bengaluru",
              "yearsOfExperience": 5
            }
            """;

        mockMvc.perform(put("/api/v1/candidates/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Aarav Sharma Updated"))
                .andExpect(jsonPath("$.location").value("Bengaluru"))
                .andExpect(jsonPath("$.yearsOfExperience").value(5));
    }

    @Test
    void delete_exists_returns204_andThenNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/candidates/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/candidates/{id}", saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_notFound_returns404() throws Exception {
        mockMvc.perform(delete("/api/v1/candidates/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}