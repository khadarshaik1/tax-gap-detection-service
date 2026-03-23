package com.taxcompliance.taxservice.rules;

import com.taxcompliance.taxservice.entities.ExceptionRecord;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.Severity;
import com.taxcompliance.taxservice.enums.TransactionType;
import com.taxcompliance.taxservice.repositories.ExceptionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RefundValidationRule implements TaxRule {

    private final ExceptionRecordRepository exceptionRecordRepository;

    @Override
    public String getRuleName() {
        return "REFUND_VALIDATION_RULE";
    }

    @Override
    public void execute(Transaction transaction, Map<String, Object> config) {
        if (transaction.getTransactionType() == TransactionType.REFUND) {
           
            if (transaction.getAmount().abs().compareTo(transaction.getExpectedTax().abs()) < 0) {
            }
            
            if (transaction.getAmount().signum() > 0) {
                exceptionRecordRepository.save(ExceptionRecord.builder()
                        .transactionId(transaction.getTransactionId())
                        .customerId(transaction.getCustomerId())
                        .ruleName(getRuleName())
                        .severity(Severity.HIGH)
                        .message("Refund amount must typically be negative or linked to a sale.")
                        .timestamp(LocalDateTime.now())
                        .build());
            }
        }
    }
}
