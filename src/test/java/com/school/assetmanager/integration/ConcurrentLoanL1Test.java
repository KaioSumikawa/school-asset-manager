package com.school.assetmanager.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.assetmanager.repository.DeviceRepository;
import com.school.assetmanager.repository.BorrowerRepository;
import com.school.assetmanager.repository.LoanRepository;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("Layer1")
class ConcurrentLoanL1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private BorrowerRepository borrowerRepository;

    @Autowired
    private LoanRepository loanRepository;

    private Long deviceId;
    private Long borrowerId;

    @Test
    void onlyOneConcurrentLoanCanAcquireTheSameDevice() throws Exception {
        deviceId = createDevice();
        borrowerId = createBorrower();
        String request = objectMapper.writeValueAsString(Map.of(
                "deviceId", deviceId,
                "borrowerId", borrowerId,
                "expectedReturnDate", LocalDateTime.now().plusDays(2).withNano(0).toString()));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Integer> loanRequest = () -> {
            ready.countDown();
            if (!start.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Concurrent loan requests did not start in time.");
            }
            return mockMvc.perform(post("/api/loans")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andReturn()
                    .getResponse()
                    .getStatus();
        };

        try {
            Future<Integer> first = executor.submit(loanRequest);
            Future<Integer> second = executor.submit(loanRequest);
            assertTrue(ready.await(10, TimeUnit.SECONDS), "Both requests should be ready.");
            start.countDown();

            int firstStatus = first.get(20, TimeUnit.SECONDS);
            int secondStatus = second.get(20, TimeUnit.SECONDS);

            assertTrue(
                    (firstStatus == 201 && secondStatus == 409)
                            || (firstStatus == 409 && secondStatus == 201),
                    "Exactly one loan should succeed and the other should conflict.");
            assertEquals(1, loanRepository.findByReturnDateIsNull().size());
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @AfterEach
    void removeCommittedTestData() {
        if (deviceId != null) {
            loanRepository.deleteAll(loanRepository.findByDeviceIdOrderByCheckoutDateDesc(deviceId));
            deviceRepository.deleteById(deviceId);
        }
        if (borrowerId != null) {
            borrowerRepository.deleteById(borrowerId);
        }
    }

    private long createDevice() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "assetTag", "IT-" + UUID.randomUUID(),
                "model", "Concurrent Loan Device",
                "type", "NOTEBOOK"));
        MvcResult result = mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.path("id").asLong();
    }

    private long createBorrower() throws Exception {
        String request = objectMapper.writeValueAsString(Map.of(
                "name", "Concurrent Loan Borrower " + UUID.randomUUID(),
                "roleOrDepartment", "QA"));
        MvcResult result = mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.path("id").asLong();
    }
}
