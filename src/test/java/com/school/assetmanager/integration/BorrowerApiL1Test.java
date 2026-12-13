package com.school.assetmanager.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("Layer1")
@Transactional
class BorrowerApiL1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsReadsListsAndDeactivatesBorrower() throws Exception {
        String name = "Integration Borrower " + UUID.randomUUID();
        String request = objectMapper.writeValueAsString(Map.of(
                "name", name,
                "roleOrDepartment", "QA",
                "email", "qa-" + UUID.randomUUID() + "@example.test"));

        MvcResult created = mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn();

        JsonNode response = objectMapper.readTree(created.getResponse().getContentAsString());
        long borrowerId = response.path("id").asLong();

        mockMvc.perform(get("/api/borrowers/{id}", borrowerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(borrowerId));

        mockMvc.perform(patch("/api/borrowers/{id}/deactivate", borrowerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/borrowers")
                        .param("active", "false")
                        .param("name", name))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value(name));
    }

    @Test
    void rejectsBorrowerWithoutRequiredFields() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "name", "",
                "roleOrDepartment", "QA"));

        mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }
}
