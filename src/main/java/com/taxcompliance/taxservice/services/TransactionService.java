package com.taxcompliance.taxservice.services;

import com.taxcompliance.taxservice.dtos.TransactionDTO;
import com.taxcompliance.taxservice.entities.AuditLog;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.EventType;
import com.taxcompliance.taxservice.enums.ValidationStatus;
import com.taxcompliance.taxservice.repositories.AuditLogRepository;
import com.taxcompliance.taxservice.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AuditLogRepository auditLogRepository;
    private final TaxCalculationService taxCalculationService;
    private final RuleEngineService ruleEngineService;

    @Transactional
    public List<Transaction> uploadTransactions(List<TransactionDTO> dtos) {
        List<Transaction> transactions = new ArrayList<>();

        for (TransactionDTO dto : dtos) {
            Transaction transaction = Transaction.builder()
                    .transactionId(dto.getTransactionId())
                    .date(dto.getDate())
                    .customerId(dto.getCustomerId())
                    .amount(dto.getAmount())
                    .taxRate(dto.getTaxRate())
                    .reportedTax(dto.getReportedTax())
                    .transactionType(dto.getTransactionType())
                    .validationStatus(ValidationStatus.SUCCESS)
                    .build();

            if (transaction.getAmount().signum() <= 0) {
                transaction.setValidationStatus(ValidationStatus.FAILURE);
                transaction.setFailureReasons("Amount must be greater than zero.");
            }

            transaction = transactionRepository.save(transaction);

            taxCalculationService.calculateTaxForTransaction(transaction);

            ruleEngineService.runRules(transaction);

            transactions.add(transaction);

            auditLogRepository.save(AuditLog.builder()
                    .eventType(EventType.INGESTION)
                    .transactionId(transaction.getTransactionId())
                    .timestamp(LocalDateTime.now())
                    .detailJson("{\"status\": \"" + transaction.getValidationStatus() + "\"}")
                    .build());
        }

        return transactions;
    }
}
