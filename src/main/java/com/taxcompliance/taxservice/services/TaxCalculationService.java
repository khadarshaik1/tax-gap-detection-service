package com.taxcompliance.taxservice.services;

import com.taxcompliance.taxservice.entities.AuditLog;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.ComplianceStatus;
import com.taxcompliance.taxservice.enums.EventType;
import com.taxcompliance.taxservice.enums.ValidationStatus;
import com.taxcompliance.taxservice.repositories.AuditLogRepository;
import com.taxcompliance.taxservice.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TaxCalculationService {

    private final TransactionRepository transactionRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void calculateTaxForTransaction(Transaction transaction) {
        if (transaction.getValidationStatus() == ValidationStatus.FAILURE) {
            return;
        }

        BigDecimal amount = transaction.getAmount();
        BigDecimal taxRate = transaction.getTaxRate();
        BigDecimal reportedTax = transaction.getReportedTax();

        BigDecimal expectedTax = amount.multiply(taxRate);
        transaction.setExpectedTax(expectedTax);

        if (reportedTax == null) {
            transaction.setComplianceStatus(ComplianceStatus.NON_COMPLIANT);
            transaction.setTaxGap(expectedTax);
        } else {
            BigDecimal taxGap = expectedTax.subtract(reportedTax);
            transaction.setTaxGap(taxGap);

            if (taxGap.abs().compareTo(BigDecimal.ONE) <= 0) {
                transaction.setComplianceStatus(ComplianceStatus.COMPLIANT);
            } else if (taxGap.compareTo(BigDecimal.ONE) > 0) {
                transaction.setComplianceStatus(ComplianceStatus.UNDERPAID);
            } else {
                transaction.setComplianceStatus(ComplianceStatus.OVERPAID);
            }
        }

        transactionRepository.save(transaction);

        auditLogRepository.save(AuditLog.builder()
                .eventType(EventType.TAX_COMPUTATION)
                .transactionId(transaction.getTransactionId())
                .timestamp(LocalDateTime.now())
                .detailJson("{\"expectedTax\": " + transaction.getExpectedTax() + 
                            ", \"taxGap\": " + transaction.getTaxGap() + 
                            ", \"status\": \"" + transaction.getComplianceStatus() + "\"}")
                .build());
    }
}
