package com.school.assetmanager.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class DeviceApiL1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsListsAndRetrievesDeviceFromDatabase() throws Exception {
        String assetTag = "IT-" + UUID.randomUUID();
        String request = objectMapper.writeValueAsString(Map.of(
                "assetTag", assetTag,
                "serialNumber", "SN-" + UUID.randomUUID(),
                "model", "Integration Test Notebook",
                "type", "NOTEBOOK",
                "status", "RETIRED"));

        MvcResult created = mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assetTag").value(assetTag))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andReturn();

        JsonNode response = objectMapper.readTree(created.getResponse().getContentAsString());
        long deviceId = response.path("id").asLong();

        mockMvc.perform(get("/api/devices/{id}", deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(deviceId))
                .andExpect(jsonPath("$.assetTag").value(assetTag));

        mockMvc.perform(get("/api/devices").param("assetTag", assetTag))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetTag").value(assetTag));
    }

    @Test
    void rejectsDuplicateAssetTagsAndInvalidRequests() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "assetTag", "IT-" + UUID.randomUUID(),
                "model", "Integration Test Notebook",
                "type", "NOTEBOOK"));

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());

        String invalidRequest = objectMapper.writeValueAsString(Map.of(
                "assetTag", "",
                "model", "",
                "type", "NOTEBOOK"));

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
}
