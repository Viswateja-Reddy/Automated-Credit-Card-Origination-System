package com.hackathon.creditcard.service;

import com.hackathon.creditcard.dto.request.ApplicationRequest;
import com.hackathon.creditcard.dto.response.ApplicationResponse;
import com.hackathon.creditcard.entity.Application;
import com.hackathon.creditcard.enums.ApplicationStatus;
import com.hackathon.creditcard.exception.DuplicateApplicationException;
import com.hackathon.creditcard.integration.CardIssuanceService;
import com.hackathon.creditcard.integration.CardIssueResult;
import com.hackathon.creditcard.repository.ApplicationRepository;
import com.hackathon.creditcard.service.EligibilityService.EligibilityResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final EligibilityService eligibilityService;
    private final CardIssuanceService cardIssuanceService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            EligibilityService eligibilityService,
            java.util.Optional<CardIssuanceService> cardIssuanceService) {
        this.applicationRepository = applicationRepository;
        this.eligibilityService = eligibilityService;
        this.cardIssuanceService = cardIssuanceService.orElse(null);
    }

    /**
     * Validates duplicate approved applications, evaluates eligibility, persists
     * the
     * application, and requests virtual card issuance when approved.
     */
    @Transactional
    public ApplicationResponse submitApplication(ApplicationRequest request) {
        String normalizedNationalId = request.getNationalId().trim();

        if (applicationRepository.existsByNationalIdAndStatus(
                normalizedNationalId, ApplicationStatus.APPROVED)) {
            throw new DuplicateApplicationException(
                    "An approved application already exists for national ID: " + normalizedNationalId);
        }

        Application application = buildApplication(request, normalizedNationalId);
        EligibilityResult decision = eligibilityService.evaluate(
                request.getCreditScore(), request.getAnnualIncome());

        if (decision.eligible()) {
            application.setStatus(ApplicationStatus.APPROVED);
            application.setRejectionReason(null);
        } else {
            application.setStatus(ApplicationStatus.REJECTED);
            application.setRejectionReason(decision.rejectionReason());
        }

        Application savedApplication = applicationRepository.save(application);

        CardIssueResult cardDetails = null;
        if (savedApplication.getStatus() == ApplicationStatus.APPROVED
                && cardIssuanceService != null) {
            cardDetails = cardIssuanceService.issueCard(savedApplication);
        }

        return toResponse(savedApplication, cardDetails);
    }

    private Application buildApplication(ApplicationRequest request, String normalizedNationalId) {
        Application application = new Application();
        application.setApplicantName(request.getApplicantName().trim());
        application.setEmail(request.getEmail().trim());
        application.setNationalId(normalizedNationalId);
        application.setAnnualIncome(request.getAnnualIncome());
        application.setCreditScore(request.getCreditScore());
        return application;
    }

    private ApplicationResponse toResponse(Application application, CardIssueResult cardDetails) {
        return new ApplicationResponse(
                application.getId(),
                application.getApplicantName(),
                application.getEmail(),
                application.getStatus(),
                application.getRejectionReason(),
                application.getAnnualIncome(),
                application.getCreditScore(),
                application.getCreatedAt(),
                cardDetails);
    }
}
