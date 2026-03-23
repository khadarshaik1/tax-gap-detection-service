package com.taxcompliance.taxservice.rules;

import com.taxcompliance.taxservice.entities.Transaction;
import java.util.Map;

public interface TaxRule {
    String getRuleName();
    void execute(Transaction transaction, Map<String, Object> config);
}
