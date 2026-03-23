package com.taxcompliance.taxservice.repositories;

import com.taxcompliance.taxservice.entities.ExceptionRecord;
import com.taxcompliance.taxservice.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ExceptionRecordRepository extends JpaRepository<ExceptionRecord, Long> {
    List<ExceptionRecord> findByCustomerId(String customerId);
    List<ExceptionRecord> findBySeverity(Severity severity);
    List<ExceptionRecord> findByRuleName(String ruleName);

    @Query("SELECT e.severity, COUNT(e) FROM ExceptionRecord e GROUP BY e.severity")
    List<Object[]> getCountBySeverity();

    @Query("SELECT e.customerId, COUNT(e) FROM ExceptionRecord e GROUP BY e.customerId")
    List<Object[]> getCountByCustomer();
}
