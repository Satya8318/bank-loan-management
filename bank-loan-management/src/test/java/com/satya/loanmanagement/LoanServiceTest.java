package com.satya.loanmanagement;

import com.satya.loanmanagement.dto.LoanDto.*;
import com.satya.loanmanagement.entity.Loan;
import com.satya.loanmanagement.entity.Loan.LoanStatus;
import com.satya.loanmanagement.entity.Loan.LoanType;
import com.satya.loanmanagement.exception.LoanNotFoundException;
import com.satya.loanmanagement.repository.LoanRepository;
import com.satya.loanmanagement.serviceImpl.LoanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private Loan sampleLoan;
    private LoanRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleLoan = Loan.builder()
                .id(1L)
                .loanNumber("PL1234567890")
                .applicantName("Satya Prakash")
                .email("satya@test.com")
                .phone("9876543210")
                .loanType(LoanType.PERSONAL_LOAN)
                .principalAmount(new BigDecimal("500000"))
                .interestRate(new BigDecimal("10.5"))
                .tenureMonths(24)
                .emi(new BigDecimal("23157.32"))
                .outstandingAmount(new BigDecimal("500000"))
                .status(LoanStatus.PENDING)
                .applicationDate(LocalDate.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = LoanRequest.builder()
                .applicantName("Satya Prakash")
                .email("satya@test.com")
                .phone("9876543210")
                .loanType(LoanType.PERSONAL_LOAN)
                .principalAmount(new BigDecimal("500000"))
                .interestRate(new BigDecimal("10.5"))
                .tenureMonths(24)
                .build();
    }

    @Test
    void applyForLoan_ShouldReturnLoanResponse() {
        when(loanRepository.save(any(Loan.class))).thenReturn(sampleLoan);

        LoanResponse response = loanService.applyForLoan(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getApplicantName()).isEqualTo("Satya Prakash");
        assertThat(response.getStatus()).isEqualTo(LoanStatus.PENDING);
        assertThat(response.getPrincipalAmount()).isEqualByComparingTo("500000");
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void getLoanById_WhenExists_ShouldReturnLoan() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));

        LoanResponse response = loanService.getLoanById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getLoanNumber()).isEqualTo("PL1234567890");
    }

    @Test
    void getLoanById_WhenNotFound_ShouldThrowException() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.getLoanById(99L))
                .isInstanceOf(LoanNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllLoans_ShouldReturnList() {
        when(loanRepository.findAll()).thenReturn(List.of(sampleLoan));

        List<LoanResponse> loans = loanService.getAllLoans();

        assertThat(loans).hasSize(1);
        assertThat(loans.get(0).getLoanType()).isEqualTo(LoanType.PERSONAL_LOAN);
    }

    @Test
    void updateLoanStatus_ValidTransition_ShouldUpdate() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));
        sampleLoan.setStatus(LoanStatus.UNDER_REVIEW);
        when(loanRepository.save(any())).thenReturn(sampleLoan);

        LoanResponse response = loanService.updateLoanStatus(1L, LoanStatus.UNDER_REVIEW);

        assertThat(response.getStatus()).isEqualTo(LoanStatus.UNDER_REVIEW);
    }

    @Test
    void deleteLoan_WhenExists_ShouldDelete() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));
        doNothing().when(loanRepository).delete(sampleLoan);

        assertThatCode(() -> loanService.deleteLoan(1L)).doesNotThrowAnyException();
        verify(loanRepository, times(1)).delete(sampleLoan);
    }

    @Test
    void updateLoan_NonPendingStatus_ShouldThrowException() {
        sampleLoan.setStatus(LoanStatus.APPROVED);
        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));

        assertThatThrownBy(() -> loanService.updateLoan(1L, sampleRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PENDING");
    }
}
