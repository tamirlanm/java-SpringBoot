package com.example.sis3.service;

import com.example.sis3.dto.AccountResponse;
import com.example.sis3.dto.CreateAccountRequest;
import com.example.sis3.entity.BankAccount;
import com.example.sis3.event.AccountCreatedEvent;
import com.example.sis3.repository.AccountRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private static final Logger log =
            LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public AccountService(
            AccountRepository repository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {

        BankAccount account = new BankAccount(
                request.owner(),
                request.currency()
        );

        BankAccount saved = repository.save(account);

        eventPublisher.publishEvent(
                new AccountCreatedEvent(
                        UUID.randomUUID(),
                        saved.getId()
                )
        );

        return toResponse(saved);
    }

    @Cacheable(cacheNames = "accounts", key = "#p0")
    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id) {

        log.info("Loading account {} from database", id);

        BankAccount account = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AccountResponse toResponse(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getOwner(),
                account.getBalance(),
                account.getCurrency()
        );
    }
}