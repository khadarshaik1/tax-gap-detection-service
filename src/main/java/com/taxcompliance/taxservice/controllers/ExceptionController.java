package com.taxcompliance.taxservice.controllers;

import com.taxcompliance.taxservice.entities.ExceptionRecord;
import com.taxcompliance.taxservice.enums.Severity;
import com.taxcompliance.taxservice.repositories.ExceptionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exceptions")
@RequiredArgsConstructor
public class ExceptionController {

    private final ExceptionRecordRepository exceptionRecordRepository;

    @GetMapping
    public ResponseEntity<List<ExceptionRecord>> getAll(@RequestParam(required = false) String customerId,
                                                      @RequestParam(required = false) Severity severity,
                                                      @RequestParam(required = false) String ruleName) {
        if (customerId != null) {
            return ResponseEntity.ok(exceptionRecordRepository.findByCustomerId(customerId));
        } else if (severity != null) {
            return ResponseEntity.ok(exceptionRecordRepository.findBySeverity(severity));
        } else if (ruleName != null) {
            return ResponseEntity.ok(exceptionRecordRepository.findByRuleName(ruleName));
        }
        return ResponseEntity.ok(exceptionRecordRepository.findAll());
    }
}
