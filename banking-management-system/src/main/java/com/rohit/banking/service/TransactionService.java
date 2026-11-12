package com.rohit.banking.service;

import com.rohit.banking.dto.TransactionRequestDTO;
import com.rohit.banking.dto.TransactionResponseDTO;
import com.rohit.banking.dto.TransferRequestDTO;
import com.rohit.banking.dto.TransferResponseDTO;
import com.rohit.banking.entity.Account;
import com.rohit.banking.entity.Transaction;
import com.rohit.banking.enums.AccountStatus;
import com.rohit.banking.enums.TransactionType;
import com.rohit.banking.exception.AccountNotfoundException;
import com.rohit.banking.repository.AccountRepository;
import com.rohit.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public TransactionResponseDTO deposit(
            TransactionRequestDTO requestDTO
    ) {
        Account account = accountRepository.findByIdForUpdate(requestDTO.getAccountId()).orElseThrow(() ->
                        new AccountNotfoundException("Account not found with this ID: " + requestDTO.getAccountId())
                );

        if(account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Amount cannot be deposit due to inactive account.");
        }

        BigDecimal currentBalance = account.getBalance();
        BigDecimal newBalance = currentBalance.add(requestDTO.getAmount());

        account.setBalance(newBalance);

        accountRepository.save(account);

        Transaction transaction = new Transaction();

        transaction.setAccount(account);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(requestDTO.getAmount());
        transaction.setBalanceAfter(newBalance);
        transaction.setDescription(requestDTO.getDescription());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return new TransactionResponseDTO(
                savedTransaction.getId(),
                account.getId(),
                account.getAccountNumber(),
                savedTransaction.getTransactionType(),
                savedTransaction.getAmount(),
                savedTransaction.getBalanceAfter(),
                savedTransaction.getDescription(),
                savedTransaction.getCreateAt()
        );


    }

    @Transactional
    public TransactionResponseDTO withdraw(TransactionRequestDTO requestDTO) {
        Account account = accountRepository.findByIdForUpdate(requestDTO.getAccountId()).orElseThrow(() -> new AccountNotfoundException("Account not found with this Id: " + requestDTO.getAccountId()));

        if(account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Withdraw not allowed because account is not active.");
        }

        BigDecimal currentBalance = account.getBalance();
        if(currentBalance.compareTo(requestDTO.getAmount()) < 0) {
            throw new IllegalStateException("You cannot withdraw amount due to insufficient balance.");
        }

        BigDecimal newBalance = currentBalance.subtract(requestDTO.getAmount());

        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = new Transaction();

        transaction.setAccount(account);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setAmount(requestDTO.getAmount());
        transaction.setBalanceAfter(newBalance);
        transaction.setDescription(requestDTO.getDescription());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return new TransactionResponseDTO(
                savedTransaction.getId(),
                account.getId(),
                account.getAccountNumber(),
                savedTransaction.getTransactionType(),
                savedTransaction.getAmount(),
                savedTransaction.getBalanceAfter(),
                savedTransaction.getDescription(),
                savedTransaction.getCreateAt()
        );

    }

    @Transactional
    public TransferResponseDTO transfer(TransferRequestDTO requestDTO) {
        Long sourceId = requestDTO.getSourceAccountId();
        Long destinationId = requestDTO.getDestinationAccountId();

        if(sourceId.equals(destinationId)) {
            throw new IllegalArgumentException("Source ID cannot be same with destination ID.");
        }

        Long firstId = Math.min(sourceId,destinationId);
        Long secondId = Math.max(sourceId,destinationId);

        Account firstAccount = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new AccountNotfoundException("Account not found with this ID: " + firstId));

        Account secondAccount = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new AccountNotfoundException("Account not found with this ID: " + secondId));

        Account sourceAccount = sourceId.equals(firstId)
                ? firstAccount : secondAccount;

        Account destinationAccount = destinationId.equals(firstId)
                ? firstAccount : secondAccount;

        if(sourceAccount.getStatus() != AccountStatus.ACTIVE || destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Transfer is only allowed between active accounts.");
        }

        BigDecimal sourceBalance = sourceAccount.getBalance();
        if(sourceBalance.compareTo(requestDTO.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient balance in source account.");
        }

        BigDecimal sourceBalanceAfter = sourceBalance.subtract(requestDTO.getAmount());
        BigDecimal destinationBalanceAfter = destinationAccount.getBalance().add(requestDTO.getAmount());

        sourceAccount.setBalance(sourceBalanceAfter);
        destinationAccount.setBalance(destinationBalanceAfter);

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        Transaction debitTransaction = new Transaction();
        debitTransaction.setAccount(sourceAccount);
        debitTransaction.setTransactionType(TransactionType.TRANSFER);
        debitTransaction.setAmount(requestDTO.getAmount());
        debitTransaction.setBalanceAfter(sourceBalanceAfter);
        debitTransaction.setDescription(
                "Transfer to account: " + destinationAccount.getAccountNumber()
        );

        Transaction creditTransaction = new Transaction();
        creditTransaction.setAccount(destinationAccount);
        creditTransaction.setTransactionType(TransactionType.TRANSFER);
        creditTransaction.setAmount(requestDTO.getAmount());
        creditTransaction.setBalanceAfter(destinationBalanceAfter);
        creditTransaction.setDescription(
                "Transfer from account: " + sourceAccount.getAccountNumber()
        );

        transactionRepository.save(debitTransaction);
        transactionRepository.save(creditTransaction);

        return new TransferResponseDTO(
                sourceAccount.getId(),
                destinationAccount.getId(),
                requestDTO.getAmount(),
                sourceBalanceAfter,
                destinationBalanceAfter,
                "Fund transferred successfully."

        );

    }
}
