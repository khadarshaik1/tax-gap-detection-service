package com.taxcompliance.taxservice.rules;

import com.taxcompliance.taxservice.entities.ExceptionRecord;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.Severity;
import com.taxcompliance.taxservice.repositories.ExceptionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class HighValueTransactionRule implements TaxRule {

    private final ExceptionRecordRepository exceptionRecordRepository;

    @Override
    public String getRuleName() {
        return "HIGH_VALUE_TRANSACTION_RULE";
    }

    @Override
    public void execute(Transaction transaction, Map<String, Object> config) {
        BigDecimal threshold = new BigDecimal(config.getOrDefault("threshold", 10000).toString());

        if (transaction.getAmount().compareTo(threshold) > 0) {
            exceptionRecordRepository.save(ExceptionRecord.builder()
                    .transactionId(transaction.getTransactionId())
                    .customerId(transaction.getCustomerId())
                    .ruleName(getRuleName())
                    .severity(Severity.MEDIUM)
                    .message("High-value transaction detected: " + transaction.getAmount())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
}
