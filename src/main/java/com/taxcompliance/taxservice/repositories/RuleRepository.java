package com.taxcompliance.taxservice.repositories;

import com.taxcompliance.taxservice.entities.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RuleRepository extends JpaRepository<Rule, Long> {
    List<Rule> findByEnabledTrue();
}
