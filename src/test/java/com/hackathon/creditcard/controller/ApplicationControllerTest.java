package com.hackathon.creditcard.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackathon.creditcard.dto.response.ApplicationResponse;
import com.hackathon.creditcard.enums.ApplicationStatus;
import com.hackathon.creditcard.exception.DuplicateApplicationException;
import com.hackathon.creditcard.exception.GlobalExceptionHandler;
import com.hackathon.creditcard.integration.CardIssueResult;
import com.hackathon.creditcard.service.ApplicationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ApplicationController.class)
@Import(GlobalExceptionHandler.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService applicationService;

    @Test
    void submitApplication_whenApproved_returns201WithCardDetails() throws Exception {
        CardIssueResult card = new CardIssueResult(
                10L,
                "XXXX-XXXX-XXXX-1234",
                "PREMIUM",
                new BigDecimal("100000"),
                LocalDate.of(2031, 12, 31));
        ApplicationResponse response = new ApplicationResponse(
                1L,
                "Rahul Sharma",
                "rahul@example.com",
                ApplicationStatus.APPROVED,
                null,
                new BigDecimal("55000"),
                720,
                LocalDateTime.now(),
                card);

        when(applicationService.submitApplication(any())).thenReturn(response);

        String requestJson = """
                {
                  "applicantName": "Rahul Sharma",
                  "email": "rahul@example.com",
                  "nationalId": "NATIONAL12345",
                  "annualIncome": 55000,
                  "creditScore": 720
                }
                """;

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationId").value(1))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.cardDetails.maskedCardNumber").value("XXXX-XXXX-XXXX-1234"));
    }

    @Test
    void submitApplication_whenInvalidRequest_returns400() throws Exception {
        String invalidJson = """
                {
                  "applicantName": "",
                  "email": "not-an-email",
                  "nationalId": "",
                  "annualIncome": -100,
                  "creditScore": 200
                }
                """;

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.applicantName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.nationalId").exists())
                .andExpect(jsonPath("$.errors.annualIncome").exists())
                .andExpect(jsonPath("$.errors.creditScore").exists());
    }

    @Test
    void submitApplication_whenDuplicateApproved_returns409() throws Exception {
        when(applicationService.submitApplication(any()))
                .thenThrow(new DuplicateApplicationException(
                        "An approved application already exists for national ID: NATIONAL12345"));

        String requestJson = """
                {
                  "applicantName": "Rahul Sharma",
                  "email": "rahul@example.com",
                  "nationalId": "NATIONAL12345",
                  "annualIncome": 55000,
                  "creditScore": 720
                }
                """;

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
