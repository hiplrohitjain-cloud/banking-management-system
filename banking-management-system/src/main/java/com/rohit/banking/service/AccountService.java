package com.rohit.banking.service;

import com.rohit.banking.dto.AccountRequestDTO;
import com.rohit.banking.dto.AccountResponseDTO;
import com.rohit.banking.entity.Account;
import com.rohit.banking.entity.Customer;
import com.rohit.banking.enums.AccountStatus;
import com.rohit.banking.exception.AccountNotfoundException;
import com.rohit.banking.exception.CustomerNotFoundException;
import com.rohit.banking.repository.AccountRepository;
import com.rohit.banking.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AccountService {

    public final AccountRepository accountRepository;
    public final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    private AccountResponseDTO convertToResponse(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCustomer().getId(),
                account.getCustomer().getFullName(),
                account.getCreateAt()
        );
    }

    private String generateAccountNumber() {
        String accountNumber;

        do {
           accountNumber = UUID.randomUUID()
                   .toString()
                   .replace("-","")
                   .substring(0,12)
                   .toUpperCase();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO requestDTO) {
        Customer customer = customerRepository.findById(
                requestDTO.getCustomerId()
        ).orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID:" + requestDTO.getCustomerId()));

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(requestDTO.getAccountType());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        account.setCustomer(customer);

        Account savedAccount = accountRepository.save(account);

        return convertToResponse(savedAccount);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Page<AccountResponseDTO> getAllAccounts(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        return accountRepository.findAll(pageable).map(this::convertToResponse);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public AccountResponseDTO getAccountById(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountNotfoundException("Account not found with this id: " + id));

        return convertToResponse(account);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<AccountResponseDTO> getAccountByCustomerId(Long customerId) {
        if(!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException("Customer not found wiht this id: " + customerId);
        }

        return accountRepository.findByCustomerId(customerId).stream().map(this::convertToResponse).toList();
    }

    @Transactional
    public void closeAccountById(Long id) {

        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountNotfoundException("Account not found with this id: " + id));

        if(account.getStatus() == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed.");
        }

        if(account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("Account cannot be closed because balance is not zero.");
        }

        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);
    }
}
