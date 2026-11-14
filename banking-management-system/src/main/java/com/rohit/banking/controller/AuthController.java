package com.rohit.banking.controller;

import com.rohit.banking.dto.ApiResponse;
import com.rohit.banking.dto.AuthResponseDTO;
import com.rohit.banking.dto.LoginRequestDTO;
import com.rohit.banking.dto.RegisterRequestDTO;
import com.rohit.banking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> register(@Valid @RequestBody RegisterRequestDTO requestDTO) {

        AuthResponseDTO response = authService.register(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("User registered successfully.", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@Valid @RequestBody LoginRequestDTO requestDTO) {

        AuthResponseDTO response = authService.login(requestDTO);

        return  ResponseEntity.ok(new ApiResponse<>("Login successful",response));
    }
}
