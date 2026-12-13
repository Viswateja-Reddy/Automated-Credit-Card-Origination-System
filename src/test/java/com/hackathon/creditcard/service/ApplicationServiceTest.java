package com.hackathon.creditcard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.creditcard.dto.request.ApplicationRequest;
import com.hackathon.creditcard.dto.response.ApplicationResponse;
import com.hackathon.creditcard.entity.Application;
import com.hackathon.creditcard.enums.ApplicationStatus;
import com.hackathon.creditcard.exception.DuplicateApplicationException;
import com.hackathon.creditcard.integration.CardIssuanceService;
import com.hackathon.creditcard.integration.CardIssueResult;
import com.hackathon.creditcard.repository.ApplicationRepository;
import com.hackathon.creditcard.service.EligibilityService.EligibilityResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private EligibilityService eligibilityService;

    @Mock
    private CardIssuanceService cardIssuanceService;

    @InjectMocks
    private ApplicationService applicationService;

    private ApplicationRequest eligibleRequest;

    @BeforeEach
    void setUp() {
        eligibleRequest = new ApplicationRequest();
        eligibleRequest.setApplicantName("Rahul Sharma");
        eligibleRequest.setEmail("rahul@example.com");
        eligibleRequest.setNationalId("NATIONAL12345");
        eligibleRequest.setAnnualIncome(new BigDecimal("55000"));
        eligibleRequest.setCreditScore(720);
    }

    @Test
    void submitApplication_whenEligible_savesApprovedApplicationAndIssuesCard() {
        when(applicationRepository.existsByNationalIdAndStatus(
                "NATIONAL12345", ApplicationStatus.APPROVED))
                .thenReturn(false);
        when(eligibilityService.evaluate(720, new BigDecimal("55000")))
                .thenReturn(new EligibilityResult(true, null));
        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> {
                    Application app = invocation.getArgument(0);
                    app.setId(1L);
                    app.setCreatedAt(LocalDateTime.now());
                    return app;
                });

        CardIssueResult issuedCard = new CardIssueResult(
                101L,
                "XXXX-XXXX-XXXX-4321",
                "PREMIUM",
                new BigDecimal("100000"),
                LocalDate.of(2031, 12, 31));
        when(cardIssuanceService.issueCard(any(Application.class))).thenReturn(issuedCard);

        ApplicationResponse response = applicationService.submitApplication(eligibleRequest);

        ArgumentCaptor<Application> savedCaptor = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository).save(savedCaptor.capture());
        assertEquals(ApplicationStatus.APPROVED, savedCaptor.getValue().getStatus());
        assertNull(savedCaptor.getValue().getRejectionReason());

        verify(cardIssuanceService).issueCard(any(Application.class));

        assertEquals(1L, response.getApplicationId());
        assertEquals(ApplicationStatus.APPROVED, response.getStatus());
        assertNotNull(response.getCardDetails());
        assertEquals(101L, response.getCardDetails().getCardId());
        assertEquals("XXXX-XXXX-XXXX-4321", response.getCardDetails().getMaskedCardNumber());
        assertEquals("PREMIUM", response.getCardDetails().getCardTier());
    }

    @Test
    void submitApplication_whenIneligible_savesRejectedApplicationWithoutIssuingCard() {
        ApplicationRequest ineligibleRequest = new ApplicationRequest();
        ineligibleRequest.setApplicantName("Anita Verma");
        ineligibleRequest.setEmail("anita@example.com");
        ineligibleRequest.setNationalId("NATIONAL99999");
        ineligibleRequest.setAnnualIncome(new BigDecimal("15000"));
        ineligibleRequest.setCreditScore(550);

        String reason = "Credit score is below the minimum required score of 600. "
                + "Annual income is below the minimum required income of 20000.";

        when(applicationRepository.existsByNationalIdAndStatus(
                "NATIONAL99999", ApplicationStatus.APPROVED))
                .thenReturn(false);
        when(eligibilityService.evaluate(550, new BigDecimal("15000")))
                .thenReturn(new EligibilityResult(false, reason));
        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> {
                    Application app = invocation.getArgument(0);
                    app.setId(2L);
                    app.setCreatedAt(LocalDateTime.now());
                    return app;
                });

        ApplicationResponse response = applicationService.submitApplication(ineligibleRequest);

        ArgumentCaptor<Application> savedCaptor = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository).save(savedCaptor.capture());
        assertEquals(ApplicationStatus.REJECTED, savedCaptor.getValue().getStatus());
        assertEquals(reason, savedCaptor.getValue().getRejectionReason());

        verify(cardIssuanceService, never()).issueCard(any());

        assertEquals(2L, response.getApplicationId());
        assertEquals(ApplicationStatus.REJECTED, response.getStatus());
        assertEquals(reason, response.getRejectionReason());
        assertNull(response.getCardDetails());
    }

    @Test
    void submitApplication_whenApprovedApplicationAlreadyExists_throwsDuplicateException() {
        when(applicationRepository.existsByNationalIdAndStatus(
                "NATIONAL12345", ApplicationStatus.APPROVED))
                .thenReturn(true);

        assertThrows(
                DuplicateApplicationException.class,
                () -> applicationService.submitApplication(eligibleRequest));

        verify(applicationRepository, never()).save(any());
        verify(cardIssuanceService, never()).issueCard(any());
    }
}
