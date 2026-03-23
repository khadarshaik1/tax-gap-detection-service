package com.taxcompliance.taxservice.controllers;

import com.taxcompliance.taxservice.dtos.TransactionDTO;
import com.taxcompliance.taxservice.entities.Transaction;
import com.taxcompliance.taxservice.services.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/upload")
    public ResponseEntity<List<Transaction>> upload(@RequestBody @Valid List<TransactionDTO> transactions) {
        return ResponseEntity.ok(transactionService.uploadTransactions(transactions));
    }
}
