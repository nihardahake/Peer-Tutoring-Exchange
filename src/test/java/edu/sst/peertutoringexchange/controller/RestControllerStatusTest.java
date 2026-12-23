package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.exception.DuplicateEmailException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestControllerStatusTest {
    private MockMvc mockMvc;
    private TutorProfileService service;

    @BeforeEach
    void setUp() {
        service = mock(TutorProfileService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new TutorProfileController(service)).build();
    }

    @Test
    void createReturns201AndInvalidInputReturns400() throws Exception {
        TutorProfileResponse response = new TutorProfileResponse(
                1L, "Asha Rao", "asha@example.test", "Teaches Java", Set.of("java"));
        when(service.create(any(TutorProfileCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java","tags":["java"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"not-an-email","bio":"","tags":[]}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingAndDuplicateReturn404And409() throws Exception {
        when(service.findById(404L)).thenThrow(new ResourceNotFoundException("Tutor profile not found"));
        mockMvc.perform(get("/api/profiles/404")).andExpect(status().isNotFound());

        when(service.create(any(TutorProfileCreateRequest.class)))
                .thenThrow(new DuplicateEmailException("asha@example.test"));
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha","email":"asha@example.test","bio":"Bio","tags":["java"]}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void emptySearchReturns200EmptyArray() throws Exception {
        when(service.searchByTag("none")).thenReturn(List.of());
        mockMvc.perform(get("/api/profiles/search").param("tag", "none"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
