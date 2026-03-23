package com.taxcompliance.taxservice.controllers;

import com.taxcompliance.taxservice.services.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService reportingService;

    @GetMapping("/customer-summary")
    public ResponseEntity<List<Map<String, Object>>> getCustomerSummary() {
        return ResponseEntity.ok(reportingService.getCustomerTaxSummaryReport());
    }

    @GetMapping("/exception-summary")
    public ResponseEntity<Map<String, Object>> getExceptionSummary() {
        return ResponseEntity.ok(reportingService.getExceptionSummaryReport());
    }
}
