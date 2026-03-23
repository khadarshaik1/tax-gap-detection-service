package com.taxcompliance.taxservice.dtos;

import com.taxcompliance.taxservice.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionDTO {

    @NotBlank(message = "transactionId is required")
    private String transactionId;

    @NotNull(message = "date is required")
    private LocalDate date;

    @NotBlank(message = "customerId is required")
    private String customerId;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be > 0")
    private BigDecimal amount;

    @NotNull(message = "taxRate is required")
    private BigDecimal taxRate;

    private BigDecimal reportedTax;

    @NotNull(message = "transactionType is required")
    private TransactionType transactionType;
}
