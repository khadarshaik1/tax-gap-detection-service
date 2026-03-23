package com.taxcompliance.taxservice.repositories;

import com.taxcompliance.taxservice.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
