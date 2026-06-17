package com.satya.loanmanagement.service;

import com.satya.loanmanagement.dto.LoanDto.*;
import com.satya.loanmanagement.entity.Loan.LoanStatus;
import com.satya.loanmanagement.entity.Loan.LoanType;

import java.util.List;
import java.util.Map;

public interface LoanService {

    LoanResponse applyForLoan(LoanRequest request);

    LoanResponse getLoanById(Long id);

    LoanResponse getLoanByLoanNumber(String loanNumber);

    List<LoanResponse> getAllLoans();

    List<LoanResponse> getLoansByStatus(LoanStatus status);

    List<LoanResponse> getLoansByType(LoanType loanType);

    List<LoanResponse> searchLoansByApplicantName(String name);

    LoanResponse updateLoanStatus(Long id, LoanStatus status);

    LoanResponse updateLoan(Long id, LoanRequest request);

    void deleteLoan(Long id);

    Map<String, Object> getLoanSummary();
}
