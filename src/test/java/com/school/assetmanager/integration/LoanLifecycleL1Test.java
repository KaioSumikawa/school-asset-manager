package com.school.assetmanager.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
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
class LoanLifecycleL1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loanReturnUpdatesDeviceAndPreventsDuplicateOpenLoansAndReturns() throws Exception {
        long deviceId = createDevice();
        long borrowerId = createBorrower();
        String loanRequest = loanRequest(deviceId, borrowerId, LocalDateTime.now().plusDays(2));

        MvcResult created = mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deviceId").value(deviceId))
                .andExpect(jsonPath("$.borrowerId").value(borrowerId))
                .andReturn();

        long loanId = objectMapper.readTree(created.getResponse().getContentAsString())
                .path("id")
                .asLong();

        mockMvc.perform(get("/api/devices/{id}", deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_USE"));

        mockMvc.perform(get("/api/loans/open"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(loanId));

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanRequest))
                .andExpect(status().isConflict());

        String returnRequest = objectMapper.writeValueAsString(
                Map.of("returnNotes", "Returned in integration test"));
        mockMvc.perform(patch("/api/loans/{id}/return", loanId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(returnRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnNotes").value("Returned in integration test"));

        mockMvc.perform(get("/api/devices/{id}", deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        mockMvc.perform(get("/api/loans/returned"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(loanId));

        mockMvc.perform(patch("/api/loans/{id}/return", loanId))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInactiveBorrowersPastDatesAndMissingResources() throws Exception {
        long deviceId = createDevice();
        long borrowerId = createBorrower();

        mockMvc.perform(patch("/api/borrowers/{id}/deactivate", borrowerId))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanRequest(deviceId, borrowerId, LocalDateTime.now().plusDays(1))))
                .andExpect(status().isConflict());

        long activeBorrowerId = createBorrower();
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanRequest(deviceId, activeBorrowerId, LocalDateTime.of(2000, 1, 1, 0, 0))))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loanRequest(999_999L, activeBorrowerId, null)))
                .andExpect(status().isNotFound());
    }

    private long createDevice() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "assetTag", "IT-" + UUID.randomUUID(),
                "model", "Loan Integration Notebook",
                "type", "NOTEBOOK"));
        MvcResult result = mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("id").asLong();
    }

    private long createBorrower() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "name", "Loan Integration Borrower " + UUID.randomUUID(),
                "roleOrDepartment", "QA"));
        MvcResult result = mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("id").asLong();
    }

    private String loanRequest(long deviceId, long borrowerId, LocalDateTime expectedReturnDate)
            throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("deviceId", deviceId);
        request.put("borrowerId", borrowerId);
        if (expectedReturnDate != null) {
            request.put("expectedReturnDate", expectedReturnDate.withNano(0).toString());
        }
        return objectMapper.writeValueAsString(request);
    }
}
