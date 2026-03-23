package com.taxcompliance.taxservice.repositories;

import com.taxcompliance.taxservice.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByCustomerId(String customerId);

    @Query("SELECT t.customerId as customerId, SUM(t.amount) as totalAmount, " +
           "SUM(t.reportedTax) as totalReportedTax, SUM(t.expectedTax) as totalExpectedTax, " +
           "SUM(t.taxGap) as totalTaxGap, " +
           "COUNT(t) as totalTransactions, " +
           "SUM(CASE WHEN t.complianceStatus = 'NON_COMPLIANT' THEN 1 ELSE 0 END) as nonCompliantCount " +
           "FROM Transaction t GROUP BY t.customerId")
    List<Object[]> getCustomerSummaries();
}
