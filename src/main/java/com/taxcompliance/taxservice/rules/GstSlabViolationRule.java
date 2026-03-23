package com.taxcompliance.taxservice.rules;

import com.taxcompliance.taxservice.entities.ExceptionRecord;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.Severity;
import com.taxcompliance.taxservice.repositories.ExceptionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GstSlabViolationRule implements TaxRule {

    private final ExceptionRecordRepository exceptionRecordRepository;

    @Override
    public String getRuleName() {
        return "GST_SLAB_VIOLATION_RULE";
    }

    @Override
    @SuppressWarnings("unchecked")
    public void execute(Transaction transaction, Map<String, Object> config) {
        List<Map<String, Object>> slabs = (List<Map<String, Object>>) config.get("slabs");
        if (slabs == null) return;

        BigDecimal amount = transaction.getAmount();
        BigDecimal taxRate = transaction.getTaxRate();

        for (Map<String, Object> slab : slabs) {
            BigDecimal threshold = new BigDecimal(slab.get("threshold").toString());
            BigDecimal minRate = new BigDecimal(slab.get("minRate").toString());

            if (amount.compareTo(threshold) > 0 && taxRate.compareTo(minRate) < 0) {
                exceptionRecordRepository.save(ExceptionRecord.builder()
                        .transactionId(transaction.getTransactionId())
                        .customerId(transaction.getCustomerId())
                        .ruleName(getRuleName())
                        .severity(Severity.HIGH)
                        .message("GST Slab Violation: Amount > " + threshold + " but taxRate < " + minRate)
                        .timestamp(LocalDateTime.now())
                        .build());
                break;
            }
        }
    }
}
