package com.taxcompliance.taxservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxcompliance.taxservice.entities.Rule;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.repositories.AuditLogRepository;
import com.taxcompliance.taxservice.repositories.RuleRepository;
import com.taxcompliance.taxservice.rules.TaxRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RuleEngineServiceTest {

    @Mock
    private RuleRepository ruleRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private RuleEngineService ruleEngineService;

    @Mock
    private TaxRule mockRule;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Manual injection of availableRules because @InjectMocks might struggle with List of beans
        ruleEngineService = new RuleEngineService(ruleRepository, List.of(mockRule), auditLogRepository, objectMapper);
    }

    @Test
    void testRunRules_Success() throws JsonProcessingException {
        Transaction transaction = Transaction.builder().transactionId("T1").build();
        Rule dbRule = Rule.builder()
                .ruleName("MOCK_RULE")
                .enabled(true)
                .configJson("{\"key\": \"value\"}")
                .build();

        when(ruleRepository.findByEnabledTrue()).thenReturn(Collections.singletonList(dbRule));
        when(mockRule.getRuleName()).thenReturn("MOCK_RULE");

        ruleEngineService.runRules(transaction);

        verify(mockRule, times(1)).execute(eq(transaction), any(Map.class));
        verify(auditLogRepository, times(1)).save(any());
    }
}
