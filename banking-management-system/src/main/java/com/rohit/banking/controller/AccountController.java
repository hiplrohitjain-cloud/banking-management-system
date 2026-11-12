package com.rohit.banking.controller;

import com.rohit.banking.dto.AccountRequestDTO;
import com.rohit.banking.dto.AccountResponseDTO;
import com.rohit.banking.dto.ApiResponse;
import com.rohit.banking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponseDTO>> createAccount(
            @Valid @RequestBody AccountRequestDTO requestDTO
            ) {
        AccountResponseDTO response = accountService.createAccount(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Account created successfully.", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AccountResponseDTO>>> getAllAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
      Page<AccountResponseDTO> accounts = accountService.getAllAccounts(page,size);

      return ResponseEntity.ok(new ApiResponse<>("Accounts fetched successfully.", accounts));
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<AccountResponseDTO>> getAccountById(@PathVariable Long id) {
        AccountResponseDTO responseDTO = accountService.getAccountById(id);
        return ResponseEntity.ok(new ApiResponse<>("Account fetched successfully.", responseDTO));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AccountResponseDTO>>> getAccountByCustomerId(@PathVariable Long customerId) {
        List<AccountResponseDTO> responseDTO = accountService.getAccountByCustomerId(customerId);

        return ResponseEntity.ok(new ApiResponse<>("Customer accounts fetched successfully.", responseDTO));
    }

    @PutMapping("{id}/close")
    public ResponseEntity<ApiResponse<AccountResponseDTO>> closeAccount(@PathVariable Long id) {
        accountService.closeAccountById(id);

        return ResponseEntity.ok(new ApiResponse<>("Account closed successfully.", null));
    }
}
