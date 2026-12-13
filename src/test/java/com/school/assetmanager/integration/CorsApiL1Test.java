package com.school.assetmanager.integration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.school.assetmanager.config.WebConfig;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("Layer1")
class CorsApiL1Test {

    private static final String LOCAL_ORIGIN = "http://localhost:5173";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void allowsLocalFrontendOriginOnApiRequests() throws Exception {
        mockMvc.perform(get("/api/devices").header(HttpHeaders.ORIGIN, LOCAL_ORIGIN))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, LOCAL_ORIGIN))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @Test
    void allowsAdditionalConfiguredOrigins() throws Exception {
        mockMvc.perform(get("/api/devices").header(HttpHeaders.ORIGIN, "http://test.local"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://test.local"));
    }

    @Test
    void allowsPreflightMethodsAndRequestedHeadersWithoutCredentials() throws Exception {
        MvcResult result = mockMvc.perform(options("/api/devices")
                        .header(HttpHeaders.ORIGIN, LOCAL_ORIGIN)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type, X-Requested-With"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, LOCAL_ORIGIN))
                .andReturn();

        String allowedMethodsHeader =
                result.getResponse().getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS);
        assertNotNull(allowedMethodsHeader);
        Set<String> allowedMethods = Arrays.stream(allowedMethodsHeader.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
        assertTrue(allowedMethods.containsAll(Set.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")));

        String allowedHeadersHeader =
                result.getResponse().getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS);
        assertNotNull(allowedHeadersHeader);
        String allowedHeaders = allowedHeadersHeader.toLowerCase(Locale.ROOT);
        assertTrue(allowedHeaders.contains("content-type"));
        assertTrue(allowedHeaders.contains("x-requested-with"));
        assertNull(result.getResponse().getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @Test
    void rejectsPreflightFromUnauthorizedOrigin() throws Exception {
        mockMvc.perform(options("/api/devices")
                        .header(HttpHeaders.ORIGIN, "https://untrusted.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void rejectsWildcardConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new WebConfig(new String[] {"*"}));
    }
}
