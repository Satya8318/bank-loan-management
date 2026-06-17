package com.satya.loanmanagement.serviceImpl;

import com.satya.loanmanagement.dto.LoanDto.*;
import com.satya.loanmanagement.entity.Loan;
import com.satya.loanmanagement.entity.Loan.LoanStatus;
import com.satya.loanmanagement.entity.Loan.LoanType;
import com.satya.loanmanagement.exception.LoanNotFoundException;
import com.satya.loanmanagement.repository.LoanRepository;
import com.satya.loanmanagement.service.LoanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;

    @Override
    public LoanResponse applyForLoan(LoanRequest request) {
        log.info("Processing loan application for applicant: {}", request.getApplicantName());

        BigDecimal emi = calculateEmi(request.getPrincipalAmount(),
                request.getInterestRate(), request.getTenureMonths());

        String loanNumber = generateLoanNumber(request.getLoanType());

        Loan loan = Loan.builder()
                .loanNumber(loanNumber)
                .applicantName(request.getApplicantName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .loanType(request.getLoanType())
                .principalAmount(request.getPrincipalAmount())
                .interestRate(request.getInterestRate())
                .tenureMonths(request.getTenureMonths())
                .emi(emi)
                .outstandingAmount(request.getPrincipalAmount())
                .status(LoanStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        Loan savedLoan = loanRepository.save(loan);
        log.info("Loan application submitted successfully. Loan Number: {}", loanNumber);
        return mapToResponse(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long id) {
        return loanRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanByLoanNumber(String loanNumber) {
        return loanRepository.findByLoanNumber(loanNumber)
                .map(this::mapToResponse)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with number: " + loanNumber));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByStatus(LoanStatus status) {
        return loanRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByType(LoanType loanType) {
        return loanRepository.findByLoanType(loanType).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> searchLoansByApplicantName(String name) {
        return loanRepository.findByApplicantNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public LoanResponse updateLoanStatus(Long id, LoanStatus status) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + id));

        validateStatusTransition(loan.getStatus(), status);
        loan.setStatus(status);

        if (status == LoanStatus.APPROVED) {
            loan.setApprovalDate(LocalDate.now());
        } else if (status == LoanStatus.DISBURSED) {
            loan.setDisbursementDate(LocalDate.now());
        }

        log.info("Loan {} status updated from {} to {}", loan.getLoanNumber(), loan.getStatus(), status);
        return mapToResponse(loanRepository.save(loan));
    }

    @Override
    public LoanResponse updateLoan(Long id, LoanRequest request) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + id));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new IllegalArgumentException("Only PENDING loans can be updated");
        }

        loan.setApplicantName(request.getApplicantName());
        loan.setEmail(request.getEmail());
        loan.setPhone(request.getPhone());
        loan.setLoanType(request.getLoanType());
        loan.setPrincipalAmount(request.getPrincipalAmount());
        loan.setInterestRate(request.getInterestRate());
        loan.setTenureMonths(request.getTenureMonths());
        loan.setEmi(calculateEmi(request.getPrincipalAmount(), request.getInterestRate(), request.getTenureMonths()));
        loan.setOutstandingAmount(request.getPrincipalAmount());

        return mapToResponse(loanRepository.save(loan));
    }

    @Override
    public void deleteLoan(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + id));
        loanRepository.delete(loan);
        log.info("Loan {} deleted successfully", loan.getLoanNumber());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLoanSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalLoans", loanRepository.count());
        summary.put("pendingLoans", loanRepository.countByStatus(LoanStatus.PENDING));
        summary.put("approvedLoans", loanRepository.countByStatus(LoanStatus.APPROVED));
        summary.put("disbursedLoans", loanRepository.countByStatus(LoanStatus.DISBURSED));
        summary.put("rejectedLoans", loanRepository.countByStatus(LoanStatus.REJECTED));
        BigDecimal totalDisbursed = loanRepository.sumPrincipalByStatus(LoanStatus.DISBURSED);
        summary.put("totalDisbursedAmount", totalDisbursed != null ? totalDisbursed : BigDecimal.ZERO);
        return summary;
    }

    // ===== Private Helpers =====

    private BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRate, int months) {
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusR.pow(months, new MathContext(10));
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(power);
        BigDecimal denominator = power.subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private String generateLoanNumber(LoanType type) {
        String prefix = switch (type) {
            case HOME_LOAN -> "HL";
            case PERSONAL_LOAN -> "PL";
            case CAR_LOAN -> "CL";
            case EDUCATION_LOAN -> "EL";
            case BUSINESS_LOAN -> "BL";
        };
        return prefix + System.currentTimeMillis();
    }

    private void validateStatusTransition(LoanStatus current, LoanStatus next) {
        Map<LoanStatus, List<LoanStatus>> allowed = Map.of(
                LoanStatus.PENDING, List.of(LoanStatus.UNDER_REVIEW, LoanStatus.REJECTED),
                LoanStatus.UNDER_REVIEW, List.of(LoanStatus.APPROVED, LoanStatus.REJECTED),
                LoanStatus.APPROVED, List.of(LoanStatus.DISBURSED),
                LoanStatus.DISBURSED, List.of(LoanStatus.CLOSED)
        );
        List<LoanStatus> allowedTransitions = allowed.getOrDefault(current, List.of());
        if (!allowedTransitions.contains(next)) {
            throw new IllegalArgumentException(
                    "Invalid status transition from " + current + " to " + next);
        }
    }

    private LoanResponse mapToResponse(Loan loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .loanNumber(loan.getLoanNumber())
                .applicantName(loan.getApplicantName())
                .email(loan.getEmail())
                .phone(loan.getPhone())
                .loanType(loan.getLoanType())
                .principalAmount(loan.getPrincipalAmount())
                .interestRate(loan.getInterestRate())
                .tenureMonths(loan.getTenureMonths())
                .emi(loan.getEmi())
                .outstandingAmount(loan.getOutstandingAmount())
                .status(loan.getStatus())
                .applicationDate(loan.getApplicationDate())
                .approvalDate(loan.getApprovalDate())
                .disbursementDate(loan.getDisbursementDate())
                .createdAt(loan.getCreatedAt())
                .updatedAt(loan.getUpdatedAt())
                .build();
    }
}
