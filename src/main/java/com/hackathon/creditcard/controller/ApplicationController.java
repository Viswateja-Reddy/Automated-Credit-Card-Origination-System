package com.hackathon.creditcard.controller;

import com.hackathon.creditcard.dto.request.ApplicationRequest;
import com.hackathon.creditcard.dto.response.ApplicationResponse;
import com.hackathon.creditcard.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Applications", description = "Customer credit card application and eligibility endpoints")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @Operation(
            summary = "Submit a credit card application",
            description = "Validates applicant details, evaluates eligibility, persists the application, "
                    + "and triggers virtual card issuance if approved.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Application processed and saved (APPROVED or REJECTED)"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or validation failure"),
            @ApiResponse(responseCode = "409", description = "An approved application already exists for this national ID")
    })
    public ResponseEntity<ApplicationResponse> submitApplication(
            @Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse response = applicationService.submitApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
