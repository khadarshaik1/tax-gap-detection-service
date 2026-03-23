package com.taxcompliance.taxservice.services;

import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.ComplianceStatus;
import com.taxcompliance.taxservice.enums.ValidationStatus;
import com.taxcompliance.taxservice.repositories.AuditLogRepository;
import com.taxcompliance.taxservice.repositories.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaxCalculationServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private TaxCalculationService taxCalculationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculateTax_Compliant() {
        Transaction transaction = Transaction.builder()
                .transactionId("T1")
                .amount(new BigDecimal("100"))
                .taxRate(new BigDecimal("0.1"))
                .reportedTax(new BigDecimal("10"))
                .validationStatus(ValidationStatus.SUCCESS)
                .build();

        taxCalculationService.calculateTaxForTransaction(transaction);

        assertEquals(new BigDecimal("10.0"), transaction.getExpectedTax());
        assertEquals(new BigDecimal("0.0"), transaction.getTaxGap());
        assertEquals(ComplianceStatus.COMPLIANT, transaction.getComplianceStatus());
        verify(transactionRepository, times(1)).save(transaction);
    }

    @Test
    void testCalculateTax_Underpaid() {
        Transaction transaction = Transaction.builder()
                .transactionId("T2")
                .amount(new BigDecimal("100"))
                .taxRate(new BigDecimal("0.1"))
                .reportedTax(new BigDecimal("5"))
                .validationStatus(ValidationStatus.SUCCESS)
                .build();

        taxCalculationService.calculateTaxForTransaction(transaction);

        assertEquals(new BigDecimal("10.0"), transaction.getExpectedTax());
        assertEquals(new BigDecimal("5.0"), transaction.getTaxGap());
        assertEquals(ComplianceStatus.UNDERPAID, transaction.getComplianceStatus());
    }

    @Test
    void testCalculateTax_NonCompliant() {
        Transaction transaction = Transaction.builder()
                .transactionId("T3")
                .amount(new BigDecimal("100"))
                .taxRate(new BigDecimal("0.1"))
                .reportedTax(null)
                .validationStatus(ValidationStatus.SUCCESS)
                .build();

        taxCalculationService.calculateTaxForTransaction(transaction);

        assertEquals(ComplianceStatus.NON_COMPLIANT, transaction.getComplianceStatus());
    }
}
