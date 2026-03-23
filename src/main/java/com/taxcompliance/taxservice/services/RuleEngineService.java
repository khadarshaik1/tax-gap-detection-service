package com.taxcompliance.taxservice.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxcompliance.taxservice.entities.AuditLog;
import com.taxcompliance.taxservice.entities.Rule;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.enums.EventType;
import com.taxcompliance.taxservice.repositories.AuditLogRepository;
import com.taxcompliance.taxservice.repositories.RuleRepository;
import com.taxcompliance.taxservice.rules.TaxRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleEngineService {

    private final RuleRepository ruleRepository;
    private final List<TaxRule> availableRules;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public void runRules(Transaction transaction) {
        List<Rule> enabledRules = ruleRepository.findByEnabledTrue();

        for (Rule dbRule : enabledRules) {
            availableRules.stream()
                    .filter(r -> r.getRuleName().equals(dbRule.getRuleName()))
                    .findFirst()
                    .ifPresent(ruleImpl -> {
                        try {
                            Map<String, Object> config = objectMapper.readValue(
                                    dbRule.getConfigJson(), 
                                    new TypeReference<Map<String, Object>>() {}
                            );
                            
                            ruleImpl.execute(transaction, config);

                            auditLogRepository.save(AuditLog.builder()
                                    .eventType(EventType.RULE_EXECUTION)
                                    .transactionId(transaction.getTransactionId())
                                    .timestamp(LocalDateTime.now())
                                    .detailJson("{\"rule\": \"" + dbRule.getRuleName() + "\", \"status\": \"EXECUTED\"}")
                                    .build());
                                    
                        } catch (Exception e) {
                            log.error("Error executing rule: {}", dbRule.getRuleName(), e);
                        }
                    });
        }
    }
}
