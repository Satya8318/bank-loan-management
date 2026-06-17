package com.satya.loanmanagement.controller;

import com.satya.loanmanagement.dto.ApiResponse;
import com.satya.loanmanagement.dto.LoanDto.*;
import com.satya.loanmanagement.entity.Loan.LoanStatus;
import com.satya.loanmanagement.entity.Loan.LoanType;
import com.satya.loanmanagement.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@Tag(name = "Loan Management", description = "APIs for managing bank loan applications")
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @Operation(summary = "Apply for a new loan")
    public ResponseEntity<ApiResponse<LoanResponse>> applyForLoan(
            @Valid @RequestBody LoanRequest request) {
        LoanResponse response = loanService.applyForLoan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loan application submitted successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all loan applications")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getAllLoans() {
        return ResponseEntity.ok(ApiResponse.success(loanService.getAllLoans()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get loan by ID")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanById(
            @Parameter(description = "Loan ID") @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(loanService.getLoanById(id)));
    }

    @GetMapping("/number/{loanNumber}")
    @Operation(summary = "Get loan by loan number")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanByNumber(
            @PathVariable String loanNumber) {
        return ResponseEntity.ok(ApiResponse.success(loanService.getLoanByLoanNumber(loanNumber)));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get loans by status")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getLoansByStatus(
            @PathVariable LoanStatus status) {
        return ResponseEntity.ok(ApiResponse.success(loanService.getLoansByStatus(status)));
    }

    @GetMapping("/type/{loanType}")
    @Operation(summary = "Get loans by type")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getLoansByType(
            @PathVariable LoanType loanType) {
        return ResponseEntity.ok(ApiResponse.success(loanService.getLoansByType(loanType)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search loans by applicant name")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> searchLoans(
            @RequestParam String name) {
        return ResponseEntity.ok(ApiResponse.success(loanService.searchLoansByApplicantName(name)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get loan portfolio summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLoanSummary() {
        return ResponseEntity.ok(ApiResponse.success("Loan summary retrieved", loanService.getLoanSummary()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update loan application (PENDING only) - ADMIN only")
    public ResponseEntity<ApiResponse<LoanResponse>> updateLoan(
            @PathVariable Long id,
            @Valid @RequestBody LoanRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Loan updated successfully", loanService.updateLoan(id, request)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update loan status - ADMIN only")
    public ResponseEntity<ApiResponse<LoanResponse>> updateLoanStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Loan status updated", loanService.updateLoanStatus(id, request.getStatus())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a loan - ADMIN only")
    public ResponseEntity<ApiResponse<Void>> deleteLoan(@PathVariable Long id) {
        loanService.deleteLoan(id);
        return ResponseEntity.ok(ApiResponse.success("Loan deleted successfully", null));
    }
}
