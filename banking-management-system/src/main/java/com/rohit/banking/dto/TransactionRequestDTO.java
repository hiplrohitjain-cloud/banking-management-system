package com.rohit.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransactionRequestDTO {

    @NotNull(message = "Account id is required.")
    private Long accountId;

    @NotNull(message = "Amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Deposit amount must be grater than zero."
    )
    private BigDecimal amount;

    @Size(max = 255, message = "Description cannot exceed 255 characters.")
    private String description;
}
