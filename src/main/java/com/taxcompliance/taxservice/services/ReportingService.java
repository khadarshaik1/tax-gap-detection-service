package com.taxcompliance.taxservice.services;

import com.taxcompliance.taxservice.repositories.ExceptionRecordRepository;
import com.taxcompliance.taxservice.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private final TransactionRepository transactionRepository;
    private final ExceptionRecordRepository exceptionRecordRepository;

    public List<Map<String, Object>> getCustomerTaxSummaryReport() {
        List<Object[]> summaries = transactionRepository.getCustomerSummaries();
        
        return summaries.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("customerId", row[0]);
            map.put("totalAmount", row[1]);
            map.put("totalReportedTax", row[2]);
            map.put("totalExpectedTax", row[3]);
            map.put("totalTaxGap", row[4]);
            
            long totalTransactions = (long) row[5];
            long nonCompliantCount = (long) row[6];
            
            BigDecimal complianceScore = BigDecimal.valueOf(100)
                    .subtract(BigDecimal.valueOf(nonCompliantCount)
                            .divide(BigDecimal.valueOf(totalTransactions), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)));
            
            map.put("complianceScore", complianceScore);
            return map;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getExceptionSummaryReport() {
        Map<String, Object> report = new HashMap<>();
        
        report.put("totalExceptions", exceptionRecordRepository.count());
        
        List<Object[]> severityCounts = exceptionRecordRepository.getCountBySeverity();
        Map<String, Long> severityMap = severityCounts.stream()
                .collect(Collectors.toMap(row -> row[0].toString(), row -> (long) row[1]));
        report.put("countBySeverity", severityMap);
        
        List<Object[]> customerCounts = exceptionRecordRepository.getCountByCustomer();
        Map<String, Long> customerMap = customerCounts.stream()
                .collect(Collectors.toMap(row -> row[0].toString(), row -> (long) row[1]));
        report.put("countByCustomer", customerMap);
        
        return report;
    }
}
