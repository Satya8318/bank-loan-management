package com.satya.loanmanagement.repository;

import com.satya.loanmanagement.entity.Loan;
import com.satya.loanmanagement.entity.Loan.LoanStatus;
import com.satya.loanmanagement.entity.Loan.LoanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByLoanNumber(String loanNumber);

    List<Loan> findByStatus(LoanStatus status);

    List<Loan> findByLoanType(LoanType loanType);

    List<Loan> findByApplicantNameContainingIgnoreCase(String name);

    boolean existsByLoanNumber(String loanNumber);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = :status")
    Long countByStatus(@Param("status") LoanStatus status);

    @Query("SELECT SUM(l.principalAmount) FROM Loan l WHERE l.status = :status")
    BigDecimal sumPrincipalByStatus(@Param("status") LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.email = :email")
    List<Loan> findByEmail(@Param("email") String email);
}
