package com.school.assetmanager.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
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
class DashboardApiL1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void dashboardReflectsPersistedDevicesBorrowersAndOpenLoans() throws Exception {
        long notebookId = createDevice("NOTEBOOK");
        createDevice("TABLET");
        long borrowerId = createBorrower();

        String loanRequest = objectMapper.writeValueAsString(Map.of(
                "deviceId", notebookId,
                "borrowerId", borrowerId,
                "expectedReturnDate", LocalDateTime.now().plusDays(2).withNano(0).toString()));
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanRequest))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDevices").value(2))
                .andExpect(jsonPath("$.totalNotebooks").value(1))
                .andExpect(jsonPath("$.totalTablets").value(1))
                .andExpect(jsonPath("$.availableDevices").value(1))
                .andExpect(jsonPath("$.borrowedDevices").value(1))
                .andExpect(jsonPath("$.openLoans").value(1))
                .andExpect(jsonPath("$.activeBorrowers").value(1));
    }

    private long createDevice(String type) throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "assetTag", "IT-" + UUID.randomUUID(),
                "model", "Dashboard Integration Device",
                "type", type));
        MvcResult result = mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("id").asLong();
    }

    private long createBorrower() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "name", "Dashboard Integration Borrower " + UUID.randomUUID(),
                "roleOrDepartment", "QA"));
        MvcResult result = mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("id").asLong();
    }
}
