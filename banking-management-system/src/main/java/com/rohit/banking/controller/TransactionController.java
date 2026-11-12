package com.rohit.banking.controller;

import com.rohit.banking.dto.*;
import com.rohit.banking.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponseDTO>> deposit(
            @Valid @RequestBody TransactionRequestDTO requestDTO
            ) {

        TransactionResponseDTO response = transactionService.deposit(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Amount deposited successfully.", response));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponseDTO>> withdraw(
            @Valid @RequestBody TransactionRequestDTO requestDTO
    ) {
        TransactionResponseDTO response = transactionService.withdraw(requestDTO);

        return ResponseEntity.ok(new ApiResponse<>("Amount withdraw successfully.", response));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransferResponseDTO>> transfer(@Valid @RequestBody TransferRequestDTO requestDTO) {

        TransferResponseDTO response = transactionService.transfer(requestDTO);

        return ResponseEntity.ok(new ApiResponse<>("Amount transferred successfully.", response));
    }
}
