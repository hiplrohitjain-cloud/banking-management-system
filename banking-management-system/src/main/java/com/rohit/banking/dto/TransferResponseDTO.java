package com.rohit.banking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class TransferResponseDTO {

    private Long sourceAccountId;
    private Long destinationAccountId;

    private BigDecimal transferredAmount;

    private BigDecimal sourceBalanceAfter;
    private BigDecimal destinationBalanceAfter;

    private String description;
}
