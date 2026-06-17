package com.satya.loanmanagement.dto;

import com.satya.loanmanagement.entity.Loan.LoanStatus;
import com.satya.loanmanagement.entity.Loan.LoanType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LoanDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoanRequest {

        @NotBlank(message = "Applicant name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        private String applicantName;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian phone number")
        private String phone;

        @NotNull(message = "Loan type is required")
        private LoanType loanType;

        @NotNull(message = "Principal amount is required")
        @DecimalMin(value = "10000.00", message = "Minimum loan amount is 10,000")
        @DecimalMax(value = "10000000.00", message = "Maximum loan amount is 1,00,00,000")
        private BigDecimal principalAmount;

        @NotNull(message = "Interest rate is required")
        @DecimalMin(value = "1.0", message = "Minimum interest rate is 1%")
        @DecimalMax(value = "30.0", message = "Maximum interest rate is 30%")
        private BigDecimal interestRate;

        @NotNull(message = "Tenure is required")
        @Min(value = 6, message = "Minimum tenure is 6 months")
        @Max(value = 360, message = "Maximum tenure is 360 months")
        private Integer tenureMonths;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoanResponse {
        private Long id;
        private String loanNumber;
        private String applicantName;
        private String email;
        private String phone;
        private LoanType loanType;
        private BigDecimal principalAmount;
        private BigDecimal interestRate;
        private Integer tenureMonths;
        private BigDecimal emi;
        private BigDecimal outstandingAmount;
        private LoanStatus status;
        private LocalDate applicationDate;
        private LocalDate approvalDate;
        private LocalDate disbursementDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private LoanStatus status;
    }
}
